package com.tajalhowah.myapplication.ui.driver

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.ui.components.EmptyState
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.components.LanguageMenu
import com.tajalhowah.myapplication.ui.components.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverMyShipmentsScreen(
    onOpenTracking: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    viewModel: DriverMyShipmentsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.driver_my_shipments_title), fontWeight = FontWeight.Bold) },
                actions = {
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
                state.errorMessage != null -> ErrorState(message = state.errorMessage!!, onRetry = viewModel::retry)
                state.shipments.isEmpty() -> EmptyState(
                    title = stringResource(R.string.no_assigned_shipments),
                    message = stringResource(R.string.assigned_shipments_sub),
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.shipments, key = { it.id }) { shipment ->
                            DriverShipmentCard(
                                shipment = shipment,
                                onClick = { onOpenDetails(shipment.id) },
                                isAvailable = false,
                                onTrackClick = null,
                            )
                        }
                    }
                }
            }
        }
    }
}
