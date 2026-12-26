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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.DriverRatingTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateDriverSheet(
    driverName: String,
    onDismiss: () -> Unit,
    isSubmitting: Boolean,
    errorMessage: String?,
    onSubmit: (Int, Set<DriverRatingTag>, String) -> Unit,
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    val selectedTags = remember { mutableStateMapOf<DriverRatingTag, Boolean>() }
    var note by remember { mutableStateOf("") }

    val tags = listOf(
        DriverRatingTag.ON_TIME to R.string.tag_on_time,
        DriverRatingTag.CAREFUL_CARGO to R.string.tag_careful_cargo,
        DriverRatingTag.FAIR_PRICE to R.string.tag_fair_price,
        DriverRatingTag.POLITE to R.string.tag_polite,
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
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                (1..5).forEach { star ->
                    IconButton(onClick = { selectedStars = star }) {
                        Icon(
                            imageVector = if (star <= selectedStars) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = stringResource(R.string.rate_star_description, star),
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }

            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                tags.forEach { (tag, labelRes) ->
                    val isSelected = selectedTags[tag] == true
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTags[tag] = !isSelected },
                        label = { Text(stringResource(labelRes)) },
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(500) },
                label = { Text(stringResource(R.string.rate_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
            )

            errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = {
                    onSubmit(selectedStars, selectedTags.filterValues { it }.keys, note)
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(stringResource(R.string.submit_rating), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
