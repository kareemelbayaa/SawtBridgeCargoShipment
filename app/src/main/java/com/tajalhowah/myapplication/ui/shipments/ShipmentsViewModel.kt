package com.tajalhowah.myapplication.ui.shipments

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import com.tajalhowah.myapplication.domain.usecase.ObserveMyShipmentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ShipmentFilter {
    ALL, ACTIVE, DONE, CANCELLED
}

private val activeStatuses = setOf(
    ShipmentStatus.DRAFT,
    ShipmentStatus.PENDING_BIDS,
    ShipmentStatus.BIDS_CLOSED,
    ShipmentStatus.ACCEPTED,
    ShipmentStatus.ASSIGNED,
    ShipmentStatus.PICKUP_SCHEDULED,
    ShipmentStatus.EN_ROUTE_TO_PICKUP,
    ShipmentStatus.ARRIVED_AT_PICKUP,
    ShipmentStatus.LOADING,
    ShipmentStatus.IN_TRANSIT,
    ShipmentStatus.OUT_FOR_DELIVERY,
)
private val doneStatuses = setOf(ShipmentStatus.DELIVERED, ShipmentStatus.COMPLETED)
private val cancelledStatuses = setOf(ShipmentStatus.CANCELLED, ShipmentStatus.FAILED, ShipmentStatus.DISPUTED)

sealed interface CustomerActivityItem {
    val createdAtEpochMs: Long
    val isActive: Boolean
    val uniqueKey: String

    data class Cargo(val shipment: Shipment) : CustomerActivityItem {
        override val createdAtEpochMs: Long = shipment.createdAtEpochMs
        override val isActive: Boolean = shipment.status in activeStatuses
        override val uniqueKey: String = "cargo-${shipment.id}"
    }

    data class Winch(val request: WinchRequest, val pendingBidCount: Int) : CustomerActivityItem {
        override val createdAtEpochMs: Long = request.createdAtEpochMs
        override val isActive: Boolean = request.status in setOf(
            WinchStatus.PENDING_BIDS, WinchStatus.ACCEPTED, WinchStatus.IN_TRANSIT, WinchStatus.RESCUED
        )
        override val uniqueKey: String = "winch-${request.id}"
    }
}

data class ShipmentsUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
    val winchRequests: List<WinchRequest> = emptyList(),
    val pendingWinchBidCounts: Map<String, Int> = emptyMap(),
    @StringRes val errorMessage: Int? = null,
    val selectedFilter: ShipmentFilter = ShipmentFilter.ALL,
) {
    val filtered: List<Shipment>
        get() = when (selectedFilter) {
            ShipmentFilter.ALL -> shipments
            ShipmentFilter.ACTIVE -> shipments.filter { it.status in activeStatuses }
            ShipmentFilter.DONE -> shipments.filter { it.status in doneStatuses }
            ShipmentFilter.CANCELLED -> shipments.filter { it.status in cancelledStatuses }
        }

    val unifiedItems: List<CustomerActivityItem>
        get() {
            val cargoFiltered = when (selectedFilter) {
                ShipmentFilter.ALL -> shipments
                ShipmentFilter.ACTIVE -> shipments.filter { it.status in activeStatuses }
                ShipmentFilter.DONE -> shipments.filter { it.status in doneStatuses }
                ShipmentFilter.CANCELLED -> shipments.filter { it.status in cancelledStatuses }
            }.map { CustomerActivityItem.Cargo(it) }

            val winchFiltered = when (selectedFilter) {
                ShipmentFilter.ALL -> winchRequests
                ShipmentFilter.ACTIVE -> winchRequests.filter { it.status in setOf(WinchStatus.PENDING_BIDS, WinchStatus.ACCEPTED, WinchStatus.IN_TRANSIT, WinchStatus.RESCUED) }
                ShipmentFilter.DONE -> winchRequests.filter { it.status == WinchStatus.COMPLETED }
                ShipmentFilter.CANCELLED -> winchRequests.filter { it.status == WinchStatus.CANCELLED }
            }.map { CustomerActivityItem.Winch(it, pendingWinchBidCounts[it.id] ?: 0) }

            return (cargoFiltered + winchFiltered).sortedWith(
                compareByDescending<CustomerActivityItem> { it.isActive }
                    .thenByDescending { it.createdAtEpochMs }
            )
        }
}

@HiltViewModel
class ShipmentsViewModel @Inject constructor(
    private val observeMyShipments: ObserveMyShipmentsUseCase,
    private val winchRepository: WinchRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ShipmentsUiState())
    val state: StateFlow<ShipmentsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        observe()
    }

    fun onFilterSelected(filter: ShipmentFilter) {
        _state.update { it.copy(selectedFilter = filter) }
    }

    fun retry() = observe()

    private fun observe() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            authRepository.session
                .flatMapLatest { session ->
                    val customerId = session?.userId
                    if (customerId == null) {
                        _state.update {
                            it.copy(isLoading = false, shipments = emptyList(), winchRequests = emptyList(), pendingWinchBidCounts = emptyMap(), errorMessage = null)
                        }
                        return@flatMapLatest flowOf(Triple(emptyList<Shipment>(), emptyList<WinchRequest>(), emptyMap<String, Int>()))
                    }
                    combine(
                        observeMyShipments(customerId),
                        winchRepository.observeCustomerRequests(customerId),
                    ) { shipments, requests ->
                        Triple(shipments, requests, requests.filter { it.status == WinchStatus.PENDING_BIDS })
                    }.flatMapLatest { (shipments, requests, pendingReqs) ->
                        if (pendingReqs.isEmpty()) {
                            flowOf(Triple(shipments, requests, emptyMap<String, Int>()))
                        } else {
                            combine(
                                pendingReqs.map { req ->
                                    winchRepository.observeBidsForRequest(req.id).map { bids ->
                                        req.id to bids.count { it.status == BidStatus.PENDING }
                                    }
                                }
                            ) { countsArray ->
                                Triple(shipments, requests, countsArray.toMap())
                            }
                        }
                    }
                }
                .collect { (shipments, requests, bidCounts) ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            shipments = shipments,
                            winchRequests = requests,
                            pendingWinchBidCounts = bidCounts,
                            errorMessage = null,
                        )
                    }
                }
        }
    }
}
