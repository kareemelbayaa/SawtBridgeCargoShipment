package com.tajalhowah.myapplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.DriverBadgeTier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateDriverSheet(
    driverName: String = "Ahmed M.",
    badgeTier: DriverBadgeTier = DriverBadgeTier.CERTIFIED,
    rating: Float = 4.9f,
    completedTrips: Int = 124,
    onDismiss: () -> Unit,
    onSubmit: (Int, List<String>, String) -> Unit,
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    val selectedTags = remember { mutableStateMapOf<String, Boolean>() }
    var note by remember { mutableStateOf("") }

    val tags = listOf(
        stringResource(R.string.tag_on_time),
        stringResource(R.string.tag_careful_cargo),
        stringResource(R.string.tag_fair_price),
        stringResource(R.string.tag_polite),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.rate_driver_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.rate_driver_sub),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Driver header + DriverBadgeChip
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = driverName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        DriverBadgeChip(tier = badgeTier, rating = rating, completedShipments = completedTrips)
                    }
                }
            }

            // Interactive 1-5 amber star selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                (1..5).forEach { star ->
                    IconButton(onClick = { selectedStars = star }) {
                        Icon(
                            imageVector = if (star <= selectedStars) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB77A),
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }

            // Toggleable quick feedback tags
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                tags.forEach { tag ->
                    val isSelected = selectedTags[tag] == true
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTags[tag] = !isSelected },
                        label = { Text(tag) },
                    )
                }
            }

            // Optional note field
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.rate_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
            )

            // Submit Rating button
            Button(
                onClick = {
                    onSubmit(selectedStars, selectedTags.filterValues { it }.keys.toList(), note)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(stringResource(R.string.submit_rating), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
