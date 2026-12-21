package com.tajalhowah.myapplication.ui.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.domain.model.CargoType
import com.tajalhowah.myapplication.domain.model.Urgency
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.ui.components.InfoCard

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

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CreateShipmentEvent.Created -> onCreated(event.shipmentId)
            }
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("شحنة جديدة", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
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
            Text(
                "املأ تفاصيل شحنتك وسيتنافس السائقون عليها بأفضل الأسعار.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            InfoCard(title = "نوع الشحنة") {
                OutlinedTextField(
                    value = state.cargoDescription,
                    onValueChange = viewModel::onCargoDescriptionChange,
                    label = { Text("وصف الشحنة *") },
                    placeholder = { Text("مثال: أثاث مكتبي — طاولات وكراسي") },
                    isError = state.fieldErrors.containsKey("cargoDescription"),
                    supportingText = {
                        state.fieldErrors["cargoDescription"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                )
                Spacer(Modifier.height(12.dp))
                Text("نوع البضاعة", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CargoType.entries.forEach { type ->
                        FilterChip(
                            selected = state.cargoType == type,
                            onClick = { viewModel.onCargoTypeChange(type) },
                            label = { Text(type.labelAr) },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = state.weightKg,
                    onValueChange = viewModel::onWeightChange,
                    label = { Text("الوزن التقريبي (كجم)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = state.fieldErrors.containsKey("weightKg"),
                    supportingText = {
                        state.fieldErrors["weightKg"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            InfoCard(title = "المسار") {
                com.tajalhowah.myapplication.ui.map.LocationSummaryCard(
                    title = "موقع الاستلام",
                    point = state.pickupPoint,
                    placeholder = "لم يتم تحديد موقع الاستلام بعد",
                    onSelectClick = { onPickPickupLocation(state.pickupPoint) },
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.pickupAddress,
                    onValueChange = viewModel::onPickupAddressChange,
                    label = { Text("عنوان الاستلام *") },
                    isError = state.fieldErrors.containsKey("pickupAddress"),
                    supportingText = {
                        state.fieldErrors["pickupAddress"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(14.dp))
                com.tajalhowah.myapplication.ui.map.LocationSummaryCard(
                    title = "موقع التسليم",
                    point = state.dropoffPoint,
                    placeholder = "لم يتم تحديد موقع التسليم بعد",
                    onSelectClick = { onPickDropoffLocation(state.dropoffPoint) },
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.dropoffAddress,
                    onValueChange = viewModel::onDropoffAddressChange,
                    label = { Text("عنوان التسليم *") },
                    isError = state.fieldErrors.containsKey("dropoffAddress"),
                    supportingText = {
                        state.fieldErrors["dropoffAddress"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                state.estimatedDistanceKm?.let { distance ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "المسافة التقديرية: ${com.tajalhowah.myapplication.ui.components.Formatters.distanceKm(distance)}" +
                            (state.estimatedDurationMinutes?.let { " • ${com.tajalhowah.myapplication.ui.components.Formatters.durationMinutes(it)}" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = state.contactName,
                    onValueChange = viewModel::onContactNameChange,
                    label = { Text("اسم جهة الاستلام/التسليم (اختياري)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.contactPhone,
                    onValueChange = viewModel::onContactPhoneChange,
                    label = { Text("رقم الهاتف (اختياري)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            InfoCard(title = "المركبة والميزانية") {
                VehicleTypeDropdown(
                    selected = state.requiredVehicleType,
                    onSelect = viewModel::onVehicleTypeChange,
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = state.maxBudgetMajor,
                    onValueChange = viewModel::onMaxBudgetChange,
                    label = { Text("الميزانية القصوى (جنيه، اختياري)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = state.fieldErrors.containsKey("maxBudget"),
                    supportingText = {
                        state.fieldErrors["maxBudget"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(10.dp))
                Text("الأولوية", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Urgency.entries.forEach { urgency ->
                        FilterChip(
                            selected = state.urgency == urgency,
                            onClick = { viewModel.onUrgencyChange(urgency) },
                            label = { Text(urgency.labelAr) },
                        )
                    }
                }
            }

            InfoCard(title = "خدمات إضافية") {
                SwitchRow("تحتاج مساعدة في التحميل", state.requiresLoadingHelp, viewModel::onLoadingHelpChange)
                SwitchRow("تحتاج مساعدة في التنزيل", state.requiresUnloadingHelp, viewModel::onUnloadingHelpChange)
                SwitchRow("الشحنة قابلة للكسر", state.isFragile, viewModel::onFragileChange)
            }

            Button(
                onClick = viewModel::submit,
                enabled = !state.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                    Text("جارٍ النشر…")
                } else {
                    Text("انشر الشحنة واستقبل العروض", style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleTypeDropdown(
    selected: VehicleType?,
    onSelect: (VehicleType?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = selected?.labelAr ?: "أي مركبة مناسبة",
            onValueChange = {},
            readOnly = true,
            label = { Text("نوع المركبة المطلوبة") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            androidx.compose.material3.DropdownMenuItem(
                text = { Text("أي مركبة مناسبة") },
                onClick = {
                    onSelect(null)
                    expanded = false
                },
            )
            VehicleType.entries.forEach { type ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(type.labelAr) },
                    onClick = {
                        onSelect(type)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
