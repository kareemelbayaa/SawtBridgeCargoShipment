package com.tajalhowah.myapplication.ui.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripReceiptUiState(
    val shipment: Shipment? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class TripReceiptViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    trackShipment: TrackShipmentUseCase,
) : ViewModel() {
    private val shipmentId: String = checkNotNull(savedStateHandle["shipmentId"])
    private val _state = MutableStateFlow(TripReceiptUiState())
    val state: StateFlow<TripReceiptUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            trackShipment(shipmentId)
                .catch { error ->
                    if (error is CancellationException) throw error
                    _state.value = TripReceiptUiState(isLoading = false)
                }
                .collect { shipment ->
                    _state.value = TripReceiptUiState(shipment = shipment, isLoading = false)
                }
        }
    }
}
