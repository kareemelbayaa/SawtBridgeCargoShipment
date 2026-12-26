package com.tajalhowah.myapplication.ui.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.data.location.GeoMath
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.RouteInfo
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.DeviceLocationRepository
import com.tajalhowah.myapplication.domain.repository.RouteRepository
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.UpdateShipmentStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.ceil

enum class DriverRouteLeg {
    TO_PICKUP,
    TO_DROPOFF,
}

enum class DriverDirectionsAction {
    START_NAVIGATION,
    START_LOADING,
    START_TRANSIT,
    END_TRIP,
}

data class DriverDirectionsUiState(
    val isLoadingShipment: Boolean = true,
    val shipmentLoadFailed: Boolean = false,
    val shipment: Shipment? = null,
    val session: AuthSession? = null,
    val leg: DriverRouteLeg? = null,
    val route: RouteInfo? = null,
    val currentDriverLocation: GeoPoint? = null,
    val isNavigating: Boolean = false,
    val isSimulatedArrival: Boolean = false,
    val driverLocationUnavailable: Boolean = false,
    val isFetchingRoute: Boolean = false,
    val isUpdatingStatus: Boolean = false,
    val statusUpdateError: Boolean = false,
) {
    val isAssignedDriver: Boolean
        get() = session?.isDriver == true && shipment?.assignedDriverId == session.userId

    val action: DriverDirectionsAction?
        get() = shipment?.status?.let { driverDirectionsAction(it, isNavigating) }

    val distanceKm: Double?
        get() = route?.distanceMeters?.div(1000.0)

    val etaMinutes: Int?
        get() = route?.durationSeconds?.let { seconds ->
            if (seconds <= 0.0) 0 else ceil(seconds / 60.0).toInt()
        }

    val hasArrived: Boolean
        get() {
            if (isSimulatedArrival) return true
            val shipment = shipment ?: return false
            val destination = routeDestination(shipment, leg) ?: return false
            val location = currentDriverLocation ?: return false
            return GeoMath.distanceKm(location, destination) * 1000.0 <= ARRIVAL_RADIUS_METERS
        }

    companion object {
        const val ARRIVAL_RADIUS_METERS = 200.0
    }
}

