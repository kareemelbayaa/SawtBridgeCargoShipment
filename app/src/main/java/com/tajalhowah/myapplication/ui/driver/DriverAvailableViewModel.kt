package com.tajalhowah.myapplication.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.ui.components.LocaleHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverAvailableUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class DriverAvailableViewModel @Inject constructor(
    private val shipmentRepository: ShipmentRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DriverAvailableUiState())
    val state: StateFlow<DriverAvailableUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            shipmentRepository.observeAllShipments()
                .catch { e ->
                    _state.update { it.copy(isLoading = false, errorMessage = e.message ?: (if (LocaleHelper.isArabicLocale()) "تعذر تحميل الشحنات المتاحة" else "Could not load available shipments")) }
                }
                .collect { list ->
                    val available = list.filter { it.canAcceptBids() }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            shipments = available.sortedByDescending { s -> s.createdAtEpochMs },
                            errorMessage = null,
                        )
                    }
                }
        }
    }
}
