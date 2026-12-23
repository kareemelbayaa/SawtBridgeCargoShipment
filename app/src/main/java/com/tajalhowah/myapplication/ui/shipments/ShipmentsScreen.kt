package com.tajalhowah.myapplication.ui.shipments

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.label
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.Formatters
import com.tajalhowah.myapplication.ui.components.LanguageMenu
import com.tajalhowah.myapplication.ui.components.LoadingState
import com.tajalhowah.myapplication.ui.components.RoutePreview
import com.tajalhowah.myapplication.ui.components.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShipmentsScreen(
    onShipmentClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    onLogout: () -> Unit = {},
    onBack: (() -> Unit)? = null,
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
            ScrollableTabRow(
                selectedTabIndex = if (state.selectedFilter == null) 0 else ShipmentStatus.entries.indexOf(state.selectedFilter) + 1,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Tab(
                    selected = state.selectedFilter == null,
                    onClick = { viewModel.onFilterSelected(null) },
                    text = { Text(stringResource(R.string.filter_all)) },
                )
                ShipmentStatus.entries.forEach { status ->
                    Tab(
                        selected = state.selectedFilter == status,
                        onClick = { viewModel.onFilterSelected(status) },
                        text = { Text(status.label) },
                    )
                }
            }

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(message = state.errorMessage!!, onRetry = viewModel::retry)
                state.filtered.isEmpty() -> Column(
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
                        items(state.filtered, key = { it.id }) { shipment ->
                            ShipmentItemCard(shipment = shipment, onClick = { onShipmentClick(shipment.id) })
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
                Text(
                    text = shipment.cargoDescription,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                StatusChip(status = shipment.status)
            }
            RoutePreview(
                pickupLabel = shipment.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                dropoffLabel = shipment.dropoffLocation.point.addressLabel ?: stringResource(R.string.dropoff),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = Formatters.money(shipment.maxBudget),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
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
