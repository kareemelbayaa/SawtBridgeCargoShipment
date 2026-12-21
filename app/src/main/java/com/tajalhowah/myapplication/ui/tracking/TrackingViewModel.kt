package com.tajalhowah.myapplication.ui.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
    val errorMessage: String? = null,
)

@HiltViewModel
class TrackingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val trackShipment: TrackShipmentUseCase,
) : ViewModel() {

    private val shipmentId: String = checkNotNull(savedStateHandle["shipmentId"])

    private val _state = MutableStateFlow(TrackingUiState())
    val state: StateFlow<TrackingUiState> = _state.asStateFlow()

    init {
        loadShipment()
    }

    private fun loadShipment() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            trackShipment(shipmentId)
                .catch { e -> _state.update { it.copy(isLoading = false, errorMessage = e.message) } }
                .collect { shipment ->
                    _state.update { TrackingUiState(isLoading = false, shipment = shipment) }
                }
        }
    }

    fun retry() {
        loadShipment()
    }
}

object TrackingSteps {
    val ordered: List<ShipmentStatus> = listOf(
        ShipmentStatus.PENDING_BIDS,
        ShipmentStatus.ACCEPTED,
        ShipmentStatus.PICKUP_SCHEDULED,
        ShipmentStatus.LOADING,
        ShipmentStatus.IN_TRANSIT,
        ShipmentStatus.DELIVERED,
        ShipmentStatus.COMPLETED,
    )

    fun indexOf(status: ShipmentStatus): Int {
        val direct = ordered.indexOf(status)
        if (direct >= 0) return direct
        return when (status) {
            ShipmentStatus.DRAFT -> 0
            ShipmentStatus.BIDS_CLOSED, ShipmentStatus.ASSIGNED -> 1
            ShipmentStatus.OUT_FOR_DELIVERY -> ordered.indexOf(ShipmentStatus.IN_TRANSIT)
            else -> -1
        }
    }

    fun isReached(stepIndex: Int, current: ShipmentStatus): Boolean {
        val currentIndex = indexOf(current)
        return currentIndex >= 0 && stepIndex <= currentIndex
    }
}
