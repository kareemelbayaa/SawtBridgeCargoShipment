package com.tajalhowah.myapplication.ui.winch

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.BidStatus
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
import com.tajalhowah.myapplication.domain.repository.NoOpTripEventNotifier
import com.tajalhowah.myapplication.domain.repository.TripEventNotifier
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import com.tajalhowah.myapplication.ui.components.Formatters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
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
            val user = authRepository.currentUser()
            if (user == null) return@launch
            _state.update { it.copy(isSubmitting = true) }
            val now = System.currentTimeMillis()
            val request = WinchRequest(
                id = "winch-$now",
                customerId = user.id,
                pickupLocation = ShipmentLocation(id = "pickup-$now", point = pickup),
                dropoffLocation = _state.value.dropoffPoint?.let {
                    ShipmentLocation(id = "dropoff-$now", point = it)
                },
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )
            val result = winchRepository.createRequest(request)
            _state.update { it.copy(isSubmitting = false) }
            result.onSuccess { created ->
                tripEventNotifier.notifyEvent(
                    notificationId = "winch-request-created-${created.id}",
                    titleRes = R.string.notif_winch_request_created_title,
                    bodyRes = R.string.notif_winch_request_created_body,
                    bodyArgs = listOf(pickup.addressLabel ?: ""),
                    winchRequestId = created.id,
                )
                _events.emit(created.id)
            }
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
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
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
            val user = session.user
            val profile = session.driverProfile
            val bid = WinchBid(
                id = "bid-$requestId-$now",
                requestId = requestId,
                driverId = driverId,
                amount = Money.ofMajor(amountEgp),
                createdAtEpochMs = now,
                status = BidStatus.PENDING,
                updatedAtEpochMs = now,
                driverName = user.name,
                driverRating = profile?.rating ?: user.rating,
                driverCompletedShipments = profile?.completedShipments ?: user.completedShipments,
                driverVehiclePlate = profile?.vehiclePlate,
                driverPhone = user.phone,
            )
            val result = try {
                repository.placeBid(bid)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Result.failure<WinchBid>(error)
            }
            _bidFailed.value = result.isFailure
            if (result.isSuccess) {
                tripEventNotifier.notifyEvent(
                    notificationId = "winch-offer-sent-${bid.id}",
                    titleRes = R.string.notif_winch_offer_sent_title,
                    bodyRes = R.string.notif_winch_offer_sent_body,
                    bodyArgs = listOf(Formatters.money(bid.amount)),
                    winchRequestId = requestId,
                )
            }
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
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
) : ViewModel() {
    private val _actionFailed = MutableStateFlow(false)
    val actionFailed: StateFlow<Boolean> = _actionFailed.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _completedRequestId = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val completedRequestId = _completedRequestId.asSharedFlow()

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
        updateStatus(requestId, WinchStatus.IN_TRANSIT)
    }

    fun markRescued(requestId: String) {
        updateStatus(requestId, WinchStatus.RESCUED)
    }

    fun complete(requestId: String) {
        updateStatus(requestId, WinchStatus.COMPLETED, notifyCompleted = true)
    }

    private fun updateStatus(
        requestId: String,
        status: WinchStatus,
        notifyCompleted: Boolean = false,
    ) {
        if (_isMutating.value) return
        _isMutating.value = true
        _actionFailed.value = false
        viewModelScope.launch {
            val result = try {
                repository.updateStatus(requestId, status)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Result.failure<WinchRequest>(error)
            }
            _isMutating.value = false
            _actionFailed.value = result.isFailure
            if (result.isSuccess) {
                tripEventNotifier.notifyEvent(
                    notificationId = "winch-driver-status-$requestId-${status.name}",
                    titleRes = R.string.notif_trip_status_title,
                    bodyRes = R.string.notif_trip_status_body,
                    bodyArgs = listOf(status.label),
                    winchRequestId = requestId,
                )
            }
            if (result.isSuccess && notifyCompleted) {
                _completedRequestId.emit(requestId)
            }
        }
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
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CustomerWinchOffersViewModel @Inject constructor(
    private val repository: WinchRepository,
    authRepository: AuthRepository,
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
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
            offer = incoming.firstOrNull(),
            isMutating = local.isMutating,
            actionFailed = local.actionFailed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustomerWinchOffersUiState())

    fun accept(requestId: String, bidId: String) = mutate(requestId, bidId, isAccept = true)

    fun reject(requestId: String, bidId: String) = mutate(requestId, bidId, isAccept = false)

    private fun mutate(requestId: String, bidId: String, isAccept: Boolean) {
        if (localState.value.isMutating) return
        localState.update { it.copy(isMutating = true, actionFailed = false) }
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
            localState.update {
                it.copy(
                    isMutating = false,
                    actionFailed = result.isFailure,
                )
            }
            if (result.isSuccess && isAccept) {
                tripEventNotifier.notifyEvent(
                    notificationId = "winch-offer-accepted-$requestId-$bidId",
                    titleRes = R.string.notif_winch_offer_accepted_title,
                    bodyRes = R.string.notif_winch_offer_accepted_body,
                    winchRequestId = requestId,
                )
                _acceptedRequestId.emit(requestId)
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
    private val authRepository: AuthRepository,
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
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
            isAssignedDriver = userId != null && userId == request?.assignedDriverId,
            isMutating = local.isMutating,
            actionFailed = local.actionFailed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WinchTrackingUiState())

    fun acceptBid(bidId: String) = mutate(
        onSuccess = {
            tripEventNotifier.notifyEvent(
                notificationId = "winch-offer-accepted-$requestId-$bidId",
                titleRes = R.string.notif_winch_offer_accepted_title,
                bodyRes = R.string.notif_winch_offer_accepted_body,
                winchRequestId = requestId,
            )
        },
    ) { repository.acceptBid(requestId, bidId) }
    fun rejectBid(bidId: String) = mutate { repository.rejectBid(requestId, bidId) }
    fun cancelRequest() = mutate(
        onSuccess = { notifyWinchStatus(WinchStatus.CANCELLED) },
    ) { repository.cancelRequest(requestId) }
    fun startTrip() = advanceDriverStatus(from = WinchStatus.ACCEPTED, to = WinchStatus.IN_TRANSIT)
    fun markRescued() = advanceDriverStatus(from = WinchStatus.IN_TRANSIT, to = WinchStatus.RESCUED)
    fun completeTrip() = advanceDriverStatus(from = WinchStatus.RESCUED, to = WinchStatus.COMPLETED)

    private fun notifyWinchStatus(status: WinchStatus) {
        tripEventNotifier.notifyEvent(
            notificationId = "winch-status-$requestId-${status.name}",
            titleRes = R.string.notif_winch_status_title,
            bodyRes = R.string.notif_winch_status_body,
            bodyArgs = listOf(status.label),
            winchRequestId = requestId,
        )
    }

    private fun advanceDriverStatus(from: WinchStatus, to: WinchStatus) {
        if (localState.value.isMutating) return
        localState.update { it.copy(isMutating = true, actionFailed = false) }
        viewModelScope.launch {
            val result: Result<Any?> = try {
                val request = repository.observeRequest(requestId).first()
                val session = authRepository.session.first()
                val userId = session?.user?.id
                when {
                    request == null ->
                        Result.failure(IllegalStateException("Winch request not found"))
                    userId == null || userId != request.assignedDriverId ->
                        Result.failure(IllegalStateException("User is not the assigned winch driver"))
                    request.status != from ->
                        Result.failure(IllegalStateException("Unexpected winch status: ${request.status}"))
                    else -> repository.updateStatus(requestId, to)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Result.failure(error)
            }
            localState.update {
                it.copy(isMutating = false, actionFailed = result.isFailure)
            }
            if (result.isSuccess) {
                notifyWinchStatus(to)
            }
        }
    }

    private fun mutate(
        onSuccess: (() -> Unit)? = null,
        action: suspend () -> Result<*>,
    ) {
        if (localState.value.isMutating) return
        localState.update { it.copy(isMutating = true, actionFailed = false) }
        viewModelScope.launch {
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
            if (result.isSuccess) {
                onSuccess?.invoke()
            }
        }
    }
}

@HiltViewModel
class CustomerActiveWinchViewModel @Inject constructor(
    private val winchRepository: WinchRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<List<Pair<WinchRequest, Int>>>(emptyList())
    val state: StateFlow<List<Pair<WinchRequest, Int>>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.session.flatMapLatest { session ->
                val customerId = session?.userId
                if (customerId == null) {
                    flowOf(emptyList())
                } else {
                    winchRepository.observeCustomerRequests(customerId)
                }
            }.flatMapLatest { requests ->
                val active = requests.filter { it.status in setOf(WinchStatus.PENDING_BIDS, WinchStatus.ACCEPTED, WinchStatus.IN_TRANSIT, WinchStatus.RESCUED) }
                if (active.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    combine(
                        active.map { req ->
                            winchRepository.observeBidsForRequest(req.id).map { bids ->
                                req to bids.count { it.status == BidStatus.PENDING }
                            }
                        }
                    ) { pairs -> pairs.toList() }
                }
            }.collect { pairs ->
                _state.value = pairs
            }
        }
    }
}
