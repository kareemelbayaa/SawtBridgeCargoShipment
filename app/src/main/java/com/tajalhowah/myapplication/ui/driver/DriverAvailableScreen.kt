package com.tajalhowah.myapplication.ui.driver

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.ui.components.EmptyState
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.Formatters
import com.tajalhowah.myapplication.ui.components.LanguageMenu
import com.tajalhowah.myapplication.ui.components.LoadingState
import com.tajalhowah.myapplication.ui.components.RoutePreview
import com.tajalhowah.myapplication.ui.components.StatusChip
import com.tajalhowah.myapplication.ui.components.VehicleTypeBadge
import com.tajalhowah.myapplication.ui.winch.WinchAvailableCard
import com.tajalhowah.myapplication.ui.winch.WinchAvailableViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverAvailableScreen(
    onOpenDetails: (String) -> Unit,
    onLogout: () -> Unit,
    viewModel: DriverAvailableViewModel = hiltViewModel(),
    onInitialDataReady: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val winchViewModel: WinchAvailableViewModel = hiltViewModel()
    val winchRequests by winchViewModel.requests.collectAsStateWithLifecycle(initialValue = emptyList())
    val winchBidFailed by winchViewModel.bidFailed.collectAsStateWithLifecycle()

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) onInitialDataReady()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.available_loads_title),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    TextButton(onClick = onLogout) { Text(stringResource(R.string.logout)) }
                    LanguageMenu()
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(
                    message = stringResource(state.errorMessage!!),
                    onRetry = viewModel::retry,
                )
                state.shipments.isEmpty() && winchRequests.isEmpty() -> EmptyState(
                    title = stringResource(R.string.no_available_shipments),
                    message = stringResource(R.string.available_shipments_sub),
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (winchBidFailed) {
                            item(key = "winch-bid-error") {
                                Text(
                                    text = stringResource(R.string.winch_action_failed),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        items(winchRequests, key = { "winch-${it.request.id}" }) { item ->
                            WinchAvailableCard(
                                request = item.request,
                                myBid = item.myBid,
                                onPlaceBid = { amount -> winchViewModel.placeBid(item.request.id, amount) },
                                onDecline = { winchViewModel.decline(item.request.id) },
                            )
                        }
                        items(state.shipments, key = { it.id }) { shipment ->
                            DriverShipmentCard(
                                shipment = shipment,
                                onClick = { onOpenDetails(shipment.id) },
                                isAvailable = true,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverShipmentCard(
    shipment: Shipment,
    onClick: () -> Unit,
    onTrackClick: (() -> Unit)? = null,
    isAvailable: Boolean = true,
) {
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
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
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
                Column {
                    Text(
                        text = Formatters.money(shipment.maxBudget),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val ctx = LocalContext.current
                    shipment.weightKg?.let { weight ->
                        Text(
                            text = Formatters.weightKg(kg = weight, context = ctx),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (isAvailable) {
                    Text(
                        text = stringResource(R.string.place_bid_cta),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else if (onTrackClick != null) {
                    OutlinedButton(onClick = onTrackClick) {
                        Text(stringResource(R.string.track_live))
                    }
                }
            }
        }
    }
}
