package com.tajalhowah.myapplication.ui.driver

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.DriverBadgeTier
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.ui.components.DriverBadgeChip
import com.tajalhowah.myapplication.ui.components.EmptyState
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.Formatters
import com.tajalhowah.myapplication.ui.components.LanguageMenu
import com.tajalhowah.myapplication.ui.components.LoadingState
import com.tajalhowah.myapplication.ui.components.RoutePreview
import com.tajalhowah.myapplication.ui.components.StatusChip
import com.tajalhowah.myapplication.ui.components.VehicleTypeBadge
import com.tajalhowah.myapplication.ui.winch.WinchDriverViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverMyShipmentsScreen(
    onOpenTracking: (String) -> Unit,
    onOpenDirections: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenWinchDirections: (String) -> Unit = {},
    onOpenWinchReceipt: (String) -> Unit = {},
    viewModel: DriverMyShipmentsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val winchViewModel: WinchDriverViewModel = hiltViewModel()
    val winchRequests by winchViewModel.requests.collectAsStateWithLifecycle()
    val winchActionFailed by winchViewModel.actionFailed.collectAsStateWithLifecycle()
    val winchIsMutating by winchViewModel.isMutating.collectAsStateWithLifecycle()

    LaunchedEffect(winchViewModel) {
        winchViewModel.completedRequestId.collect { requestId ->
            onOpenWinchReceipt(requestId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            stringResource(R.string.driver_my_shipments_title),
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    LanguageMenu()
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Text(
                text = stringResource(R.string.demo_driver_name),
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            DriverBadgeChip(
                tier = DriverBadgeTier.CERTIFIED,
                rating = 4.8f,
                completedShipments = 42,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            )

            // Earnings Summary Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EarningCard(
                    title = stringResource(R.string.earnings_today),
                    amount = "1,450 EGP",
                    subtitle = stringResource(R.string.zero_commission),
                    modifier = Modifier.weight(1f),
                )
                EarningCard(
                    title = stringResource(R.string.earnings_week),
                    amount = "9,200 EGP",
                    subtitle = stringResource(R.string.zero_commission),
                    modifier = Modifier.weight(1f),
                )
            }

            if (winchActionFailed) {
                Text(
                    text = stringResource(R.string.winch_action_failed),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            winchRequests
                .filter {
                    it.status == WinchStatus.ACCEPTED ||
                        it.status == WinchStatus.IN_TRANSIT ||
                        it.status == WinchStatus.RESCUED
                }
                .forEach { request ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_winch_topbar),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = stringResource(R.string.express_winch),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                ) {
                                    Text(
                                        text = request.status.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    RoutePreview(
                                        pickupLabel = request.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                                        dropoffLabel = request.dropoffLocation?.point?.addressLabel ?: stringResource(R.string.dropoff),
                                    )
                                }
                            }

                            request.finalPrice?.let { price ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.winch_final_price),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = Formatters.money(price),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.tertiary,
                                        )
                                    }
                                }
                            }

                            when (request.status) {
                                WinchStatus.ACCEPTED -> Button(
                                    onClick = { winchViewModel.start(request.id) },
                                    enabled = !winchIsMutating,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary,
                                    ),
                                ) {
                                    if (winchIsMutating) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onTertiary)
                                    } else {
                                        Text(stringResource(R.string.winch_start_trip), fontWeight = FontWeight.Bold)
                                    }
                                }
                                WinchStatus.IN_TRANSIT -> Button(
                                    onClick = { winchViewModel.markRescued(request.id) },
                                    enabled = !winchIsMutating,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary,
                                    ),
                                ) {
                                    if (winchIsMutating) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onTertiary)
                                    } else {
                                        Text(stringResource(R.string.winch_rescued), fontWeight = FontWeight.Bold)
                                    }
                                }
                                WinchStatus.RESCUED -> Button(
                                    onClick = { winchViewModel.complete(request.id) },
                                    enabled = !winchIsMutating,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary,
                                    ),
                                ) {
                                    if (winchIsMutating) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onTertiary)
                                    } else {
                                        Text(stringResource(R.string.winch_reached_destination), fontWeight = FontWeight.Bold)
                                    }
                                }
                                else -> Unit
                            }
                            OutlinedButton(
                                onClick = { onOpenWinchDirections(request.id) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                            ) {
                                Text(stringResource(R.string.live_tracking), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    state.isLoading -> LoadingState()
                    state.errorMessage != null -> ErrorState(message = stringResource(state.errorMessage!!), onRetry = viewModel::retry)
                    state.shipments.isEmpty() -> EmptyState(
                        title = stringResource(R.string.no_assigned_shipments),
                        message = stringResource(R.string.assigned_shipments_sub),
                    )
                    else -> {
                        // Urgency / status sorted active cards first, then completed
                        val sorted = state.shipments.sortedWith(
                            compareByDescending<Shipment> {
                                it.status in setOf(
                                    ShipmentStatus.ACCEPTED,
                                    ShipmentStatus.ASSIGNED,
                                    ShipmentStatus.PICKUP_SCHEDULED,
                                    ShipmentStatus.EN_ROUTE_TO_PICKUP,
                                    ShipmentStatus.ARRIVED_AT_PICKUP,
                                    ShipmentStatus.LOADING,
                                    ShipmentStatus.IN_TRANSIT,
                                    ShipmentStatus.OUT_FOR_DELIVERY,
                                    ShipmentStatus.DELIVERED,
                                )
                            }.thenByDescending { it.urgency.ordinal }
                                .thenByDescending { it.createdAtEpochMs }
                        )

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(sorted, key = { it.id }) { shipment ->
                                DriverActiveShipmentCard(
                                    shipment = shipment,
                                    onClick = { onOpenDetails(shipment.id) },
                                    onStartTrip = {
                                        when (shipment.status) {
                                            ShipmentStatus.ACCEPTED,
                                            ShipmentStatus.ASSIGNED,
                                            ShipmentStatus.PICKUP_SCHEDULED,
                                            ShipmentStatus.EN_ROUTE_TO_PICKUP,
                                            ShipmentStatus.ARRIVED_AT_PICKUP,
                                            ShipmentStatus.LOADING,
                                            ShipmentStatus.IN_TRANSIT,
                                            ShipmentStatus.OUT_FOR_DELIVERY,
                                            ShipmentStatus.DELIVERED,
                                            -> onOpenDirections(shipment.id)
                                            else -> onOpenTracking(shipment.id)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EarningCard(
    title: String,
    amount: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
fun DriverActiveShipmentCard(
    shipment: Shipment,
    onClick: () -> Unit,
    onStartTrip: () -> Unit,
) {
    val actionLabel = when (shipment.status) {
        ShipmentStatus.ACCEPTED, ShipmentStatus.ASSIGNED -> stringResource(R.string.action_start_navigation)
        ShipmentStatus.PICKUP_SCHEDULED,
        ShipmentStatus.EN_ROUTE_TO_PICKUP,
        ShipmentStatus.IN_TRANSIT,
        ShipmentStatus.OUT_FOR_DELIVERY,
        ShipmentStatus.DELIVERED,
        -> stringResource(R.string.driver_action_continue_trip)
        ShipmentStatus.ARRIVED_AT_PICKUP -> stringResource(R.string.action_start_loading)
        ShipmentStatus.LOADING -> stringResource(R.string.action_start_transit)
        else -> null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    shipment.requiredVehicleTypes.firstOrNull()?.let { type ->
                        VehicleTypeBadge(type = type, modifier = Modifier.size(36.dp))
                    }
                    Text(
                        text = shipment.cargoDescription,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                StatusChip(status = shipment.status)
            }
            RoutePreview(
                pickupLabel = shipment.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                dropoffLabel = shipment.dropoffLocation.point.addressLabel ?: stringResource(R.string.dropoff),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = shipment.maxBudget?.let { Formatters.money(it) } ?: "—",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (actionLabel != null) {
                    Button(onClick = onStartTrip) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}
