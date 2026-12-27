package com.tajalhowah.myapplication.ui.shipments

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.usecase.ObserveMyShipmentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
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

data class ShipmentsUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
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
}

@HiltViewModel
class ShipmentsViewModel @Inject constructor(
    private val observeMyShipments: ObserveMyShipmentsUseCase,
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
                            it.copy(isLoading = false, shipments = emptyList(), errorMessage = null)
                        }
                        return@flatMapLatest flowOf(Result.success(emptyList<Shipment>()))
                    }
                    flow {
                        try {
                            emitAll(
                                observeMyShipments(customerId)
                                    .map { Result.success(it) }
                            )
                        } catch (e: Throwable) {
                            if (e is CancellationException) throw e
                            emit(Result.failure(e))
                        }
                    }
                }
                .collect { result ->
                val shipments = result.getOrNull() ?: emptyList()
                _state.update {
                    it.copy(
                        isLoading = false,
                        shipments = shipments.sortedByDescending { s -> s.createdAtEpochMs },
                        errorMessage = if (result.isFailure) R.string.error_load_shipments else null,
                    )
                }
            }
        }
    }
}
