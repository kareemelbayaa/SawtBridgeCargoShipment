package com.tajalhowah.myapplication.ui.winch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.SavedStateHandle
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WinchRequestUiState(
    val pickupPoint: GeoPoint? = null,
    val dropoffPoint: GeoPoint? = null,
    val isSubmitting: Boolean = false,
)

@HiltViewModel
class WinchRequestViewModel @Inject constructor(
    private val winchRepository: WinchRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(WinchRequestUiState())
    val state: StateFlow<WinchRequestUiState> = _state.asStateFlow()
    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    fun onPickupSelected(point: GeoPoint) = _state.update { it.copy(pickupPoint = point) }
    fun onDropoffSelected(point: GeoPoint?) = _state.update { it.copy(dropoffPoint = point) }

    fun submit() {
        val pickup = _state.value.pickupPoint ?: return
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            val user = authRepository.currentUser()
            val now = System.currentTimeMillis()
            val request = WinchRequest(
                id = "winch-$now",
                customerId = user?.id ?: "cust-demo",
                pickupLocation = ShipmentLocation(id = "pickup-$now", point = pickup),
                dropoffLocation = _state.value.dropoffPoint?.let {
                    ShipmentLocation(id = "dropoff-$now", point = it)
                },
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )
            val result = winchRepository.createRequest(request)
            _state.update { it.copy(isSubmitting = false) }
            result.onSuccess { _events.emit(it.id) }
        }
    }
}

@HiltViewModel
class WinchAvailableViewModel @Inject constructor(
    private val repository: WinchRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    val requests = combine(authRepository.session, repository.observePendingRequests()) { session, requests ->
        if (session?.driverProfile?.vehicleType == com.tajalhowah.myapplication.domain.model.VehicleType.WINCH) requests else emptyList()
    }

    fun placeBid(requestId: String) {
        viewModelScope.launch {
            val driver = authRepository.currentUser()
            val now = System.currentTimeMillis()
            val bid = WinchBid(
                id = "bid-$now",
                requestId = requestId,
                driverId = driver?.id ?: "driver-demo",
                amount = Money(45000, "EGP"),
                createdAtEpochMs = now,
            )
            val bidResult = repository.placeBid(bid)
            bidResult.onSuccess { repository.acceptBid(requestId, bid.id) }
        }
    }

    fun decline(requestId: String) {
        viewModelScope.launch {
            val driver = authRepository.currentUser()
            repository.declineRequest(requestId, driver?.id ?: "driver-demo")
        }
    }
}

@HiltViewModel
class WinchDriverViewModel @Inject constructor(
    private val repository: WinchRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _requests = MutableStateFlow<List<WinchRequest>>(emptyList())
    val requests: StateFlow<List<WinchRequest>> = _requests.asStateFlow()

    init {
        viewModelScope.launch {
            val driver = authRepository.currentUser()
            repository.observeDriverRequests(driver?.id ?: "driver-demo").collect { _requests.value = it }
        }
    }

    fun start(requestId: String) {
        viewModelScope.launch { repository.updateStatus(requestId, com.tajalhowah.myapplication.domain.model.WinchStatus.IN_TRANSIT) }
    }

    fun complete(requestId: String) {
        viewModelScope.launch { repository.updateStatus(requestId, com.tajalhowah.myapplication.domain.model.WinchStatus.COMPLETED) }
    }
}

@HiltViewModel
class WinchTrackingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: WinchRepository,
) : ViewModel() {
    private val requestId = savedStateHandle.get<String>("requestId").orEmpty()
    val request = repository.observeRequest(requestId)
}
