package com.tajalhowah.myapplication.ui.details

import android.content.Intent
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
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

private fun launchGoogleMapsNavigation(context: android.content.Context, lat: Double, lon: Double) {
    val uri = Uri.parse("google.navigation:q=$lat,$lon&mode=d")
    val mapsIntent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
    val fallbackIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lon&travelmode=driving"),
    )
    try {
        if (mapsIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(mapsIntent)
        } else {
            context.startActivity(fallbackIntent)
        }
    } catch (_: android.content.ActivityNotFoundException) {
        context.startActivity(fallbackIntent)
    }
}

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
    val view = LocalView.current

    var bidAmountText by remember { mutableStateOf("") }
    var bidMessageText by remember { mutableStateOf("") }
    var pendingStatusChange by remember { mutableStateOf<ShipmentStatus?>(null) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var cancelReasonText by remember { mutableStateOf("") }
    var showStartTripDialog by remember { mutableStateOf(false) }
    var showRateDriverSheet by remember { mutableStateOf(false) }

    if (showRateDriverSheet) {
        RateDriverSheet(
            onDismiss = { showRateDriverSheet = false },
            onSubmit = { _, _, _ -> showRateDriverSheet = false }
        )
    }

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

    if (showStartTripDialog && state.shipment != null) {
        val shipment = state.shipment!!
        AlertDialog(
            onDismissRequest = { showStartTripDialog = false },
            title = { Text(stringResource(R.string.start_trip)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.confirm_status_change_title))
                    Text("• ${stringResource(R.string.pickup)}: ${shipment.pickupLocation.point.addressLabel ?: "Pickup location"}")
                    Text("• ${stringResource(R.string.dropoff)}: ${shipment.dropoffLocation.point.addressLabel ?: "Dropoff location"}")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showStartTripDialog = false
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    launchGoogleMapsNavigation(context, shipment.pickupLocation.point.latitude, shipment.pickupLocation.point.longitude)
                    pendingStatusChange = ShipmentStatus.LOADING
                }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartTripDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (pendingStatusChange != null) {
        val target = pendingStatusChange!!
        AlertDialog(
            onDismissRequest = { pendingStatusChange = null },
            title = { Text(stringResource(R.string.confirm_status_change_title)) },
            text = { Text(stringResource(R.string.status_transition_confirm_fmt, state.shipment?.status?.label ?: "", target.label)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingStatusChange = null
                    viewModel.updateStatus(target)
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

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(stringResource(R.string.cancel_shipment)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.cancel_reason_title))
                    OutlinedTextField(
                        value = cancelReasonText,
                        onValueChange = { cancelReasonText = it },
                        label = { Text(stringResource(R.string.cancel_reason_title)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                val defaultReason = stringResource(R.string.cancel_reason_customer)
                TextButton(onClick = {
                    val finalReason = cancelReasonText.ifBlank { defaultReason }
                    showCancelDialog = false
                    viewModel.cancelShipment(finalReason)
                }) {
                    Text(stringResource(R.string.confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(stringResource(R.string.back))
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
                                if (shipment.isFragile) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_cargo_fragile),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.fragile_cargo),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            RoutePreview(
                                pickupLabel = shipment.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                                dropoffLabel = shipment.dropoffLocation.point.addressLabel ?: stringResource(R.string.dropoff),
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_cargo_heavy),
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(stringResource(R.string.weight), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.weight(1f))
                                Text(Formatters.weightKg(kg = shipment.weightKg, context = context), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                            DetailRow(stringResource(R.string.max_budget), Formatters.money(shipment.maxBudget))
                            DetailRow(stringResource(R.string.estimated_distance), Formatters.distanceKm(km = shipment.estimatedDistanceKm, context = context))
                        }

                        // --- Driver In-App Route Map & Google Maps Navigation ---
                        if (state.isDriver && shipment.status in listOf(
                                ShipmentStatus.ACCEPTED, ShipmentStatus.ASSIGNED, ShipmentStatus.PICKUP_SCHEDULED,
                                ShipmentStatus.LOADING, ShipmentStatus.IN_TRANSIT, ShipmentStatus.OUT_FOR_DELIVERY
                            )) {
                            val isTransit = shipment.status == ShipmentStatus.IN_TRANSIT || shipment.status == ShipmentStatus.OUT_FOR_DELIVERY
                            val targetPoint = if (isTransit) shipment.dropoffLocation.point else shipment.pickupLocation.point
                            val routeLabel = if (isTransit) stringResource(R.string.route_to_dropoff) else stringResource(R.string.route_to_pickup)
                            val view = LocalView.current

                            InfoCard(title = routeLabel) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                ) {
                                    com.tajalhowah.myapplication.ui.map.TrackingMap(
                                        pickup = shipment.pickupLocation.point,
                                        dropoff = shipment.dropoffLocation.point,
                                        driverPoint = shipment.driverCurrentLocation?.point,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    SmallFloatingActionButton(
                                        onClick = {
                                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                            launchGoogleMapsNavigation(context, targetPoint.latitude, targetPoint.longitude)
                                        },
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(12.dp),
                                    ) {
                                        Icon(Icons.Filled.Navigation, contentDescription = stringResource(R.string.open_in_google_maps))
                                    }
                                }
                            }
                        }

                        // --- Customer Live Tracking Button ---
                        if (!state.isDriver && (shipment.acceptedBidId != null || shipment.assignedDriverId != null || shipment.status == ShipmentStatus.IN_TRANSIT || shipment.status == ShipmentStatus.OUT_FOR_DELIVERY || shipment.status == ShipmentStatus.DELIVERED)) {
                            Button(
                                onClick = { onOpenTracking(shipment.id) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.live_tracking))
                            }
                        }

                        if (!state.isDriver && (shipment.status == ShipmentStatus.DELIVERED || shipment.status == ShipmentStatus.COMPLETED)) {
                            Button(
                                onClick = { showRateDriverSheet = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.rate_driver_cta))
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
                                                    onClick = {
                                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                        showStartTripDialog = true
                                                    },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    if (state.isMutating) {
                                                        CircularProgressIndicator(modifier = Modifier.size(18.dp).padding(end = 8.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                                    }
                                                    Icon(Icons.Filled.Navigation, contentDescription = null)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(stringResource(R.string.start_trip))
                                                }
                                            }
                                            ShipmentStatus.LOADING -> {
                                                Button(
                                                    onClick = {
                                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                        launchGoogleMapsNavigation(context, shipment.dropoffLocation.point.latitude, shipment.dropoffLocation.point.longitude)
                                                        pendingStatusChange = ShipmentStatus.IN_TRANSIT
                                                    },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    if (state.isMutating) {
                                                        CircularProgressIndicator(modifier = Modifier.size(18.dp).padding(end = 8.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                                    }
                                                    Icon(Icons.Filled.Navigation, contentDescription = null)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(stringResource(R.string.start_transit))
                                                }
                                            }
                                            ShipmentStatus.IN_TRANSIT, ShipmentStatus.OUT_FOR_DELIVERY -> {
                                                Button(
                                                    onClick = {
                                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                        pendingStatusChange = ShipmentStatus.DELIVERED
                                                    },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    if (state.isMutating) {
                                                        CircularProgressIndicator(modifier = Modifier.size(18.dp).padding(end = 8.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                                    }
                                                    Text(stringResource(R.string.confirm_delivery))
                                                }
                                            }
                                            ShipmentStatus.DELIVERED -> {
                                                Button(
                                                    onClick = { pendingStatusChange = ShipmentStatus.COMPLETED },
                                                    enabled = !state.isMutating,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    if (state.isMutating) {
                                                        CircularProgressIndicator(modifier = Modifier.size(18.dp).padding(end = 8.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                                    }
                                                    Text(stringResource(R.string.complete_shipment))
                                                }
                                            }
                                            ShipmentStatus.COMPLETED -> {
                                                Text(stringResource(R.string.shipment_completed_msg), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            }
                                            ShipmentStatus.CANCELLED -> {
                                                Text(stringResource(R.string.shipment_cancelled_msg), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                            }
                                            else -> {
                                                StatusChip(status = shipment.status)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // --- Customer Actions: View, Accept & Reject Bids ---
                        if (!state.isDriver && state.showBiddingSection) {
                            InfoCard(title = stringResource(R.string.bids_received, state.bids.size)) {
                                if (state.bids.isEmpty()) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(R.drawable.illu_empty_bids),
                                            contentDescription = null,
                                            modifier = Modifier.size(160.dp).clip(RoundedCornerShape(16.dp)),
                                            contentScale = ContentScale.Crop,
                                        )
                                        Text(stringResource(R.string.no_bids_yet), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        state.sortedBids.forEach { bid ->
                                            BidCard(
                                                bid = bid,
                                                isLowest = bid == state.sortedBids.first(),
                                                onAccept = { viewModel.acceptBid(bid.id) },
                                                onReject = { viewModel.rejectBid(bid.id) },
                                                isMutating = state.isMutating,
                                                isCustomer = !state.isDriver,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!state.isDriver && shipment.status != ShipmentStatus.COMPLETED && shipment.status != ShipmentStatus.CANCELLED) {
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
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
    onReject: () -> Unit,
    isMutating: Boolean,
    isCustomer: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        CountryColumn(
            bid = bid,
            isLowest = isLowest,
            onAccept = onAccept,
            onReject = onReject,
            isMutating = isMutating,
            isCustomer = isCustomer,
        )
    }
}

@Composable
fun CountryColumn(
    bid: Bid,
    isLowest: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    isMutating: Boolean,
    isCustomer: Boolean,
) {
    var showRejectDialog by remember { mutableStateOf(false) }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text(stringResource(R.string.reject_bid)) },
            text = { Text(stringResource(R.string.reject_offer_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showRejectDialog = false
                    onReject()
                }) {
                    Text(stringResource(R.string.confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = bid.driverName ?: stringResource(R.string.driver),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            DriverBadgeChip(
                tier = bid.driverBadgeTier,
                rating = bid.driverRating,
                completedShipments = bid.driverCompletedShipments,
                modifier = Modifier.fillMaxWidth(),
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
        when (bid.status) {
            com.tajalhowah.myapplication.domain.model.BidStatus.PENDING -> {
                if (isCustomer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onAccept,
                            enabled = !isMutating,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.accept_bid))
                        }
                        OutlinedButton(
                            onClick = { showRejectDialog = true },
                            enabled = !isMutating,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.reject_bid))
                        }
                    }
                } else {
                    Text(stringResource(R.string.status_prefix, bid.status.label), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            com.tajalhowah.myapplication.domain.model.BidStatus.REJECTED -> {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "Rejected",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
            else -> {
                Text(stringResource(R.string.status_prefix, bid.status.label), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
