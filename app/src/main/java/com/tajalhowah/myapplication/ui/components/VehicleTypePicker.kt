package com.tajalhowah.myapplication.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.model.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleTypePicker(
    selected: VehicleType?,
    onSelect: (VehicleType?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val isDark = isSystemInDarkTheme()

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = if (isDark) Color(0xFF1E3A3C) else Color(0xFFEBF4F5),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { expanded = true }),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selected == null) {
                    Image(
                        painter = painterResource(R.drawable.ic_vehicle_other),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.any_suitable_vehicle),
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    )
                } else {
                    Image(
                        painter = painterResource(selected.iconRes()),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = selected.label,
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = capacityHint(selected),
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (expanded) {
            ModalBottomSheet(
                onDismissRequest = { expanded = false },
                containerColor = if (isDark) Color(0xFF081414) else Color(0xFFFFFFFF),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.select_vehicle_type),
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = VehicleType.entries,
                            key = { it.name },
                        ) { type ->
                            VehicleTypeGridItem(
                                type = type,
                                isSelected = selected == type,
                                onClick = {
                                    onSelect(type)
                                    expanded = false
                                },
                            )
                        }
                        items(
                            items = listOf(VehicleType.OTHER),
                            key = { "any" },
                        ) { type ->
                            VehicleTypeGridItem(
                                type = type,
                                isSelected = selected == null,
                                onClick = {
                                    onSelect(null)
                                    expanded = false
                                },
                                labelOverride = stringResource(R.string.any_suitable_vehicle),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleTypeGridItem(
    type: VehicleType,
    isSelected: Boolean,
    onClick: () -> Unit,
    labelOverride: String? = null,
) {
    val borderColor = if (isSelected) Color(0xFF0F5E68) else Color(0xFFDCE7E5)
    val bgColor = if (isSelected) Color(0xFFC7E7EC).copy(alpha = 0.5f) else Color(0xFFFFFFFF)

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(type.iconRes()),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = labelOverride ?: type.label,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun capacityHint(type: VehicleType): String = when (type) {
    VehicleType.PICKUP -> stringResource(R.string.capacity_pickup)
    VehicleType.VAN -> stringResource(R.string.capacity_van)
    VehicleType.BOX_TRUCK -> stringResource(R.string.capacity_box_truck)
    VehicleType.FLATBED -> stringResource(R.string.capacity_flatbed)
    VehicleType.HEAVY_TRUCK -> stringResource(R.string.capacity_heavy_truck)
    VehicleType.TRAILER -> stringResource(R.string.capacity_trailer)
    VehicleType.LOWBED -> stringResource(R.string.capacity_lowbed)
    VehicleType.TANKER -> stringResource(R.string.capacity_tanker)
    VehicleType.CONTAINER_TRUCK -> stringResource(R.string.capacity_container_truck)
    VehicleType.CRANE_TRUCK -> stringResource(R.string.capacity_crane_truck)
    VehicleType.OTHER -> stringResource(R.string.capacity_other)
}
