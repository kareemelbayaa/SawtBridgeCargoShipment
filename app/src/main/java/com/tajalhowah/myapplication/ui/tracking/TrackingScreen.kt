package com.tajalhowah.myapplication.ui.tracking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.label
import com.tajalhowah.myapplication.ui.components.DetailRow
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.Formatters
import com.tajalhowah.myapplication.ui.components.InfoCard
import com.tajalhowah.myapplication.ui.components.LoadingState
import com.tajalhowah.myapplication.ui.components.RoutePreview
import com.tajalhowah.myapplication.ui.components.StatusChip
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    onBack: () -> Unit,
    viewModel: TrackingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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
            state.errorMessage != null && shipment == null -> ErrorState(state.errorMessage!!, onRetry = viewModel::retry)
            shipment == null -> ErrorState(stringResource(R.string.error), onRetry = viewModel::retry)
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            shipment.cargoDescription,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Updated ${Formatters.dateTime(shipment.updatedAtEpochMs)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusChip(shipment.status)
                }

                val isWaitingPickup = shipment.status == ShipmentStatus.ACCEPTED ||
                    shipment.status == ShipmentStatus.ASSIGNED ||
                    shipment.status == ShipmentStatus.PICKUP_SCHEDULED ||
                    shipment.status == ShipmentStatus.LOADING

                if (isWaitingPickup) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                stringResource(R.string.waiting_for_pickup),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                "Tracking starts according to pickup schedule until driver picks up the shipment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                }

                InfoCard(title = "Live Map") {
                    com.tajalhowah.myapplication.ui.map.TrackingMap(
                        pickup = shipment.pickupLocation.point,
                        dropoff = shipment.dropoffLocation.point,
                        driverPoint = if (isWaitingPickup) null else shipment.driverCurrentLocation?.point,
                    )
                    Spacer(Modifier.height(6.dp))
                    if (isWaitingPickup || shipment.driverCurrentLocation == null) {
                        Text(
                            stringResource(R.string.waiting_driver_location),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            stringResource(R.string.driver_location_updated, Formatters.timeAgo(shipment.driverCurrentLocation!!.updatedAtEpochMs)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    RoutePreview(
                        pickupLabel = shipment.pickupLocation.point.addressLabel ?: "—",
                        dropoffLabel = shipment.dropoffLocation.point.addressLabel ?: "—",
                    )
                }

                InfoCard(title = stringResource(R.string.shipment_progress)) {
                    TrackingSteps.ordered.forEachIndexed { index, step ->
                        val reached = TrackingSteps.isReached(
                            stepIndex = index,
                            current = shipment.status,
                        )
                        val isCurrent = step == shipment.status ||
                            (shipment.status == ShipmentStatus.OUT_FOR_DELIVERY && step == ShipmentStatus.IN_TRANSIT)

                        // Connected vertical timeline rail
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier.size(if (isCurrent) 22.dp else 18.dp)
                                        .background(if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (reached && !isCurrent) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                                if (index < TrackingSteps.ordered.lastIndex) Box(Modifier.width(2.dp).height(28.dp).background(if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(step.label, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                    if (shipment.status == ShipmentStatus.CANCELLED) {
                        Text(
                            stringResource(R.string.shipment_cancelled_msg) + (shipment.cancellationReason?.let { " — $it" } ?: ""),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                InfoCard(title = stringResource(R.string.important_times)) {
                    DetailRow(stringResource(R.string.accepted_at), Formatters.dateTime(shipment.acceptedAtEpochMs))
                    DetailRow(stringResource(R.string.picked_up_at), Formatters.dateTime(shipment.pickedUpAtEpochMs))
                    DetailRow(stringResource(R.string.delivered_at), Formatters.dateTime(shipment.deliveredAtEpochMs))
                    DetailRow(stringResource(R.string.completed_at), Formatters.dateTime(shipment.completedAtEpochMs))
                    if (shipment.driverCurrentLocation != null && !isWaitingPickup) {
                        DetailRow(
                            "Last driver location",
                            Formatters.timeAgo(shipment.driverCurrentLocation.updatedAtEpochMs),
                        )
                    }
                    if (shipment.finalPrice != null) {
                        DetailRow(stringResource(R.string.final_price), Formatters.money(shipment.finalPrice))
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TimelineStep(label: String, reached: Boolean, isCurrent: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape,
            modifier = Modifier.size(if (isCurrent) 18.dp else 14.dp),
        ) {}
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = if (isCurrent) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
            color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(Modifier.height(10.dp))
}