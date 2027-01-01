package com.tajalhowah.myapplication.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import kotlinx.coroutines.CancellationException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverAvailableUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
    val errorMessage: Int? = null,
)

@HiltViewModel
class DriverAvailableViewModel @Inject constructor(
    private val shipmentRepository: ShipmentRepository,
    private val authRepository: AuthRepository,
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
            combine(
                authRepository.session,
                shipmentRepository.observeAllShipments(),
            ) { session, list ->
                val vehicleType = session?.driverProfile?.vehicleType
                val isCargoDriver = vehicleType != null && vehicleType != VehicleType.WINCH
                if (!isCargoDriver) {
                    emptyList()
                } else {
                    list.filter { it.canAcceptBids() }
                        .sortedByDescending { s -> s.createdAtEpochMs }
                }
            }
                .catch { e ->
                    if (e is CancellationException) throw e
                    _state.update { it.copy(isLoading = false, errorMessage = R.string.error_load_available) }
                }
                .collect { available ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            shipments = available,
                            errorMessage = null,
                        )
                    }
                }
        }
    }
}