@HiltViewModel
class DriverDirectionsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val trackShipment: TrackShipmentUseCase,
    private val authRepository: AuthRepository,
    private val deviceLocationRepository: DeviceLocationRepository,
    private val routeRepository: RouteRepository,
    private val updateShipmentStatus: UpdateShipmentStatusUseCase,
) : ViewModel() {

    private val shipmentId: String = checkNotNull(savedStateHandle["shipmentId"])
    private val _state = MutableStateFlow(
        DriverDirectionsUiState(
            isNavigating = savedStateHandle[IS_NAVIGATING_KEY] ?: false,
        ),
    )
    val state: StateFlow<DriverDirectionsUiState> = _state.asStateFlow()

    private var routeJob: Job? = null
    private var shipmentJob: Job? = null
    private var locationJob: Job? = null
    private var activeRouteKey: RouteRequestKey? = null

    init {
        loadShipment()
    }

    fun retryShipment() = loadShipment()

    private fun loadShipment() {
        shipmentJob?.cancel()
        shipmentJob = viewModelScope.launch {
            _state.update { it.copy(isLoadingShipment = true, shipmentLoadFailed = false) }
            combine(authRepository.session, trackShipment(shipmentId)) { session, shipment ->
                session to shipment
            }
                .catch { error ->
                    if (error is CancellationException) throw error
                    _state.update {
                        it.copy(isLoadingShipment = false, shipmentLoadFailed = true)
                    }
                }
                .collect { (session, shipment) ->
                    if (shipment == null) {
                        routeJob?.cancel()
                        activeRouteKey = null
                        _state.update {
                            it.copy(
                                isLoadingShipment = false,
                                shipmentLoadFailed = true,
                                shipment = null,
                                session = session,
                                leg = null,
                                route = null,
                                isFetchingRoute = false,
                            )
                        }
                        return@collect
                    }
                    val leg = selectRouteLeg(shipment.status)
                    _state.update {
                        it.copy(
                            isLoadingShipment = false,
                            shipmentLoadFailed = false,
                            shipment = shipment,
                            session = session,
                            leg = leg,
                        )
                    }
                    if (
                        _state.value.isNavigating ||
                        shipment.status in setOf(
                            ShipmentStatus.PICKUP_SCHEDULED,
                            ShipmentStatus.IN_TRANSIT,
                            ShipmentStatus.OUT_FOR_DELIVERY,
                            ShipmentStatus.DELIVERED,
                        )
                    ) startLocationUpdates()
                    val request = createRouteRequest(shipment, leg)
                    if (request == null) {
                        activeRouteKey = null
                        routeJob?.cancel()
                        _state.update {
                            it.copy(
                                route = null,
                                isFetchingRoute = false,
                                driverLocationUnavailable = leg == DriverRouteLeg.TO_PICKUP,
                            )
                        }
                    } else if (request.key != activeRouteKey) {
                        activeRouteKey = request.key
                        _state.update { it.copy(driverLocationUnavailable = false) }
                        loadRoute(request)
                    }
                }
        }
    }

    fun retryRoute() {
        val shipment = _state.value.shipment ?: return
        viewModelScope.launch {
            val request = createRouteRequest(shipment, _state.value.leg)
            if (request == null) {
                _state.update {
                    it.copy(
                        route = null,
                        isFetchingRoute = false,
                        driverLocationUnavailable = it.leg == DriverRouteLeg.TO_PICKUP,
                    )
                }
            } else {
                activeRouteKey = request.key
                _state.update { it.copy(driverLocationUnavailable = false) }
                loadRoute(request)
            }
        }
    }

    fun startNavigation() {
        val current = _state.value
        if (
            !current.isAssignedDriver ||
            current.action != DriverDirectionsAction.START_NAVIGATION
        ) return

        savedStateHandle[IS_NAVIGATING_KEY] = true
        _state.update { it.copy(isNavigating = true, isSimulatedArrival = false) }
        startLocationUpdates()
    }

    fun simulateArrival() {
        _state.update { it.copy(isSimulatedArrival = true) }
    }

    fun advanceTrip(onTripCompleted: () -> Unit) {
        val current = _state.value
        val shipment = current.shipment ?: return
        val action = current.action ?: return
        if (
            !current.isAssignedDriver ||
            current.isUpdatingStatus ||
            action == DriverDirectionsAction.START_NAVIGATION ||
            (action.requiresArrival() && !current.hasArrived)
        ) return

        val nextStatus = statusAfterDriverAction(action) ?: return
        _state.update {
            it.copy(
                isUpdatingStatus = true,
                statusUpdateError = false,
                isSimulatedArrival = false,
            )
        }
        viewModelScope.launch {
            try {
                updateShipmentStatus(shipment.id, nextStatus)
                    .onFailure { error ->
                        if (error is CancellationException) throw error
                        _state.update {
                            it.copy(isUpdatingStatus = false, statusUpdateError = true)
                        }
                    }
                    .onSuccess {
                        _state.update {
                            it.copy(isUpdatingStatus = false, statusUpdateError = false)
                        }
                        if (action == DriverDirectionsAction.END_TRIP) {
                            savedStateHandle[IS_NAVIGATING_KEY] = false
                            locationJob?.cancel()
                            onTripCompleted()
                        }
                    }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _state.update {
                    it.copy(isUpdatingStatus = false, statusUpdateError = true)
                }
            }
        }
    }

    private fun startLocationUpdates() {
        if (locationJob?.isActive == true) return
        locationJob = viewModelScope.launch {
            while (true) {
                val location = currentDeviceLocationOrNull()
                    ?: _state.value.shipment?.driverCurrentLocation?.point
                if (location != null) {
                    _state.update { it.copy(currentDriverLocation = location) }
                }
                delay(4_000L)
            }
        }
    }

    private suspend fun createRouteRequest(shipment: Shipment, leg: DriverRouteLeg?): RouteRequest? {
        val currentLocation = currentDeviceLocationOrNull()
            ?: shipment.driverCurrentLocation?.point
        if (currentLocation != null) {
            _state.update { it.copy(currentDriverLocation = currentLocation) }
        }
        val origin: GeoPoint
        val destination: GeoPoint
        when (leg) {
            DriverRouteLeg.TO_PICKUP -> {
                origin = currentLocation ?: return null
                _state.update {
                    it.copy(
                        currentDriverLocation = origin,
                        driverLocationUnavailable = false,
                    )
                }
                destination = shipment.pickupLocation.point
            }
            DriverRouteLeg.TO_DROPOFF -> {
                origin = shipment.pickupLocation.point
                destination = shipment.dropoffLocation.point
            }
            null -> return null
        }
        return RouteRequest(RouteRequestKey(leg, origin, destination), origin, destination)
    }

    private suspend fun currentDeviceLocationOrNull(): GeoPoint? = try {
        deviceLocationRepository.currentLocation()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }

    private fun loadRoute(request: RouteRequest) {
        routeJob?.cancel()
        _state.update {
            it.copy(route = buildDirectFallbackRoute(request.from, request.to), isFetchingRoute = true)
        }
        routeJob = viewModelScope.launch {
            try {
                val route = routeRepository.getDrivingRoute(request.from, request.to).getOrThrow()
                if (activeRouteKey == request.key) {
                    _state.update { it.copy(route = route, isFetchingRoute = false) }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                if (activeRouteKey == request.key) {
                    _state.update {
                        it.copy(
                            route = buildDirectFallbackRoute(request.from, request.to),
                            isFetchingRoute = false,
                        )
                    }
                }
            }
        }
    }

    private data class RouteRequestKey(
        val leg: DriverRouteLeg,
        val from: GeoPoint,
        val to: GeoPoint,
    )

    private data class RouteRequest(
        val key: RouteRequestKey,
        val from: GeoPoint,
        val to: GeoPoint,
    )

    private companion object {
        const val IS_NAVIGATING_KEY = "isNavigating"
    }
}

internal fun selectRouteLeg(status: ShipmentStatus): DriverRouteLeg? = when (status) {
    ShipmentStatus.ACCEPTED,
    ShipmentStatus.ASSIGNED,
    ShipmentStatus.PICKUP_SCHEDULED,
    ShipmentStatus.LOADING,
    -> DriverRouteLeg.TO_PICKUP
    ShipmentStatus.IN_TRANSIT,
    ShipmentStatus.OUT_FOR_DELIVERY,
    ShipmentStatus.DELIVERED,
    -> DriverRouteLeg.TO_DROPOFF
    else -> null
}

internal fun driverDirectionsAction(
    status: ShipmentStatus,
    isNavigating: Boolean,
): DriverDirectionsAction? = when (status) {
    ShipmentStatus.ACCEPTED, ShipmentStatus.ASSIGNED ->
        if (isNavigating) DriverDirectionsAction.START_LOADING else DriverDirectionsAction.START_NAVIGATION
    ShipmentStatus.PICKUP_SCHEDULED -> DriverDirectionsAction.START_LOADING
    ShipmentStatus.LOADING -> DriverDirectionsAction.START_TRANSIT
    ShipmentStatus.IN_TRANSIT,
    ShipmentStatus.OUT_FOR_DELIVERY,
    ShipmentStatus.DELIVERED,
    -> DriverDirectionsAction.END_TRIP
    else -> null
}

internal fun statusAfterDriverAction(action: DriverDirectionsAction): ShipmentStatus? = when (action) {
    DriverDirectionsAction.START_NAVIGATION -> null
    DriverDirectionsAction.START_LOADING -> ShipmentStatus.LOADING
    DriverDirectionsAction.START_TRANSIT -> ShipmentStatus.IN_TRANSIT
    DriverDirectionsAction.END_TRIP -> ShipmentStatus.COMPLETED
}

private fun DriverDirectionsAction.requiresArrival(): Boolean =
    this == DriverDirectionsAction.START_LOADING || this == DriverDirectionsAction.END_TRIP

internal fun buildDirectFallbackRoute(from: GeoPoint, to: GeoPoint): RouteInfo {
    val distanceKm = GeoMath.distanceKm(from, to)
    val durationMinutes = GeoMath.estimatedDurationMinutes(distanceKm)
    return RouteInfo(
        points = listOf(from, to),
        distanceMeters = distanceKm * 1000.0,
        durationSeconds = durationMinutes * 60.0,
        isFallback = true,
    )
}

private fun routeDestination(shipment: Shipment, leg: DriverRouteLeg?): GeoPoint? = when (leg) {
    DriverRouteLeg.TO_PICKUP -> shipment.pickupLocation.point
    DriverRouteLeg.TO_DROPOFF -> shipment.dropoffLocation.point
    null -> null
}
