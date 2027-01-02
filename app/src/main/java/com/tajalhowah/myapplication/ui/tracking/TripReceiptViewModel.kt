package com.tajalhowah.myapplication.ui.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripReceiptUiState(
    val shipment: Shipment? = null,
    val acceptedBid: Bid? = null,
    val winchRequest: WinchRequest? = null,
    val price: Money? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class TripReceiptViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    trackShipment: TrackShipmentUseCase,
    winchRepository: WinchRepository,
    private val bidRepository: BidRepository,
) : ViewModel() {
    private val shipmentId: String? = savedStateHandle["shipmentId"]
    private val requestId: String? = savedStateHandle["requestId"]

    private val _state = MutableStateFlow(TripReceiptUiState())
    val state: StateFlow<TripReceiptUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            if (shipmentId != null) {
                trackShipment(shipmentId!!)
                    .catch { error ->
                        if (error is CancellationException) throw error
                        _state.value = TripReceiptUiState(isLoading = false)
                    }
                    .collect { shipment ->
                        val acceptedBid = shipment?.acceptedBidId?.let { bidId ->
                            try {
                                bidRepository.getBid(bidId).getOrElse { error ->
                                    if (error is CancellationException) throw error
                                    null
                                }
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: Exception) {
                                null
                            }
                        }
                        _state.value = TripReceiptUiState(
                            shipment = shipment,
                            acceptedBid = acceptedBid,
                            price = shipment?.finalPrice ?: shipment?.maxBudget,
                            isLoading = false,
                        )
                    }
            } else if (requestId != null) {
                combine(
                    winchRepository.observeRequest(requestId!!),
                    winchRepository.observeBidsForRequest(requestId!!),
                ) { request, bids ->
                    val acceptedBid = request?.acceptedBidId?.let { bidId ->
                        bids.firstOrNull { it.id == bidId || it.status == com.tajalhowah.myapplication.domain.model.BidStatus.ACCEPTED }
                    }?.let { winchBid ->
                        Bid(
                            id = winchBid.id,
                            shipmentId = winchBid.requestId,
                            driverId = winchBid.driverId,
                            amount = winchBid.amount,
                            status = winchBid.status,
                            createdAtEpochMs = winchBid.createdAtEpochMs,
                            updatedAtEpochMs = winchBid.updatedAtEpochMs,
                            driverName = winchBid.driverName,
                            driverRating = winchBid.driverRating,
                            driverCompletedShipments = winchBid.driverCompletedShipments,
                            driverVehiclePlate = winchBid.driverVehiclePlate,
                        )
                    }
                    TripReceiptUiState(
                        winchRequest = request,
                        acceptedBid = acceptedBid,
                        price = request?.finalPrice,
                        isLoading = false,
                    )
                }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        _state.value = TripReceiptUiState(isLoading = false)
                    }
                    .collect { uiState ->
                        _state.value = uiState
                    }
            } else {
                _state.value = TripReceiptUiState(isLoading = false, price = null)
            }
        }
    }
}
