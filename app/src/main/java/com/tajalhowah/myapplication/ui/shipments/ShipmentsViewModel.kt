package com.tajalhowah.myapplication.ui.shipments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.usecase.ObserveMyShipmentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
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
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            observeMyShipments(DEMO_CUSTOMER_ID)
                .catch { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "تعذر تحميل الشحنات",
                        )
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

    companion object {
        const val DEMO_CUSTOMER_ID = "cust-demo"
    }
}
