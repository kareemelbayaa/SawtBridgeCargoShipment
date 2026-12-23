package com.tajalhowah.myapplication.ui.shipments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.usecase.ObserveMyShipmentsUseCase
import com.tajalhowah.myapplication.ui.components.LocaleHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShipmentsUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
    val errorMessage: String? = null,
    val selectedFilter: ShipmentStatus? = null,
) {
    val filtered: List<Shipment>
        get() = if (selectedFilter == null) shipments else shipments.filter { it.status == selectedFilter }

    val showCounts: Boolean get() = shipments.isNotEmpty()
}

@HiltViewModel
class ShipmentsViewModel @Inject constructor(
    private val observeMyShipments: ObserveMyShipmentsUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ShipmentsUiState())
    val state: StateFlow<ShipmentsUiState> = _state.asStateFlow()

    init {
        observe()
    }

    fun onFilterSelected(status: ShipmentStatus?) {
        _state.update { it.copy(selectedFilter = status) }
    }

    fun retry() = observe()

    private fun observe() {
        viewModelScope.launch {
            authRepository.session
                .flatMapLatest { session ->
                    val customerId = session?.userId
                    if (customerId == null) {
                        return@flatMapLatest flowOf(emptyList<Shipment>())
                    }
                    observeMyShipments(customerId)
                        .catch { e ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = e.message ?: "تعذر تحميل الشحنات",
                                )
                            }
                            flowOf(emptyList<Shipment>())
                        }
                }
                .collect { shipments ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            shipments = shipments.sortedByDescending { s -> s.createdAtEpochMs },
                            errorMessage = null,
                        )
                    }
                }
        }
    }
}
