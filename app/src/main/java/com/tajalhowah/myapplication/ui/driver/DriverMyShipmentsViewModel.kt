package com.tajalhowah.myapplication.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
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

data class DriverMyShipmentsUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class DriverMyShipmentsViewModel @Inject constructor(
    private val shipmentRepository: ShipmentRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DriverMyShipmentsUiState())
    val state: StateFlow<DriverMyShipmentsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            authRepository.session
                .flatMapLatest { session ->
                    val driverId = session?.userId
                    if (driverId == null) {
                        return@flatMapLatest flowOf(emptyList<Shipment>())
                    }

                    shipmentRepository.observeDriverShipments(driverId)
                        .catch { e ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = e.message ?: "Failed to load shipments",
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
