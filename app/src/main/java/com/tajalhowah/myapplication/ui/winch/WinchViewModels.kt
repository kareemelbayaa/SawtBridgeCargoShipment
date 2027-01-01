package com.tajalhowah.myapplication.ui.winch

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WinchAvailableViewModel @Inject constructor(
    private val repository: WinchRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    val requests = authRepository.session.flatMapLatest { session ->
        val isWinchDriver = session?.driverProfile?.vehicleType == VehicleType.WINCH
        val driverId = session?.user?.id
        if (isWinchDriver && driverId != null) {
            repository.observePendingRequestsForDriver(driverId)
        } else {
            flowOf(emptyList())
        }
    }

    fun placeBid(requestId: String, amountEgp: Double) {
        if (amountEgp <= 0.0) return
        viewModelScope.launch {
            val session = authRepository.session.first()
            val driverId = session?.user?.id ?: return@launch
            if (session.driverProfile?.vehicleType != VehicleType.WINCH) return@launch
            val now = System.currentTimeMillis()
            val bid = WinchBid(
                id = "bid-$requestId-$now",
                requestId = requestId,
                driverId = driverId,
                amount = Money.ofMajor(amountEgp),
                createdAtEpochMs = now,
            )
            repository.placeBid(bid)
        }
    }

    fun decline(requestId: String) {
        viewModelScope.launch {
            val session = authRepository.session.first()
            val driverId = session?.user?.id ?: return@launch
            if (session.driverProfile?.vehicleType != VehicleType.WINCH) return@launch
            repository.declineRequest(requestId, driverId)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WinchDriverViewModel @Inject constructor(
    private val repository: WinchRepository,
    authRepository: AuthRepository,
) : ViewModel() {
    val requests: StateFlow<List<WinchRequest>> = authRepository.session
        .flatMapLatest { session ->
            val driverId = session?.user?.id
            if (driverId != null && session.driverProfile?.vehicleType == VehicleType.WINCH) {
                repository.observeDriverRequests(driverId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun start(requestId: String) {
        viewModelScope.launch { repository.updateStatus(requestId, WinchStatus.IN_TRANSIT) }
    }

    fun complete(requestId: String) {
        viewModelScope.launch { repository.updateStatus(requestId, WinchStatus.COMPLETED) }
    }
}

data class WinchTrackingUiState(
    val request: WinchRequest? = null,
    val bids: List<WinchBid> = emptyList(),
    val currentUserId: String? = null,
    val isOwner: Boolean = false,
    val isMutating: Boolean = false,
    val actionFailed: Boolean = false,
)

private data class WinchTrackingLocalState(
    val isMutating: Boolean = false,
    val actionFailed: Boolean = false,
)

@HiltViewModel
class WinchTrackingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WinchRepository,
    authRepository: AuthRepository,
) : ViewModel() {
    private val requestId = savedStateHandle.get<String>("requestId").orEmpty()
    private val localState = MutableStateFlow(WinchTrackingLocalState())

    val state: StateFlow<WinchTrackingUiState> = combine(
        repository.observeRequest(requestId),
        repository.observeBidsForRequest(requestId),
        authRepository.session,
        localState,
    ) { request, bids, session, local ->
        val userId = session?.user?.id
        WinchTrackingUiState(
            request = request,
            bids = bids,
            currentUserId = userId,
            isOwner = userId != null && userId == request?.customerId,
            isMutating = local.isMutating,
            actionFailed = local.actionFailed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WinchTrackingUiState())

    fun acceptBid(bidId: String) = mutate { repository.acceptBid(requestId, bidId) }
    fun rejectBid(bidId: String) = mutate { repository.rejectBid(requestId, bidId) }
    fun cancelRequest() = mutate { repository.cancelRequest(requestId) }

    private fun mutate(action: suspend () -> Result<*>) {
        viewModelScope.launch {
            localState.update { it.copy(isMutating = true, actionFailed = false) }
            val result = try {
                action()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure<Any?>(e)
            }
            localState.update {
                it.copy(isMutating = false, actionFailed = result.isFailure)
            }
        }
    }
}
