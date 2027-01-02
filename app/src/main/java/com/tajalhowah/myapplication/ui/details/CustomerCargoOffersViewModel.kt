package com.tajalhowah.myapplication.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.NoOpTripEventNotifier
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.domain.repository.TripEventNotifier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IncomingCargoOffer(
    val shipment: Shipment,
    val bid: Bid,
)

data class CustomerCargoOffersUiState(
    val offer: IncomingCargoOffer? = null,
    val isMutating: Boolean = false,
    val actionFailed: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CustomerCargoOffersViewModel @Inject constructor(
    private val shipmentRepository: ShipmentRepository,
    private val bidRepository: BidRepository,
    authRepository: AuthRepository,
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
) : ViewModel() {
    private val localState = MutableStateFlow(CustomerCargoOffersUiState())
    private val _acceptedShipmentId = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val acceptedShipmentId = _acceptedShipmentId.asSharedFlow()

    private val offers: Flow<List<IncomingCargoOffer>> = authRepository.session.flatMapLatest { session ->
        val user = session?.user
        if (user != null && user.role == UserRole.CUSTOMER) {
            shipmentRepository.observeMyShipments(user.id).flatMapLatest { shipments ->
                val openShipments = shipments.filter { it.status == ShipmentStatus.PENDING_BIDS && it.acceptedBidId == null }
                if (openShipments.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    combine(
                        openShipments.map { shipment ->
                            bidRepository.observeBidsForShipment(shipment.id).map { bids ->
                                bids.filter { it.status == BidStatus.PENDING }
                                    .map { IncomingCargoOffer(shipment, it) }
                            }
                        }
                    ) { listOfLists ->
                        listOfLists.flatMap { it }.sortedByDescending { it.bid.createdAtEpochMs }
                    }
                }
            }
        } else {
            flowOf(emptyList())
        }
    }

    val state: StateFlow<CustomerCargoOffersUiState> = combine(offers, localState) { incoming, local ->
        CustomerCargoOffersUiState(
            offer = incoming.firstOrNull(),
            isMutating = local.isMutating,
            actionFailed = local.actionFailed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustomerCargoOffersUiState())

    fun accept(shipmentId: String, bidId: String) = mutate(shipmentId, bidId, isAccept = true)

    fun reject(bidId: String) = mutate(null, bidId, isAccept = false)

    private fun mutate(shipmentId: String?, bidId: String, isAccept: Boolean) {
        if (localState.value.isMutating) return
        localState.update { it.copy(isMutating = true, actionFailed = false) }
        viewModelScope.launch {
            val result: Result<Any?> = try {
                if (isAccept && shipmentId != null) {
                    shipmentRepository.acceptBid(shipmentId, bidId)
                } else {
                    bidRepository.rejectBid(bidId)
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
            if (result.isSuccess && isAccept && shipmentId != null) {
                tripEventNotifier.notifyEvent(
                    notificationId = "cargo-offer-accepted-$shipmentId-$bidId",
                    titleRes = R.string.notif_offer_accepted_title,
                    bodyRes = R.string.notif_offer_accepted_body,
                    shipmentId = shipmentId,
                )
                _acceptedShipmentId.emit(shipmentId)
            }
        }
    }
}
