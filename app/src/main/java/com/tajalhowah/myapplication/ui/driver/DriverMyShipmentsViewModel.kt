package com.tajalhowah.myapplication.ui.driver

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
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

data class DriverMyShipmentsUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
    @StringRes val errorMessage: Int? = null,
)

@HiltViewModel
class DriverMyShipmentsViewModel @Inject constructor(
    private val shipmentRepository: ShipmentRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DriverMyShipmentsUiState())
    val state: StateFlow<DriverMyShipmentsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            authRepository.session
                .flatMapLatest { session ->
                    val driverId = session?.userId
                    if (driverId == null) {
                        return@flatMapLatest flowOf(Result.success(emptyList<Shipment>()))
                    }

                    flow {
                        try {
                            emitAll(
                                shipmentRepository.observeDriverShipments(driverId)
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
