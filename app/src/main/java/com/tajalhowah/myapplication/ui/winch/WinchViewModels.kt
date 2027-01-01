package com.tajalhowah.myapplication.ui.winch

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.IncomingWinchOffer
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

data class WinchAvailableItem(
    val request: WinchRequest,
    val myBid: WinchBid? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WinchAvailableViewModel @Inject constructor(
    private val repository: WinchRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _bidFailed = MutableStateFlow(false)
    val bidFailed: StateFlow<Boolean> = _bidFailed.asStateFlow()

    val requests: Flow<List<WinchAvailableItem>> = authRepository.session.flatMapLatest { session ->
        val isWinchDriver = session?.driverProfile?.vehicleType == VehicleType.WINCH
        val driverId = session?.user?.id
        if (isWinchDriver && driverId != null) {
            repository.observePendingRequestsForDriver(driverId).flatMapLatest { pending ->
                if (pending.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    combine(
                        pending.map { request ->
                            repository.observeDriverBidForRequest(request.id, driverId).map { bid ->
                                WinchAvailableItem(request = request, myBid = bid)
                            }
                        },
                    ) { items -> items.toList() }
                }
            }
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
                status = BidStatus.PENDING,
                updatedAtEpochMs = now,
            )
            val result = try {
                repository.placeBid(bid)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Result.failure<WinchBid>(error)
            }
            _bidFailed.value = result.isFailure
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

    fun markRescued(requestId: String) {
        viewModelScope.launch { repository.updateStatus(requestId, WinchStatus.RESCUED) }
    }

    fun complete(requestId: String) {
        viewModelScope.launch { repository.updateStatus(requestId, WinchStatus.COMPLETED) }
    }
}

data class CustomerWinchOffersUiState(
    val offer: IncomingWinchOffer? = null,
    val isMutating: Boolean = false,
    val actionFailed: Boolean = false,
)

private data class CustomerOffersLocalState(
    val isMutating: Boolean = false,
    val actionFailed: Boolean = false,
    val hiddenBidId: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CustomerWinchOffersViewModel @Inject constructor(
    private val repository: WinchRepository,
    authRepository: AuthRepository,
) : ViewModel() {
    private val localState = MutableStateFlow(CustomerOffersLocalState())
    private val _acceptedRequestId = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val acceptedRequestId = _acceptedRequestId.asSharedFlow()

    private val offers: Flow<List<IncomingWinchOffer>> = authRepository.session.flatMapLatest { session ->
        val user = session?.user
        if (user != null && user.role == UserRole.CUSTOMER) {
            repository.observeIncomingPendingBids(user.id)
        } else {
            flowOf(emptyList())
        }
    }

    val state: StateFlow<CustomerWinchOffersUiState> = combine(offers, localState) { incoming, local ->
        CustomerWinchOffersUiState(
            offer = incoming.firstOrNull { it.bid.id != local.hiddenBidId },
            isMutating = local.isMutating,
            actionFailed = local.actionFailed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustomerWinchOffersUiState())

    fun accept(requestId: String, bidId: String) = mutate(requestId, bidId, isAccept = true)

    fun reject(requestId: String, bidId: String) = mutate(requestId, bidId, isAccept = false)

    private fun mutate(requestId: String, bidId: String, isAccept: Boolean) {
        if (localState.value.isMutating) return
        localState.update { it.copy(isMutating = true, actionFailed = false, hiddenBidId = bidId) }
        viewModelScope.launch {
            val result: Result<Any?> = try {
                if (isAccept) {
                    repository.acceptBid(requestId, bidId)
                } else {
                    repository.rejectBid(requestId, bidId)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Result.failure(error)
            }
            if (result.isSuccess) {
                localState.update { it.copy(isMutating = false, actionFailed = false) }
                if (isAccept) _acceptedRequestId.emit(requestId)
            } else {
                localState.update { it.copy(isMutating = false, actionFailed = true, hiddenBidId = null) }
            }
        }
    }
}

data class WinchTrackingUiState(
    val request: WinchRequest? = null,
    val bids: List<WinchBid> = emptyList(),
    val currentUserId: String? = null,
    val isOwner: Boolean = false,
    val isAssignedDriver: Boolean = false,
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
    private var simulationJob: Job? = null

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
            isAssignedDriver = userId != null && userId == request?.assignedDriverId,
            isMutating = local.isMutating,
            actionFailed = local.actionFailed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WinchTrackingUiState())

    init {
        viewModelScope.launch {
            repository.observeRequest(requestId)
                .distinctUntilChangedBy { it?.status }
                .collect { request -> updateSimulation(request) }
        }
    }

    fun acceptBid(bidId: String) = mutate { repository.acceptBid(requestId, bidId) }
    fun rejectBid(bidId: String) = mutate { repository.rejectBid(requestId, bidId) }
    fun cancelRequest() = mutate { repository.cancelRequest(requestId) }
    fun startTrip() = advanceDriverStatus(from = WinchStatus.ACCEPTED, to = WinchStatus.IN_TRANSIT)
    fun markRescued() = advanceDriverStatus(from = WinchStatus.IN_TRANSIT, to = WinchStatus.RESCUED)
    fun completeTrip() = advanceDriverStatus(from = WinchStatus.RESCUED, to = WinchStatus.COMPLETED)

    private fun advanceDriverStatus(from: WinchStatus, to: WinchStatus) {
        val snapshot = state.value
        if (!snapshot.isAssignedDriver || snapshot.isMutating) return
        if (snapshot.request?.status != from) return
        mutate { repository.updateStatus(requestId, to) }
    }

    private fun updateSimulation(request: WinchRequest?) {
        simulationJob?.cancel()
        simulationJob = null
        when (request?.status) {
            WinchStatus.IN_TRANSIT -> {
                val pickup = request.pickupLocation.point
                val start = WinchSimulation.approachStart(pickup)
                simulationJob = launchSimulation {
                    updateSimulationLocation(start)
                    for (point in WinchSimulation.path(start, pickup)) {
                        delay(WinchSimulation.STEP_DELAY_MS)
                        updateSimulationLocation(point)
                    }
                }
            }
            WinchStatus.RESCUED -> {
                val pickup = request.pickupLocation.point
                val dropoff = request.dropoffLocation?.point
                simulationJob = launchSimulation {
                    updateSimulationLocation(pickup)
                    if (dropoff != null) {
                        for (point in WinchSimulation.path(pickup, dropoff)) {
                            delay(WinchSimulation.STEP_DELAY_MS)
                            updateSimulationLocation(point)
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    private fun launchSimulation(block: suspend () -> Unit): Job = viewModelScope.launch {
        try {
            block()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // Keep the tracking screen usable if a simulated update fails.
        }
    }

    private suspend fun updateSimulationLocation(point: GeoPoint) {
        repository.updateDriverLocation(
            requestId,
            DriverLocation(point = point, updatedAtEpochMs = System.currentTimeMillis()),
        ).getOrThrow()
    }

    private fun mutate(action: suspend () -> Result<*>) {
        viewModelScope.launch {
            localState.update { it.copy(isMutating = true, actionFailed = false) }
            val result = try {
                action()
            } catch (e: CancellationException) {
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
