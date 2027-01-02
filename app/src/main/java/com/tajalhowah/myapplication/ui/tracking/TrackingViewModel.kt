package com.tajalhowah.myapplication.ui.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.asCurrentTripStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.UpdateShipmentStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrackingUiState(
    val isLoading: Boolean = true,
    val shipment: Shipment? = null,
    val acceptedBid: Bid? = null,
    val errorMessage: Int? = null,
    val currentSession: AuthSession? = null,
    val isUpdatingStatus: Boolean = false,
    val statusUpdateErrorMessage: Int? = null,
) {
    val isAssignedDriver: Boolean
        get() = currentSession?.isDriver == true &&
            shipment?.assignedDriverId == currentSession.userId

    val nextStatus: ShipmentStatus?
        get() = when (shipment?.status?.asCurrentTripStatus()) {
            ShipmentStatus.ACCEPTED -> ShipmentStatus.EN_ROUTE_TO_PICKUP
            ShipmentStatus.ASSIGNED -> ShipmentStatus.EN_ROUTE_TO_PICKUP
            ShipmentStatus.PICKUP_SCHEDULED -> ShipmentStatus.ARRIVED_AT_PICKUP
            ShipmentStatus.EN_ROUTE_TO_PICKUP -> ShipmentStatus.ARRIVED_AT_PICKUP
            ShipmentStatus.ARRIVED_AT_PICKUP -> ShipmentStatus.LOADING
            ShipmentStatus.LOADING -> ShipmentStatus.IN_TRANSIT
            ShipmentStatus.IN_TRANSIT,
            ShipmentStatus.OUT_FOR_DELIVERY,
            ShipmentStatus.DELIVERED,
            -> ShipmentStatus.COMPLETED
            else -> null
        }
}

@HiltViewModel
class TrackingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val trackShipment: TrackShipmentUseCase,
    private val authRepository: AuthRepository,
    private val updateShipmentStatus: UpdateShipmentStatusUseCase,
    private val bidRepository: BidRepository,
) : ViewModel() {

    private val shipmentId: String = checkNotNull(savedStateHandle["shipmentId"])

    private val _state = MutableStateFlow(TrackingUiState())
    val state: StateFlow<TrackingUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadShipment()
    }

    private fun loadShipment() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            combine(authRepository.session, trackShipment(shipmentId)) { session, shipment ->
                val acceptedBid = shipment?.acceptedBidId?.let { bidId ->
                    try {
                        bidRepository.getBid(bidId).getOrNull()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                }
                TrackingUiState(
                    isLoading = false,
                    shipment = shipment,
                    acceptedBid = acceptedBid,
                    currentSession = session,
                )
            }
                .catch { e ->
                    if (e is CancellationException) throw e
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = R.string.error_load_tracking,
                        )
                    }
                }
                .collect { updated ->
                    _state.update { current ->
                        updated.copy(
                            isUpdatingStatus = current.isUpdatingStatus,
                            statusUpdateErrorMessage = current.statusUpdateErrorMessage,
                        )
                    }
                }
        }
    }

    fun retry() = loadShipment()

    fun confirmNextStatus() {
        val current = _state.value
        val shipment = current.shipment ?: return
        val nextStatus = current.nextStatus ?: return
        if (!current.isAssignedDriver || current.isUpdatingStatus) return
        if (
            !_state.compareAndSet(
                current,
                current.copy(isUpdatingStatus = true, statusUpdateErrorMessage = null),
            )
        ) return

        viewModelScope.launch {
            updateShipmentStatus(shipment.id, nextStatus)
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _state.update {
                        it.copy(
                            isUpdatingStatus = false,
                            statusUpdateErrorMessage = R.string.error_update_status,
                        )
                    }
                }
                .onSuccess {
                    _state.update { it.copy(isUpdatingStatus = false, statusUpdateErrorMessage = null) }
                }
        }
    }
}

object TrackingSteps {
    val ordered: List<ShipmentStatus> = listOf(
        ShipmentStatus.ACCEPTED,
        ShipmentStatus.EN_ROUTE_TO_PICKUP,
        ShipmentStatus.ARRIVED_AT_PICKUP,
        ShipmentStatus.LOADING,
        ShipmentStatus.IN_TRANSIT,
        ShipmentStatus.COMPLETED,
    )

    fun indexOf(status: ShipmentStatus): Int {
        val currentStatus = status.asCurrentTripStatus()
        val direct = ordered.indexOf(currentStatus)
        if (direct >= 0) return direct
        return when (currentStatus) {
            ShipmentStatus.DRAFT, ShipmentStatus.PENDING_BIDS -> -1
            ShipmentStatus.BIDS_CLOSED -> ordered.indexOf(ShipmentStatus.ACCEPTED)
            ShipmentStatus.OUT_FOR_DELIVERY -> ordered.indexOf(ShipmentStatus.IN_TRANSIT)
            ShipmentStatus.DELIVERED -> ordered.indexOf(ShipmentStatus.COMPLETED)
            else -> -1
        }
    }

    fun isReached(stepIndex: Int, current: ShipmentStatus): Boolean {
        val currentIndex = indexOf(current)
        return currentIndex >= 0 && stepIndex <= currentIndex
    }
}
