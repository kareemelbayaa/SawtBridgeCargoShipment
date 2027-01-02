package com.tajalhowah.myapplication.ui.tracking

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.BuildConfig
import com.tajalhowah.myapplication.domain.model.DriverBadgeTier
import com.tajalhowah.myapplication.domain.model.PhoneValidator
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.asCurrentTripStatus
import com.tajalhowah.myapplication.domain.model.label
import com.tajalhowah.myapplication.ui.components.DriverBadgeChip
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.Formatters
import com.tajalhowah.myapplication.ui.components.InfoCard
import com.tajalhowah.myapplication.ui.components.LoadingState
import com.tajalhowah.myapplication.ui.components.PlatePill
import com.tajalhowah.myapplication.ui.components.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    onBack: () -> Unit,
    viewModel: TrackingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.live_tracking), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        }
    ) { padding ->
        val shipment = state.shipment
        when {
            state.isLoading -> LoadingState(stringResource(R.string.loading))
            state.errorMessage != null && shipment == null -> ErrorState(
                stringResource(state.errorMessage!!),
                onRetry = viewModel::retry,
            )
            shipment == null -> ErrorState(stringResource(R.string.error), onRetry = viewModel::retry)
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    // Full-bleed top map occupying ~48-52% of screen height
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.46f),
                        ) {
                            com.tajalhowah.myapplication.ui.map.TrackingMap(
                                pickup = shipment.pickupLocation.point,
                                dropoff = shipment.dropoffLocation.point,
                                driverPoint = shipment.driverCurrentLocation?.point,
                            )
                            // Floating Live badge
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .padding(16.dp)
                                    .align(Alignment.TopStart),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (BuildConfig.USE_DEMO_DATA) {
                                                    MaterialTheme.colorScheme.tertiary
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                CircleShape,
                                            )
                                    )
                                    Text(
                                        stringResource(
                                            if (BuildConfig.USE_DEMO_DATA) {
                                                R.string.tracking_demo_badge
                                            } else {
                                                R.string.tracking_live_badge
                                            },
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.weight(0.5f))
                    }

                    // Rounded-top elevated bottom sheet overlay
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.56f)
                            .align(Alignment.BottomCenter),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            // Drag handle
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp))
                                    .align(Alignment.CenterHorizontally),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = shipment.cargoDescription,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = stringResource(R.string.tracking_updated_fmt, Formatters.dateTime(shipment.updatedAtEpochMs)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                StatusChip(status = shipment.status)
                            }

                            // Driver Card with DriverBadgeChip and Call button
                            val acceptedBid = state.acceptedBid
                            val driverName = acceptedBid?.driverName ?: stringResource(R.string.driver)
                            val driverRating = acceptedBid?.driverRating
                            val completedShipments = acceptedBid?.driverCompletedShipments ?: 0
                            val badgeTier = acceptedBid?.driverBadgeTier ?: DriverBadgeTier.NONE
                            val vehiclePlate = acceptedBid?.driverVehiclePlate
                            val validDriverPhone = acceptedBid?.driverPhone?.takeIf { PhoneValidator.isValid(it) }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = driverName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            DriverBadgeChip(
                                                tier = badgeTier,
                                                rating = driverRating,
                                                completedShipments = completedShipments,
                                            )
                                            if (!vehiclePlate.isNullOrBlank()) {
                                                PlatePill(plateNumber = vehiclePlate)
                                            }
                                        }
                                    }
                                    if (validDriverPhone != null) {
                                        IconButton(
                                            onClick = {
                                                val dialUri = Uri.fromParts("tel", PhoneValidator.normalize(validDriverPhone), null)
                                                val intent = Intent(Intent.ACTION_DIAL, dialUri)
                                                context.startActivity(intent)
                                            },
                                        ) {
                                            Icon(Icons.Filled.Phone, contentDescription = stringResource(R.string.call_driver), tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }

                            // Connected vertical timeline stepper (amber current dot, teal completed checks)
                            InfoCard(title = stringResource(R.string.shipment_progress)) {
                                Column {
                                    TrackingSteps.ordered.forEachIndexed { index, step ->
                                        val reached = TrackingSteps.isReached(
                                            stepIndex = index,
                                            current = shipment.status,
                                        )
                                        val currentStatus = shipment.status.asCurrentTripStatus()
                                        val isCurrent = step == currentStatus ||
                                            (currentStatus == ShipmentStatus.OUT_FOR_DELIVERY && step == ShipmentStatus.IN_TRANSIT) ||
                                            (currentStatus == ShipmentStatus.DELIVERED && step == ShipmentStatus.COMPLETED)

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Min),
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .width(30.dp)
                                                    .fillMaxHeight(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(2.5.dp)
                                                        .weight(1f)
                                                        .background(
                                                            when {
                                                                index == 0 -> Color.Transparent
                                                                currentStatus == ShipmentStatus.CANCELLED ||
                                                                    currentStatus == ShipmentStatus.FAILED ->
                                                                    MaterialTheme.colorScheme.surfaceVariant
                                                                reached -> MaterialTheme.colorScheme.primary
                                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                                            },
                                                        ),
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .background(
                                                            if (isCurrent) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .background(
                                                                color = when {
                                                                    currentStatus == ShipmentStatus.CANCELLED ||
                                                                        currentStatus == ShipmentStatus.FAILED ->
                                                                    MaterialTheme.colorScheme.surfaceVariant
                                                                    isCurrent -> MaterialTheme.colorScheme.primary
                                                                    reached -> MaterialTheme.colorScheme.primary
                                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                                },
                                                                shape = CircleShape,
                                                            )
                                                            .then(
                                                                if (!reached ||
                                                                    currentStatus == ShipmentStatus.CANCELLED ||
                                                                    currentStatus == ShipmentStatus.FAILED
                                                                ) {
                                                                    Modifier.border(
                                                                        width = 1.5.dp,
                                                                        color = MaterialTheme.colorScheme.outlineVariant,
                                                                        shape = CircleShape,
                                                                    )
                                                                } else {
                                                                    Modifier
                                                                },
                                                            ),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        if (reached) {
                                                            Icon(
                                                                Icons.Rounded.Check,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                                modifier = Modifier.size(14.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .width(2.5.dp)
                                                        .weight(1f)
                                                        .background(
                                                            when {
                                                                index == TrackingSteps.ordered.lastIndex -> Color.Transparent
                                                                currentStatus == ShipmentStatus.CANCELLED ||
                                                                    currentStatus == ShipmentStatus.FAILED ->
                                                                    MaterialTheme.colorScheme.surfaceVariant
                                                                reached -> MaterialTheme.colorScheme.primary
                                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                                            },
                                                        ),
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = step.label,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(vertical = 8.dp),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }

                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SlideToConfirmBar(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    var dragDistance by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .semantics {
                role = Role.Button
                onClick(label = text) {
                    if (enabled) onConfirm()
                    enabled
                }
            },
    ) {
        val thumbSize = 48.dp
        val sidePadding = 4.dp
        val maxDragDistance = with(density) {
            (constraints.maxWidth.toFloat() - thumbSize.toPx() - sidePadding.toPx() * 2)
                .coerceAtLeast(0f)
        }
        val dragState = rememberDraggableState { delta ->
            if (enabled) {
                dragDistance = (dragDistance + delta).coerceIn(0f, maxDragDistance)
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = sidePadding)
                .offset {
                    IntOffset(
                        x = (dragDistance * if (isRtl) -1 else 1).toInt(),
                        y = 0,
                    )
                }
                .size(thumbSize)
                .draggable(
                    state = dragState,
                    orientation = Orientation.Horizontal,
                    reverseDirection = isRtl,
                    enabled = enabled,
                    onDragStopped = {
                        if (dragDistance >= maxDragDistance * 0.85f) onConfirm()
                        dragDistance = 0f
                    },
                ),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = if (dragDistance >= maxDragDistance * 0.85f) {
                            Icons.Filled.Check
                        } else {
                            Icons.AutoMirrored.Filled.ArrowForward
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}
