package com.tajalhowah.myapplication.ui.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.data.location.GeoMath
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.RouteInfo
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.TripNotificationPayload
import com.tajalhowah.myapplication.domain.model.asCurrentTripStatus
import com.tajalhowah.myapplication.domain.model.label
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.NoOpTripEventNotifier
import com.tajalhowah.myapplication.domain.repository.RouteRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentAlertNotifier
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.domain.repository.TripEventNotifier
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import com.tajalhowah.myapplication.domain.usecase.UpdateShipmentStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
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
    val alertUnavailable: Boolean = false,
    val demoLocationUpdateError: Boolean = false,
) {
    val isAssignedDriver: Boolean
        get() = session?.isDriver == true && shipment?.assignedDriverId == session.userId

    val action: DriverDirectionsAction?
        get() = shipment?.status?.let(::driverDirectionsAction)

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
            return shipment.status in setOf(
                ShipmentStatus.ARRIVED_AT_PICKUP,
                ShipmentStatus.LOADING,
            )
        }

}

@HiltViewModel
class DriverDirectionsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val trackShipment: TrackShipmentUseCase,
    private val authRepository: AuthRepository,
    private val routeRepository: RouteRepository,
    private val updateShipmentStatus: UpdateShipmentStatusUseCase,
    private val shipmentRepository: ShipmentRepository,
    private val shipmentAlertNotifier: ShipmentAlertNotifier,
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
) : ViewModel() {

    private val shipmentId: String = checkNotNull(savedStateHandle["shipmentId"])
    private val _state = MutableStateFlow(DriverDirectionsUiState())
    val state: StateFlow<DriverDirectionsUiState> = _state.asStateFlow()

    private var routeJob: Job? = null
    private var shipmentJob: Job? = null
    private var activeRouteKey: RouteRequestKey? = null
    private var legacyMigrationPending = false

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
                    val simulatedLocation = shipment.driverCurrentLocation?.point
                        ?: _state.value.currentDriverLocation
                        ?: demoStartPoint(shipment.pickupLocation.point)
                    val leg = selectRouteLeg(shipment.status)
                    _state.update {
                        it.copy(
                            isLoadingShipment = false,
                            shipmentLoadFailed = false,
                            shipment = shipment,
                            session = session,
                            leg = leg,
                            currentDriverLocation = simulatedLocation,
                            isNavigating = shipment.status in setOf(
                                ShipmentStatus.EN_ROUTE_TO_PICKUP,
                                ShipmentStatus.ARRIVED_AT_PICKUP,
                                ShipmentStatus.LOADING,
                                ShipmentStatus.IN_TRANSIT,
                                ShipmentStatus.PICKUP_SCHEDULED,
                            ),
                        )
                    }
                    if (
                        session?.isDriver == true &&
                        shipment.assignedDriverId == session.userId &&
                        shipment.status == ShipmentStatus.PICKUP_SCHEDULED
                    ) {
                        migrateLegacyPickupStatus()
                    }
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

    private fun migrateLegacyPickupStatus() {
        if (legacyMigrationPending || _state.value.isUpdatingStatus) return
        legacyMigrationPending = true
        transitionStatus(ShipmentStatus.EN_ROUTE_TO_PICKUP) {
            legacyMigrationPending = false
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

    fun startNavigation(postAlert: Boolean) {
        val current = _state.value
        val shipment = current.shipment ?: return
        if (
            !current.isAssignedDriver ||
            current.action != DriverDirectionsAction.START_NAVIGATION
        ) return

        transitionStatus(ShipmentStatus.EN_ROUTE_TO_PICKUP) {
            _state.update { it.copy(isNavigating = true, isSimulatedArrival = false) }
            publishDemoLocation(current.currentDriverLocation ?: demoStartPoint(shipment.pickupLocation.point))
            val session = current.session
            val profile = session?.driverProfile
            val rating = session?.user?.rating ?: profile?.rating
            val payload = session?.let {
                TripNotificationPayload(
                    shipmentId = shipment.id,
                    driverName = it.user.name,
                    driverRating = rating?.let { value -> String.format(Locale.US, "%.1f", value) } ?: "—",
                    vehicleType = profile?.vehicleType?.label ?: "—",
                    plateNumber = profile?.vehiclePlate ?: "—",
                    phoneNumber = it.user.phone ?: "—",
                )
            }
            val sent = postAlert && payload?.let(shipmentAlertNotifier::notifyNavigationStarted) == true
            _state.update { it.copy(alertUnavailable = !sent) }
        }
    }

    fun simulateArrival() {
        val current = _state.value
        val shipment = current.shipment ?: return
        if (!current.isAssignedDriver || current.isUpdatingStatus) return
        when (shipment.status) {
            ShipmentStatus.EN_ROUTE_TO_PICKUP, ShipmentStatus.PICKUP_SCHEDULED -> {
                val pickup = shipment.pickupLocation.point
                transitionStatus(ShipmentStatus.ARRIVED_AT_PICKUP) {
                    publishDemoLocation(pickup)
                    _state.update {
                        it.copy(alertUnavailable = !shipmentAlertNotifier.notifyPickupArrival(shipmentId))
                    }
                }
            }
            ShipmentStatus.IN_TRANSIT -> {
                val dropoff = shipment.dropoffLocation.point
                publishDemoLocation(dropoff)
                _state.update { it.copy(isSimulatedArrival = true) }
            }
            else -> Unit
        }
    }

    fun advanceTrip(onTripCompleted: () -> Unit) {
        val current = _state.value
        val action = current.action ?: return
        if (
            !current.isAssignedDriver ||
            current.isUpdatingStatus ||
            action == DriverDirectionsAction.START_NAVIGATION ||
            (action.requiresArrival() && !current.hasArrived)
        ) return

        val nextStatus = statusAfterDriverAction(action)
        transitionStatus(nextStatus) {
            if (action == DriverDirectionsAction.END_TRIP) {
                _state.update { it.copy(isNavigating = false) }
                onTripCompleted()
            }
        }
    }

    private fun transitionStatus(nextStatus: ShipmentStatus, onSuccess: () -> Unit = {}) {
        val shipment = _state.value.shipment ?: return
        if (_state.value.isUpdatingStatus) return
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
                        _state.update { it.copy(isUpdatingStatus = false, statusUpdateError = true) }
                        if (nextStatus == ShipmentStatus.EN_ROUTE_TO_PICKUP) legacyMigrationPending = false
                    }
                    .onSuccess { updated ->
                        _state.update {
                            it.copy(
                                shipment = updated,
                                isUpdatingStatus = false,
                                statusUpdateError = false,
                            )
                        }
                        if (nextStatus != ShipmentStatus.ARRIVED_AT_PICKUP) {
                            tripEventNotifier.notifyEvent(
                                notificationId = "shipment-trip-status-${shipment.id}-${nextStatus.name}",
                                titleRes = R.string.notif_trip_status_title,
                                bodyRes = R.string.notif_trip_status_body,
                                bodyArgs = listOf(nextStatus.label),
                                shipmentId = shipment.id,
                            )
                        }
                        onSuccess()
                    }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _state.update { it.copy(isUpdatingStatus = false, statusUpdateError = true) }
                if (nextStatus == ShipmentStatus.EN_ROUTE_TO_PICKUP) legacyMigrationPending = false
            }
        }
    }

    private fun publishDemoLocation(point: GeoPoint) {
        _state.update {
            it.copy(currentDriverLocation = point, demoLocationUpdateError = false)
        }
        viewModelScope.launch {
            shipmentRepository.updateDriverLocation(
                shipmentId,
                DriverLocation(point = point, updatedAtEpochMs = System.currentTimeMillis()),
            ).onFailure {
                _state.update { state -> state.copy(demoLocationUpdateError = true) }
            }
        }
    }

    private suspend fun createRouteRequest(shipment: Shipment, leg: DriverRouteLeg?): RouteRequest? {
        val currentLocation = shipment.driverCurrentLocation?.point
            ?: _state.value.currentDriverLocation
            ?: demoStartPoint(shipment.pickupLocation.point)
        _state.update { it.copy(currentDriverLocation = currentLocation) }
        val origin: GeoPoint
        val destination: GeoPoint
        when (leg) {
            DriverRouteLeg.TO_PICKUP -> {
                origin = currentLocation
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

}

internal fun selectRouteLeg(status: ShipmentStatus): DriverRouteLeg? = when (status.asCurrentTripStatus()) {
    ShipmentStatus.ACCEPTED,
    ShipmentStatus.ASSIGNED,
    ShipmentStatus.PICKUP_SCHEDULED,
    ShipmentStatus.EN_ROUTE_TO_PICKUP,
    ShipmentStatus.ARRIVED_AT_PICKUP,
    ShipmentStatus.LOADING,
    -> DriverRouteLeg.TO_PICKUP
    ShipmentStatus.IN_TRANSIT,
    ShipmentStatus.OUT_FOR_DELIVERY,
    ShipmentStatus.DELIVERED,
    -> DriverRouteLeg.TO_DROPOFF
    else -> null
}

internal fun driverDirectionsAction(status: ShipmentStatus): DriverDirectionsAction? =
    when (status.asCurrentTripStatus()) {
        ShipmentStatus.ACCEPTED -> DriverDirectionsAction.START_NAVIGATION
        ShipmentStatus.ASSIGNED -> DriverDirectionsAction.START_NAVIGATION
        ShipmentStatus.PICKUP_SCHEDULED -> DriverDirectionsAction.START_NAVIGATION
        ShipmentStatus.ARRIVED_AT_PICKUP -> DriverDirectionsAction.START_LOADING
        ShipmentStatus.LOADING -> DriverDirectionsAction.START_TRANSIT
        ShipmentStatus.IN_TRANSIT,
        ShipmentStatus.OUT_FOR_DELIVERY,
        ShipmentStatus.DELIVERED,
        -> DriverDirectionsAction.END_TRIP
        else -> null
    }

internal fun statusAfterDriverAction(action: DriverDirectionsAction): ShipmentStatus = when (action) {
    DriverDirectionsAction.START_NAVIGATION -> ShipmentStatus.EN_ROUTE_TO_PICKUP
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

internal fun demoStartPoint(pickup: GeoPoint): GeoPoint = GeoPoint(
    latitude = (pickup.latitude - 0.01).coerceIn(-90.0, 90.0),
    longitude = (pickup.longitude - 0.01).coerceIn(-180.0, 180.0),
)
