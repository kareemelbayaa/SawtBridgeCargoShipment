package com.tajalhowah.myapplication.ui.winch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.tajalhowah.myapplication.ui.map.LocationSummaryCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WinchRequestScreen(
    onBack: () -> Unit,
    onRequestCreated: (String) -> Unit,
    onPickPickup: () -> Unit,
    onPickDropoff: () -> Unit,
    viewModel: WinchRequestViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { onRequestCreated(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_winch_topbar),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Text(stringResource(R.string.express_winch), fontWeight = FontWeight.Bold)
                    }
                },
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.illu_onboard_winch_rescue),
                        contentDescription = stringResource(R.string.express_winch),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.winch_dispatch_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            LocationSummaryCard(
                title = stringResource(R.string.pickup_location),
                point = state.pickupPoint,
                placeholder = stringResource(R.string.pickup_placeholder),
                onSelectClick = onPickPickup,
                accentColor = MaterialTheme.colorScheme.tertiary,
                onAccentColor = MaterialTheme.colorScheme.onTertiary,
                accentContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
            )
            LocationSummaryCard(
                title = stringResource(R.string.dropoff_location),
                point = state.dropoffPoint,
                placeholder = stringResource(R.string.dropoff_placeholder),
                onSelectClick = onPickDropoff,
                onClearClick = { viewModel.onDropoffSelected(null) },
                accentColor = MaterialTheme.colorScheme.tertiary,
                onAccentColor = MaterialTheme.colorScheme.onTertiary,
                accentContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = viewModel::submit,
                enabled = state.pickupPoint != null && !state.isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                } else {
                    Text(
                        stringResource(R.string.winch_send_request),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
