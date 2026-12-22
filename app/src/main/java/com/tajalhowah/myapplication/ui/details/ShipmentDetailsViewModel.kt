package com.tajalhowah.myapplication.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.usecase.AcceptBidUseCase
import com.tajalhowah.myapplication.domain.usecase.CancelShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveBidsUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.PlaceBidUseCase
import com.tajalhowah.myapplication.domain.usecase.RejectBidUseCase
import com.tajalhowah.myapplication.domain.usecase.UpdateShipmentStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ShipmentDetailsUiState(
    val isLoading: Boolean = true,
    val shipment: Shipment? = null,
    val bids: List<Bid> = emptyList(),
    val errorMessage: String? = null,
    val isMutating: Boolean = false,
    val isDriver: Boolean = false,
    val currentUserId: String = "",
) {
    val sortedBids: List<Bid> get() = bids.sortedBy { it.amount.minorUnits }
    val showBiddingSection: Boolean
        get() = shipment?.canAcceptBids() == true || shipment?.acceptedBidId != null

    val isAssignedDriver: Boolean
        get() = isDriver && shipment?.assignedDriverId == currentUserId

    val hasDriverAlreadyBid: Boolean
        get() = isDriver && bids.any { it.driverId == currentUserId && it.status == com.tajalhowah.myapplication.domain.model.BidStatus.PENDING }
}

sealed interface ShipmentDetailsEvent {
    data object NavigateToTracking : ShipmentDetailsEvent
    data class ShowMessage(val message: String) : ShipmentDetailsEvent
}

@HiltViewModel
class ShipmentDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeShipment: ObserveShipmentUseCase,
    private val observeBids: ObserveBidsUseCase,
    private val acceptBid: AcceptBidUseCase,
    private val rejectBidUseCase: RejectBidUseCase,
    private val cancelShipment: CancelShipmentUseCase,
    private val placeBidUseCase: PlaceBidUseCase,
    private val updateShipmentStatusUseCase: UpdateShipmentStatusUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val shipmentId: String = checkNotNull(savedStateHandle["shipmentId"])

    private val _state = MutableStateFlow(ShipmentDetailsUiState())
    val state: StateFlow<ShipmentDetailsUiState> = _state.asStateFlow()

    private val _events = Channel<ShipmentDetailsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadJob: kotlinx.coroutines.Job? = null

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            authRepository.session
                .flatMapLatest { session ->
                    val isDriver = session?.isDriver == true
                    val userId = session?.userId ?: ""

                    _state.update { it.copy(isDriver = isDriver, currentUserId = userId, isLoading = true) }

                    combine(
                        observeShipment(shipmentId).catch { e ->
                            _state.update { it.copy(errorMessage = e.message ?: "تعذر تحميل الشحنة") }
                            null as Shipment?
                        },
                        observeBids(shipmentId).catch { emptyList<Bid>() },
                    ) { shipment, bids ->
                        ShipmentDetailsUiState(
                            isLoading = false,
                            shipment = shipment,
                            bids = bids,
                            errorMessage = if (shipment == null) "الشحنة غير موجودة" else null,
                            isDriver = isDriver,
                            currentUserId = userId,
                        )
                    }
                }
                .collect { combined ->
                    _state.update { current ->
                        combined.copy(isMutating = current.isMutating)
                    }
                }
        }
    }

    fun acceptBid(bidId: String) {
        if (_state.value.isMutating) return
        viewModelScope.launch {
            _state.update { it.copy(isMutating = true) }
            acceptBid(shipmentId, bidId)
                .onSuccess {
                    _state.update { state -> state.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.NavigateToTracking)
                }
                .onFailure { e ->
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage(e.message ?: "تعذر قبول العرض"))
                }
        }
    }

    fun rejectBid(bidId: String) {
        if (_state.value.isMutating) return
        viewModelScope.launch {
            _state.update { it.copy(isMutating = true) }
            rejectBidUseCase(bidId)
                .onSuccess {
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage("تم رفض العرض"))
                }
                .onFailure { e ->
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage(e.message ?: "تعذر رفض العرض"))
                }
        }
    }

    fun placeBid(amountMajor: Double, message: String?) {
        val shipment = _state.value.shipment ?: return
        if (_state.value.isMutating) return
        viewModelScope.launch {
            val session = authRepository.session.firstOrNull() ?: run {
                _events.send(ShipmentDetailsEvent.ShowMessage("يرجى تسجيل الدخول أولاً"))
                return@launch
            }
            val minor = Money.ofMajor(amountMajor).minorUnits
            if (minor <= 0) {
                _events.send(ShipmentDetailsEvent.ShowMessage("قيمة العرض غير صحيحة"))
                return@launch
            }
            _state.update { it.copy(isMutating = true) }
            val bid = Bid(
                id = UUID.randomUUID().toString(),
                shipmentId = shipment.id,
                driverId = session.userId,
                amount = Money(minor, "EGP"),
                driverMessage = message?.trim()?.ifBlank { null },
                driverName = session.user.name,
                driverRating = session.driverProfile?.rating ?: 4.8f,
                driverCompletedShipments = session.driverProfile?.completedShipments ?: 0,
                driverVehiclePlate = session.driverProfile?.vehiclePlate,
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            placeBidUseCase(bid)
                .onSuccess {
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage("تم تقديم العرض بنجاح"))
                }
                .onFailure { e ->
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage(e.message ?: "تعذر تقديم العرض"))
                }
        }
    }

    fun updateStatus(newStatus: ShipmentStatus) {
        val shipment = _state.value.shipment ?: return
        if (_state.value.isMutating) return
        viewModelScope.launch {
            _state.update { it.copy(isMutating = true) }
            updateShipmentStatusUseCase(shipment.id, newStatus)
                .onSuccess {
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage("تم تحديث حالة الشحنة بنجاح"))
                }
                .onFailure { e ->
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage(e.message ?: "تعذر تحديث الحالة"))
                }
        }
    }

    fun cancelShipment(reason: String? = null) {
        if (_state.value.isMutating) return
        viewModelScope.launch {
            _state.update { it.copy(isMutating = true) }
            cancelShipment(shipmentId, reason)
                .onSuccess {
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage("تم إلغاء الشحنة"))
                }
                .onFailure { e ->
                    _state.update { it.copy(isMutating = false) }
                    _events.send(ShipmentDetailsEvent.ShowMessage(e.message ?: "تعذر إلغاء الشحنة"))
                }
        }
    }
}
