package com.tajalhowah.myapplication.ui.winch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.ui.components.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WinchTrackingScreen(
    onBack: () -> Unit,
    onOpenReceipt: () -> Unit,
    viewModel: WinchTrackingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val request = state.request
    var showCancelDialog by remember { mutableStateOf(false) }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(stringResource(R.string.winch_cancel_request)) },
            text = { Text(stringResource(R.string.winch_cancel_request_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        viewModel.cancelRequest()
                    },
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.winch_live_tracking), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (request == null) {
                Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
                return@Column
            }
            val status = request.status
            Text(
                text = status.label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.pickup),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = request.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    request.dropoffLocation?.let { dropoff ->
                        Text(
                            text = stringResource(R.string.dropoff),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = dropoff.point.addressLabel ?: stringResource(R.string.dropoff),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (request.finalPrice != null &&
                status in setOf(WinchStatus.ACCEPTED, WinchStatus.IN_TRANSIT, WinchStatus.COMPLETED)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.winch_final_price),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Text(
                            text = Formatters.money(request.finalPrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            if (status == WinchStatus.PENDING_BIDS) {
                Text(
                    text = stringResource(R.string.winch_bids_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (state.bids.isEmpty()) {
                    Text(
                        text = stringResource(R.string.winch_no_bids),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    state.bids.forEach { bid ->
                        WinchBidRow(
                            bid = bid,
                            showActions = state.isOwner,
                            enabled = !state.isMutating,
                            onAccept = { viewModel.acceptBid(bid.id) },
                            onReject = { viewModel.rejectBid(bid.id) },
                        )
                    }
                }
            } else {
                listOf(
                    WinchStatus.ACCEPTED,
                    WinchStatus.IN_TRANSIT,
                    WinchStatus.COMPLETED,
                ).forEachIndexed { index, step ->
                    val reached = status == step ||
                        (step == WinchStatus.ACCEPTED && status in setOf(WinchStatus.IN_TRANSIT, WinchStatus.COMPLETED)) ||
                        (step == WinchStatus.IN_TRANSIT && status == WinchStatus.COMPLETED)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (reached) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = if (reached) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = step.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }

            if (state.actionFailed) {
                Text(
                    text = stringResource(R.string.winch_action_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (state.isOwner && status == WinchStatus.PENDING_BIDS) {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    enabled = !state.isMutating,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.winch_cancel_request))
                }
            }

            if (state.isOwner && status == WinchStatus.ACCEPTED) {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    enabled = !state.isMutating,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.winch_cancel_request))
                }
            }

            if (status == WinchStatus.COMPLETED) {
                Button(
                    onClick = onOpenReceipt,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.winch_view_receipt))
                }
            }
        }
    }
}

@Composable
private fun WinchBidRow(
    bid: WinchBid,
    showActions: Boolean,
    enabled: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.driver),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Formatters.money(bid.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (showActions) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAccept,
                        enabled = enabled,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(stringResource(R.string.winch_accept_bid))
                    }
                    OutlinedButton(
                        onClick = onReject,
                        enabled = enabled,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(stringResource(R.string.winch_reject_bid))
                    }
                }
            }
        }
    }
}

@Composable
fun WinchAvailableCard(
    request: WinchRequest,
    onPlaceBid: (Double) -> Unit,
    onDecline: () -> Unit,
) {
    var showBidDialog by remember { mutableStateOf(false) }
    if (showBidDialog) {
        WinchBidDialog(
            onDismiss = { showBidDialog = false },
            onConfirm = { amount ->
                showBidDialog = false
                onPlaceBid(amount)
            },
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.express_winch),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = request.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                style = MaterialTheme.typography.bodyMedium,
            )
            request.dropoffLocation?.let { dropoff ->
                Text(
                    text = dropoff.point.addressLabel ?: stringResource(R.string.dropoff),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { showBidDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.winch_place_bid))
                }
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.winch_decline))
                }
            }
        }
    }
}

@Composable
private fun WinchBidDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
) {
    var amountText by remember { mutableStateOf("") }
    val parsedAmount = amountText.trim().toDoubleOrNull()
    val isValid = parsedAmount != null && parsedAmount > 0.0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.winch_bid_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(R.string.winch_bid_amount_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (amountText.isNotBlank() && !isValid) {
                    Text(
                        text = stringResource(R.string.winch_bid_invalid_amount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (parsedAmount != null) onConfirm(parsedAmount) },
                enabled = isValid,
            ) {
                Text(stringResource(R.string.winch_bid_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}
