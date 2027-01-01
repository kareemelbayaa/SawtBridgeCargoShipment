package com.tajalhowah.myapplication.ui.shipments

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.Formatters
import com.tajalhowah.myapplication.ui.components.LanguageMenu
import com.tajalhowah.myapplication.ui.components.LoadingState
import com.tajalhowah.myapplication.ui.components.RoutePreview
import com.tajalhowah.myapplication.ui.components.StatusChip
import com.tajalhowah.myapplication.ui.components.VehicleTypeBadge
import com.tajalhowah.myapplication.ui.winch.CustomerWinchRequestCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShipmentsScreen(
    onShipmentClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    onLogout: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    onWinchClick: (() -> Unit)? = null,
    onWinchRequestClick: (requestId: String, status: WinchStatus) -> Unit = { _, _ -> },
    viewModel: ShipmentsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shipments_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                },
                actions = {
                    if (onWinchClick != null) {
                        IconButton(onClick = onWinchClick) {
                            Icon(
                                painter = painterResource(R.drawable.ic_winch_topbar),
                                contentDescription = stringResource(R.string.express_winch),
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    TextButton(onClick = onLogout) { Text(stringResource(R.string.logout)) }
                    LanguageMenu()
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_shipment_cd))
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Horizontal filter chips (All, Active, Delivered, Cancelled)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.selectedFilter == ShipmentFilter.ALL,
                    onClick = { viewModel.onFilterSelected(ShipmentFilter.ALL) },
                    label = { Text(stringResource(R.string.filter_all)) },
                )
                FilterChip(
                    selected = state.selectedFilter == ShipmentFilter.ACTIVE,
                    onClick = { viewModel.onFilterSelected(ShipmentFilter.ACTIVE) },
                    label = { Text(stringResource(R.string.filter_active)) },
                )
                FilterChip(
                    selected = state.selectedFilter == ShipmentFilter.DONE,
                    onClick = { viewModel.onFilterSelected(ShipmentFilter.DONE) },
                    label = { Text(stringResource(R.string.filter_done)) },
                )
                FilterChip(
                    selected = state.selectedFilter == ShipmentFilter.CANCELLED,
                    onClick = { viewModel.onFilterSelected(ShipmentFilter.CANCELLED) },
                    label = { Text(stringResource(R.string.filter_cancelled)) },
                )
            }

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(message = stringResource(state.errorMessage!!), onRetry = viewModel::retry)
                state.unifiedItems.isEmpty() -> Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.illu_empty_shipments),
                        contentDescription = null,
                        modifier = Modifier.size(180.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Text(stringResource(R.string.no_shipments), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.create_first_shipment), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.unifiedItems, key = { it.uniqueKey }) { item ->
                            when (item) {
                                is CustomerActivityItem.Cargo -> ShipmentItemCard(
                                    shipment = item.shipment,
                                    onClick = { onShipmentClick(item.shipment.id) },
                                )
                                is CustomerActivityItem.Winch -> CustomerWinchRequestCard(
                                    request = item.request,
                                    pendingBidCount = item.pendingBidCount,
                                    onClick = { onWinchRequestClick(item.request.id, item.request.status) },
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
fun ShipmentItemCard(shipment: Shipment, onClick: () -> Unit) {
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
                ) {
                    VehicleTypeBadge(type = shipment.requiredVehicleTypes.firstOrNull() ?: VehicleType.BOX_TRUCK)
                    Text(
                        text = shipment.cargoDescription,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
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
                Text(
                    text = Formatters.weightKg(shipment.weightKg),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Formatters.timeAgo(shipment.createdAtEpochMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
