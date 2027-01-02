package com.tajalhowah.myapplication.ui.driver

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.DriverBadgeEvaluator
import com.tajalhowah.myapplication.domain.model.DriverBadgeTier
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class DriverMyShipmentsUiState(
    val isLoading: Boolean = true,
    val shipments: List<Shipment> = emptyList(),
    val winchRequests: List<WinchRequest> = emptyList(),
    @StringRes val errorMessage: Int? = null,
    val driverName: String = "",
    val driverRating: Float? = null,
    val completedTrips: Int = 0,
    val badgeTier: DriverBadgeTier = DriverBadgeTier.NONE,
    val todayEarnings: Money = Money(0, "EGP"),
    val weekEarnings: Money = Money(0, "EGP"),
)

@HiltViewModel
class DriverMyShipmentsViewModel @Inject constructor(
    private val shipmentRepository: ShipmentRepository,
    private val winchRepository: WinchRepository,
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
                        return@flatMapLatest flowOf(
                            Triple<com.tajalhowah.myapplication.domain.model.AuthSession?, Result<List<Shipment>>, Result<List<WinchRequest>>>(
                                null,
                                Result.success(emptyList<Shipment>()),
                                Result.success(emptyList<WinchRequest>()),
                            )
                        )
                    }

                    val shipmentsFlow = resultFlow {
                        shipmentRepository.observeDriverShipments(driverId)
                    }
                    val winchFlow = resultFlow {
                        winchRepository.observeDriverRequests(driverId)
                    }
                    combine(shipmentsFlow, winchFlow) { shipmentsResult, winchResult ->
                        Triple(session, shipmentsResult, winchResult)
                    }
                }
                .collect { (session, shipmentsResult, winchResult) ->
                    val shipments = shipmentsResult.getOrNull() ?: emptyList()
                    val winchRequests = winchResult.getOrNull() ?: emptyList()
                    val now = System.currentTimeMillis()
                    val user = session?.user
                    val profile = session?.driverProfile
                    val rating = user?.rating ?: profile?.rating
                    val completedTrips = user?.completedShipments ?: profile?.completedShipments ?: 0
                    val verified = user?.isVerified == true
                    _state.update {
                        it.copy(
                            isLoading = false,
                            shipments = shipments.sortedByDescending { shipment -> shipment.updatedAtEpochMs },
                            winchRequests = winchRequests.sortedByDescending { request -> request.updatedAtEpochMs },
                            errorMessage = if (shipmentsResult.isFailure || winchResult.isFailure) {
                                R.string.error_load_shipments
                            } else {
                                null
                            },
                            driverName = user?.name.orEmpty(),
                            driverRating = rating,
                            completedTrips = completedTrips,
                            badgeTier = DriverBadgeEvaluator.evaluate(
                                isKycApproved = verified,
                                rating = rating,
                                completedShipments = completedTrips,
                                recentCancellationRate = 0f,
                            ),
                            todayEarnings = calculateEarnings(shipments, winchRequests, startOfToday(now)),
                            weekEarnings = calculateEarnings(shipments, winchRequests, startOfSevenDayWindow(now)),
                        )
                    }
                }
        }
    }

    private fun <T> resultFlow(block: () -> Flow<T>): Flow<Result<T>> = flow {
        try {
            emitAll(block().map { Result.success(it) })
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            emit(Result.failure(e))
        }
    }

    private fun calculateEarnings(
        shipments: List<Shipment>,
        winchRequests: List<WinchRequest>,
        fromEpochMs: Long,
    ): Money {
        var minorUnits = 0L
        shipments.forEach { shipment ->
            val isCompleted = shipment.status == ShipmentStatus.DELIVERED ||
                shipment.status == ShipmentStatus.COMPLETED
            if (isCompleted && shipment.updatedAtEpochMs >= fromEpochMs) {
                val amount = shipment.finalPrice ?: shipment.maxBudget
                minorUnits += amount?.minorUnits ?: 0L
            }
        }
        winchRequests.forEach { request ->
            if (request.status == WinchStatus.COMPLETED && request.updatedAtEpochMs >= fromEpochMs) {
                minorUnits += request.finalPrice?.minorUnits ?: 0L
            }
        }
        return Money(minorUnits, "EGP")
    }

    private fun startOfToday(nowEpochMs: Long): Long = Calendar.getInstance().apply {
        timeInMillis = nowEpochMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun startOfSevenDayWindow(nowEpochMs: Long): Long = Calendar.getInstance().apply {
        timeInMillis = startOfToday(nowEpochMs)
        add(Calendar.DAY_OF_YEAR, -6)
    }.timeInMillis
}
