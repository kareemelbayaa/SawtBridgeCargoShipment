package com.tajalhowah.myapplication.ui.tracking

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.BuildConfig
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.data.notification.TripNotificationHelper
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.LoadingState
import com.tajalhowah.myapplication.ui.map.EgyptDefaults
import com.tajalhowah.myapplication.ui.map.MapMarker
import com.tajalhowah.myapplication.ui.map.MapMarkerKind
import com.tajalhowah.myapplication.ui.map.MapState
import com.tajalhowah.myapplication.ui.map.SawtMapView
import java.util.Locale

@Composable
fun DriverDirectionsScreen(
    onBack: () -> Unit,
    onOpenReceipt: () -> Unit,
    viewModel: DriverDirectionsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var recenterKey by remember { mutableIntStateOf(0) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.startNavigation(postAlert = granted && TripNotificationHelper.hasPermission(context))
    }

    val shipment = state.shipment
    val destination = shipment?.let { routeDestination(it, state.leg) }
    val routePoints = state.route?.points.orEmpty()
    val center = when {
        state.isNavigating && state.currentDriverLocation != null -> checkNotNull(state.currentDriverLocation)
        routePoints.isNotEmpty() -> com.tajalhowah.myapplication.data.location.GeoMath.boundsCenter(routePoints)
        destination != null -> destination
        else -> EgyptDefaults.CAIRO
    }
    val zoom = when {
        (state.distanceKm ?: 0.0) < 2.0 -> 15.0
        (state.distanceKm ?: 0.0) < 10.0 -> 12.0
        (state.distanceKm ?: 0.0) < 30.0 -> 10.5
        else -> 8.5
    }
    val markers = shipment?.let {
        directionMarkers(it, state.currentDriverLocation, state.leg)
    }.orEmpty()
    val density = LocalDensity.current
    var bottomPanelHeightPx by remember { mutableIntStateOf(0) }
    val bottomPanelHeight = with(density) {
        if (bottomPanelHeightPx == 0) 220.dp else bottomPanelHeightPx.toDp()
    }

    Box(Modifier.fillMaxSize()) {
        SawtMapView(
            state = MapState(
                center = center,
                zoom = zoom,
                markers = markers,
                routePoints = routePoints,
                routeIsFallback = state.route?.isFallback == true,
                recenterKey = recenterKey,
            ),
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = CircleShape,
                shadowElevation = 6.dp,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                    )
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 6.dp,
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        stringResource(R.string.directions_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(
                            when (state.leg) {
                                DriverRouteLeg.TO_PICKUP -> R.string.directions_to_pickup
                                DriverRouteLeg.TO_DROPOFF -> R.string.directions_to_dropoff
                                null -> R.string.directions_title
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 16.dp,
                    bottom = bottomPanelHeight + 16.dp,
                ),
            color = MaterialTheme.colorScheme.surface,
            shape = CircleShape,
            shadowElevation = 8.dp,
        ) {
            IconButton(onClick = { recenterKey++ }) {
                Icon(
                    Icons.Filled.MyLocation,
                    contentDescription = stringResource(R.string.directions_recenter),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { bottomPanelHeightPx = it.height },
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            shadowElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when {
                    state.isLoadingShipment -> LoadingState(stringResource(R.string.loading))
                    state.shipmentLoadFailed -> ErrorState(
                        message = stringResource(R.string.directions_load_error),
                        onRetry = viewModel::retryShipment,
                    )
                    shipment != null -> {
                        if (state.route != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                DirectionMetric(
                                    label = stringResource(R.string.directions_distance_label),
                                    value = stringResource(
                                        R.string.directions_distance_fmt,
                                        String.format(Locale.US, "%.1f", state.distanceKm ?: 0.0),
                                    ),
                                )
                                DirectionMetric(
                                    label = stringResource(R.string.directions_eta_label),
                                    value = stringResource(
                                        R.string.directions_eta_fmt,
                                        String.format(Locale.US, "%d", state.etaMinutes ?: 0),
                                    ),
                                    alignEnd = true,
                                )
                            }
                        }

                        when {
                            state.isFetchingRoute -> RouteStatusChip(
                                text = stringResource(R.string.directions_fetching_route),
                                isFallback = false,
                            )
                            state.driverLocationUnavailable -> Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RouteStatusChip(
                                    text = stringResource(R.string.directions_driver_location_unavailable),
                                    isFallback = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(onClick = viewModel::retryRoute) {
                                    Text(stringResource(R.string.directions_retry))
                                }
                            }
                            state.route?.isFallback == true -> Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RouteStatusChip(
                                    text = stringResource(R.string.directions_fallback_offline),
                                    isFallback = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(onClick = viewModel::retryRoute) {
                                    Text(stringResource(R.string.directions_retry))
                                }
                            }
                        }

                        val action = state.action
                        if (
                            BuildConfig.DEBUG &&
                            BuildConfig.USE_DEMO_DATA &&
                            state.isAssignedDriver &&
                            shipment.status in setOf(
                                ShipmentStatus.EN_ROUTE_TO_PICKUP,
                                ShipmentStatus.PICKUP_SCHEDULED,
                                ShipmentStatus.IN_TRANSIT,
                            ) &&
                            !state.hasArrived
                        ) {
                            OutlinedButton(
                                onClick = viewModel::simulateArrival,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.directions_simulate_arrival))
                            }
                        }

                        if (state.isAssignedDriver && action != null) {
                            val arrivalRequired = action == DriverDirectionsAction.START_LOADING ||
                                action == DriverDirectionsAction.END_TRIP

                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (action == DriverDirectionsAction.START_NAVIGATION) {
                                        if (
                                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            !TripNotificationHelper.hasRuntimePermission(context)
                                        ) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            viewModel.startNavigation(
                                                postAlert = TripNotificationHelper.hasPermission(context),
                                            )
                                        }
                                    } else {
                                        viewModel.advanceTrip(onTripCompleted = onOpenReceipt)
                                    }
                                },
                                enabled = !state.isUpdatingStatus &&
                                    (!arrivalRequired || state.hasArrived),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                            ) {
                                if (state.isUpdatingStatus) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Text(
                                        text = stringResource(
                                            when (action) {
                                                DriverDirectionsAction.START_NAVIGATION -> R.string.action_start_navigation
                                                DriverDirectionsAction.START_LOADING -> R.string.action_start_loading
                                                DriverDirectionsAction.START_TRANSIT -> R.string.action_start_transit
                                                DriverDirectionsAction.END_TRIP -> R.string.action_end_trip
                                            },
                                        ),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        if (state.statusUpdateError) {
                            Text(
                                text = stringResource(R.string.directions_status_update_error),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (state.alertUnavailable) {
                            Text(
                                text = stringResource(R.string.directions_notification_unavailable),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (state.demoLocationUpdateError) {
                            Text(
                                text = stringResource(R.string.directions_demo_location_error),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }

        if (state.isLoadingShipment && !state.shipmentLoadFailed) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun DirectionMetric(
    label: String,
    value: String,
    alignEnd: Boolean = false,
) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun RouteStatusChip(
    text: String,
    isFallback: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = if (isFallback) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (isFallback) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun routeDestination(shipment: Shipment, leg: DriverRouteLeg?): GeoPoint? = when (leg) {
    DriverRouteLeg.TO_PICKUP -> shipment.pickupLocation.point
    DriverRouteLeg.TO_DROPOFF -> shipment.dropoffLocation.point
    null -> null
}

@Composable
private fun directionMarkers(
    shipment: Shipment,
    driverLocation: GeoPoint?,
    leg: DriverRouteLeg?,
): List<MapMarker> = buildList {
    driverLocation?.let {
        add(MapMarker(it, stringResource(R.string.marker_driver), MapMarkerKind.DRIVER))
    }
    when (leg) {
        DriverRouteLeg.TO_PICKUP ->
            add(MapMarker(shipment.pickupLocation.point, stringResource(R.string.marker_pickup), MapMarkerKind.PICKUP))
        DriverRouteLeg.TO_DROPOFF -> {
            add(MapMarker(shipment.pickupLocation.point, stringResource(R.string.marker_pickup), MapMarkerKind.PICKUP))
            add(MapMarker(shipment.dropoffLocation.point, stringResource(R.string.marker_dropoff), MapMarkerKind.DROPOFF))
        }
        null -> Unit
    }
}
