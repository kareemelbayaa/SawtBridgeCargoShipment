package com.tajalhowah.myapplication.ui.create

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.CargoType
import com.tajalhowah.myapplication.domain.model.Urgency
import com.tajalhowah.myapplication.domain.model.label
import com.tajalhowah.myapplication.ui.components.InfoCard
import com.tajalhowah.myapplication.ui.components.VehicleTypePicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateShipmentScreen(
    onBack: () -> Unit,
    onCreated: (String) -> Unit,
    onPickPickupLocation: (com.tajalhowah.myapplication.domain.model.GeoPoint) -> Unit = {},
    onPickDropoffLocation: (com.tajalhowah.myapplication.domain.model.GeoPoint) -> Unit = {},
    viewModel: CreateShipmentViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = state.errorMessage?.let { stringResource(it) }
    var currentStep by rememberSaveable { mutableIntStateOf(1) }

    fun navigateToStep(targetStep: Int) {
        if (targetStep <= currentStep || (1 until targetStep).map(viewModel::validateStep).all { it }) {
            currentStep = targetStep
        }
    }

    BackHandler(enabled = currentStep > 1) {
        currentStep -= 1
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CreateShipmentEvent.Created -> onCreated(event.shipmentId)
            }
        }
    }
    LaunchedEffect(errorMessage) {
        errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.create_shipment_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentStep > 1) currentStep -= 1 else onBack()
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 3-step wizard progress indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WizardStepChip(
                    stepNumber = 1,
                    title = stringResource(R.string.wizard_step_1),
                    selected = currentStep == 1,
                    onClick = { navigateToStep(1) },
                    modifier = Modifier.weight(1f),
                )
                WizardStepChip(
                    stepNumber = 2,
                    title = stringResource(R.string.wizard_step_2),
                    selected = currentStep == 2,
                    onClick = { navigateToStep(2) },
                    modifier = Modifier.weight(1f),
                )
                WizardStepChip(
                    stepNumber = 3,
                    title = stringResource(R.string.wizard_step_3),
                    selected = currentStep == 3,
                    onClick = { navigateToStep(3) },
                    modifier = Modifier.weight(1f),
                )
            }

            when (currentStep) {
                1 -> {
                    InfoCard(title = stringResource(R.string.route_section)) {
                        com.tajalhowah.myapplication.ui.map.LocationSummaryCard(
                            title = stringResource(R.string.pickup_location),
                            point = state.pickupPoint,
                            placeholder = stringResource(R.string.pickup_placeholder),
                            onSelectClick = { onPickPickupLocation(state.pickupPoint) },
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = state.pickupAddress,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.pickup_address_label)) },
                            isError = state.fieldErrors.containsKey("pickupAddress"),
                            supportingText = {
                                state.fieldErrors["pickupAddress"]?.let {
                                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(Modifier.height(14.dp))
                        com.tajalhowah.myapplication.ui.map.LocationSummaryCard(
                            title = stringResource(R.string.dropoff_location),
                            point = state.dropoffPoint,
                            placeholder = stringResource(R.string.dropoff_placeholder),
                            onSelectClick = { onPickDropoffLocation(state.dropoffPoint) },
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = state.dropoffAddress,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.dropoff_address_label)) },
                            isError = state.fieldErrors.containsKey("dropoffAddress"),
                            supportingText = {
                                state.fieldErrors["dropoffAddress"]?.let {
                                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        state.estimatedDistanceKm?.let { distance ->
                            Spacer(Modifier.height(10.dp))
                            Text(
                                stringResource(
                                    R.string.estimated_distance_fmt,
                                    com.tajalhowah.myapplication.ui.components.Formatters.distanceKm(km = distance, context = LocalContext.current),
                                    state.estimatedDurationMinutes?.let { com.tajalhowah.myapplication.ui.components.Formatters.durationMinutes(it) } ?: ""
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = state.pickupContactName,
                            onValueChange = viewModel::onPickupContactNameChange,
                            label = { Text(stringResource(R.string.pickup_contact_name)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.pickupContactPhone,
                            onValueChange = viewModel::onPickupContactPhoneChange,
                            label = { Text(stringResource(R.string.pickup_contact_phone)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = state.fieldErrors.containsKey("pickupContactPhone"),
                            supportingText = {
                                state.fieldErrors["pickupContactPhone"]?.let {
                                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.dropoffContactName,
                            onValueChange = viewModel::onDropoffContactNameChange,
                            label = { Text(stringResource(R.string.dropoff_contact_name)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.dropoffContactPhone,
                            onValueChange = viewModel::onDropoffContactPhoneChange,
                            label = { Text(stringResource(R.string.dropoff_contact_phone)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = state.fieldErrors.containsKey("dropoffContactPhone"),
                            supportingText = {
                                state.fieldErrors["dropoffContactPhone"]?.let {
                                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    }
                }
                2 -> {
                    InfoCard(title = stringResource(R.string.cargo_info_section)) {
                        OutlinedTextField(
                            value = state.cargoDescription,
                            onValueChange = viewModel::onCargoDescriptionChange,
                            label = { Text(stringResource(R.string.cargo_desc_label)) },
                            placeholder = { Text(stringResource(R.string.cargo_desc_placeholder)) },
                            isError = state.fieldErrors.containsKey("cargoDescription"),
                            supportingText = {
                                state.fieldErrors["cargoDescription"]?.let {
                                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(stringResource(R.string.cargo_type_header), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CargoType.entries.forEach { type ->
                                FilterChip(
                                    selected = state.cargoType == type,
                                    onClick = { viewModel.onCargoTypeChange(type) },
                                    label = { Text(type.label) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_cargo_box),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = state.weightKg,
                            onValueChange = viewModel::onWeightChange,
                            label = { Text(stringResource(R.string.weight_approx_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = state.fieldErrors.containsKey("weightKg"),
                            supportingText = {
                                state.fieldErrors["weightKg"]?.let {
                                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_cargo_heavy),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    }

                    InfoCard(title = stringResource(R.string.vehicle_budget_section)) {
                        VehicleTypePicker(
                            selected = state.requiredVehicleType,
                            onSelect = viewModel::onVehicleTypeChange,
                        )
                        state.fieldErrors["requiredVehicleType"]?.let {
                            Text(
                                text = stringResource(it),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }

                    InfoCard(title = stringResource(R.string.additional_services)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(R.string.loading_help), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(12.dp))
                            Switch(checked = state.requiresLoadingHelp, onCheckedChange = viewModel::onLoadingHelpChange)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(R.string.unloading_help), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(12.dp))
                            Switch(checked = state.requiresUnloadingHelp, onCheckedChange = viewModel::onUnloadingHelpChange)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_cargo_fragile),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.fragile_cargo), style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.weight(1f))
                            Switch(checked = state.isFragile, onCheckedChange = viewModel::onFragileChange)
                        }
                    }
                }
                3 -> {
                    InfoCard(title = stringResource(R.string.vehicle_budget_section)) {
                        OutlinedTextField(
                            value = state.maxBudgetMajor,
                            onValueChange = viewModel::onMaxBudgetChange,
                            label = { Text(stringResource(R.string.max_budget_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = state.fieldErrors.containsKey("maxBudget"),
                            supportingText = {
                                state.fieldErrors["maxBudget"]?.let {
                                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(stringResource(R.string.urgency_header), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Urgency.entries.forEach { urgency ->
                                FilterChip(
                                    selected = state.urgency == urgency,
                                    onClick = { viewModel.onUrgencyChange(urgency) },
                                    label = { Text(urgency.label) },
                                )
                            }
                        }
                    }
                }
            }

            // Wizard navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep -= 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        Text(stringResource(R.string.back))
                    }
                }
                if (currentStep < 3) {
                    Button(
                        onClick = {
                            if (viewModel.validateStep(currentStep)) currentStep += 1
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        Text(stringResource(R.string.next))
                    }
                } else {
                    Button(
                        onClick = viewModel::submit,
                        enabled = !state.isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.publishing),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.publish_shipment_btn),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun WizardStepChip(
    stepNumber: Int,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.height(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
