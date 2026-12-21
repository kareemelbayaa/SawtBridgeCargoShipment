package com.tajalhowah.myapplication.ui.details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.label
import com.tajalhowah.myapplication.ui.components.*
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShipmentDetailsScreen(
    onBack: () -> Unit,
    onOpenTracking: (String) -> Unit,
    viewModel: ShipmentDetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var bidAmountText by remember { mutableStateOf("") }
    var bidMessageText by remember { mutableStateOf("") }
    var pendingStatusChange by remember { mutableStateOf<ShipmentStatus?>(null) }

    LaunchedEffect(true) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is ShipmentDetailsEvent.NavigateToTracking -> {
                    state.shipment?.id?.let { onOpenTracking(it) }
                }
                is ShipmentDetailsEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    if (pendingStatusChange != null) {
        AlertDialog(
            onDismissRequest = { pendingStatusChange = null },
            title = { Text(stringResource(R.string.confirm_status_change_title)) },
            text = { Text(stringResource(R.string.confirm_status_change_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    val target = pendingStatusChange
                    pendingStatusChange = null
                    if (target != null) {
                        viewModel.updateStatus(target)
                    }
                }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingStatusChange = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shipment_details), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(message = state.errorMessage!!, onRetry = viewModel::retry)
                state.shipment != null -> {
                    val shipment = state.shipment!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        InfoCard(title = stringResource(R.string.cargo_info)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = shipment.cargoDescription,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                StatusChip(status = shipment.status)
                            }
                            Spacer(Modifier.height(12.dp))
                            RoutePreview(
                                pickupLabel = shipment.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                                dropoffLabel = shipment.dropoffLocation.point.addressLabel ?: stringResource(R.string.dropoff),
                            )
                            Spacer(Modifier.height(12.dp))
                            DetailRow(stringResource(R.string.weight), Formatters.weightKg(shipment.weightKg))
                            DetailRow(stringResource(R.string.max_budget), Formatters.money(shipment.maxBudget))
                            DetailRow(stringResource(R.string.estimated_distance), Formatters.distanceKm(shipment.estimatedDistanceKm))
                        }

                        if (shipment.acceptedBidId != null || shipment.assignedDriverId != null || shipment.status == ShipmentStatus.IN_TRANSIT || shipment.status == ShipmentStatus.OUT_FOR_DELIVERY || shipment.status == ShipmentStatus.DELIVERED) {
                            Button(
                                onClick = { onOpenTracking(shipment.id) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.live_tracking))
                            }
                        }

                        // --- Driver Actions: Place Bid or Update Status ---
                        if (state.isDriver) {
                            if (shipment.canAcceptBids()) {
                                InfoCard(title = stringResource(R.string.place_bid_title)) {
                                    if (state.hasDriverAlreadyBid) {
                                        Text(
                                            stringResource(R.string.already_submitted_bid),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            OutlinedTextField(
                                                value = bidAmountText,
                                                onValueChange = { bidAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                                                label = { Text(stringResource(R.string.bid_amount_label)) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                            )
                                            OutlinedTextField(
                                                value = bidMessageText,
                                                onValueChange = { bidMessageText = it },
                                                label = { Text(stringResource(R.string.bid_message_label)) },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                            Button(
                                                onClick = {
                                                    val amount = bidAmountText.toDoubleOrNull() ?: 0.0
                                                    viewModel.placeBid(amount, bidMessageText)
                                                },
                                                enabled = !state.isMutating && bidAmountText.isNotBlank(),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(stringResource(R.string.send_bid_button))
                                            }
                                        }
                                    }
                                }
                            }

                            if (state.isAssignedDriver) {
                                InfoCard(title = stringResource(R.string.delivery_management)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        val customerPhone = shipment.pickupLocation.contactPhone ?: shipment.dropoffLocation.contactPhone
                                        if (!customerPhone.isNullOrBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$customerPhone"))
                                                    context.startActivity(intent)
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Icon(Icons.Filled.Phone, contentDescription = null)
                                                Spacer(Modifier.width(8.dp))
                                                Text(stringResource(R.string.call_customer))
                                            }
                                        }

                                        Text(
                                            "${stringResource(R.string.current_status)} ${shipment.status.label}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        when (shipment.status) {
                                            ShipmentStatus.ACCEPTED, ShipmentStatus.ASSIGNED, ShipmentStatus.PICKUP_SCHEDULED -> {
                                                Button(
                                                    onClick = { pendingStatusChange = ShipmentStatus.LOADING },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(stringResource(R.string.start_loading))
                                                }
                                            }
                                            ShipmentStatus.LOADING -> {
                                                Button(
                                                    onClick = { pendingStatusChange = ShipmentStatus.IN_TRANSIT },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(stringResource(R.string.start_transit))
                                                }
                                            }
                                            ShipmentStatus.IN_TRANSIT, ShipmentStatus.OUT_FOR_DELIVERY -> {
                                                Button(
                                                    onClick = { pendingStatusChange = ShipmentStatus.DELIVERED },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(stringResource(R.string.confirm_delivery))
                                                }
                                            }
                                            ShipmentStatus.DELIVERED -> {
                                                Button(
                                                    onClick = { pendingStatusChange = ShipmentStatus.COMPLETED },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(stringResource(R.string.complete_shipment))
                                                }
                                            }
                                            else -> {
                                                Text(stringResource(R.string.shipment_completed_msg), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // --- Customer Actions: View and Accept Bids ---
                        if (!state.isDriver && state.showBiddingSection) {
                            InfoCard(title = stringResource(R.string.bids_received, state.bids.size)) {
                                if (state.bids.isEmpty()) {
                                    Text(stringResource(R.string.no_bids_yet), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        state.sortedBids.forEach { bid ->
                                            BidCard(
                                                bid = bid,
                                                isLowest = bid == state.sortedBids.first(),
                                                onAccept = { viewModel.acceptBid(bid.id) },
                                                isMutating = state.isMutating,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!state.isDriver && shipment.status != ShipmentStatus.COMPLETED && shipment.status != ShipmentStatus.CANCELLED) {
                            OutlinedButton(
                                onClick = { viewModel.cancelShipment("إلغاء من قبل العميل") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.cancel_shipment))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BidCard(
    bid: Bid,
    isLowest: Boolean,
    onAccept: () -> Unit,
    isMutating: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        CountryColumn(bid = bid, isLowest = isLowest, onAccept = onAccept, isMutating = isMutating)
    }
}

@Composable
fun CountryColumn(bid: Bid, isLowest: Boolean, onAccept: () -> Unit, isMutating: Boolean) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = bid.driverName ?: "سائق",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            if (isLowest) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        stringResource(R.string.best_price),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Text(
            text = Formatters.money(bid.amount),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        bid.driverMessage?.let {
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
        if (bid.status == com.tajalhowah.myapplication.domain.model.BidStatus.PENDING) {
            Button(
                onClick = onAccept,
                enabled = !isMutating,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.accept_bid))
            }
        } else {
            Text(stringResource(R.string.status_prefix, bid.status.label), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}
