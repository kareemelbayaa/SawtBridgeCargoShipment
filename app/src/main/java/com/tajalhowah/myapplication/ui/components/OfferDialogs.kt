package com.tajalhowah.myapplication.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.DriverBadgeTier
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.ui.theme.MyApplicationTheme
import java.text.NumberFormat
import java.util.Locale

/**
 * Local helper to format Money in EGP using Locale.US (Western digits 0-9).
 */
private fun formatOfferEgp(money: Money?): String {
    if (money == null) return "0 EGP"
    val major = money.minorUnits.toDouble() / 100.0
    val numberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    return "${numberFormat.format(major)} ${money.currencyCode}"
}

@Composable
fun PlatePill(
    plateNumber: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = plateNumber,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun OfferInfoTag(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SawtOfferDialogShell(
    onDismissRequest: () -> Unit,
    accentColor: Color,
    containerColor: Color,
    iconRes: Int,
    title: String,
    subtitle: String,
    offerAmount: Money?,
    pickupLabel: String,
    dropoffLabel: String,
    errorMessage: String? = null,
    acceptButtonText: String = stringResource(R.string.accept_bid),
    rejectButtonText: String = stringResource(R.string.reject_bid),
    isMutating: Boolean = false,
    dismissible: Boolean = true,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    customContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible,
        ),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header: 56.dp circular icon badge + Title & Subtitle
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.15f),
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (subtitle.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Custom content (e.g. DriverBadgeChip, PlatePill, OfferInfoTag, driverMessage)
                if (customContent != null) {
                    customContent()
                }

                // Tinted hero price card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = containerColor,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.offer_amount_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatOfferEgp(offerAmount),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                        )
                    }
                }

                // Compact Pickup -> Dropoff route timeline with IntrinsicSize.Min connector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Pickup row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(16.dp)
                                .fillMaxHeight(),
                        ) {
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = CircleShape,
                                color = accentColor,
                                modifier = Modifier.size(10.dp),
                            ) {}
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .weight(1f)
                                    .background(MaterialTheme.colorScheme.outlineVariant),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.pickup),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = pickupLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Dropoff row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(16.dp),
                        ) {
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(2.dp),
                                border = BorderStroke(2.dp, accentColor),
                                color = Color.Transparent,
                                modifier = Modifier.size(10.dp),
                            ) {}
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.dropoff),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = dropoffLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                // Optional error banner
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                // Action Buttons: Accept filled button + Reject red-outlined button (52.dp height, 14.dp rounded)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onAccept,
                        enabled = !isMutating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    ) {
                        if (isMutating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text(
                                text = acceptButtonText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isMutating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text(
                            text = rejectButtonText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WinchOfferDialog(
    driverName: String,
    offerAmount: Money,
    pickupLabel: String,
    dropoffLabel: String,
    vehiclePlate: String? = null,
    driverRating: Float? = null,
    completedShipments: Int = 0,
    errorMessage: String? = null,
    isMutating: Boolean = false,
    dismissible: Boolean = false,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val accentColor = MaterialTheme.colorScheme.tertiary
    val containerColor = MaterialTheme.colorScheme.tertiaryContainer

    SawtOfferDialogShell(
        onDismissRequest = onDismissRequest,
        accentColor = accentColor,
        containerColor = containerColor,
        iconRes = R.drawable.ic_winch_topbar,
        title = stringResource(R.string.winch_incoming_offer_title),
        subtitle = "",
        offerAmount = offerAmount,
        pickupLabel = pickupLabel,
        dropoffLabel = dropoffLabel,
        errorMessage = errorMessage,
        acceptButtonText = stringResource(R.string.winch_accept_bid),
        rejectButtonText = stringResource(R.string.winch_reject_bid),
        isMutating = isMutating,
        dismissible = dismissible,
        onAccept = onAccept,
        onReject = onReject,
        customContent = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_winch_topbar),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = driverName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (driverRating != null) {
                                Text(
                                    text = String.format(Locale.US, "%.1f ★", driverRating),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (completedShipments > 0) {
                                Text(
                                    text = stringResource(R.string.winch_trips_count, completedShipments),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                if (!vehiclePlate.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    PlatePill(plateNumber = vehiclePlate)
                }
            }
        },
    )
}

@Composable
fun CargoOfferDialog(
    driverName: String,
    driverRating: Float? = null,
    completedShipments: Int = 0,
    badgeTier: DriverBadgeTier = DriverBadgeTier.NONE,
    offerAmount: Money,
    pickupLabel: String,
    dropoffLabel: String,
    vehiclePlate: String? = null,
    loadingHelp: Boolean = false,
    unloadingHelp: Boolean = false,
    driverMessage: String? = null,
    errorMessage: String? = null,
    isMutating: Boolean = false,
    dismissible: Boolean = false,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val accentColor = MaterialTheme.colorScheme.primary
    val containerColor = MaterialTheme.colorScheme.primaryContainer

    SawtOfferDialogShell(
        onDismissRequest = onDismissRequest,
        accentColor = accentColor,
        containerColor = containerColor,
        iconRes = R.drawable.ic_stat_sawt_truck,
        title = stringResource(R.string.cargo_incoming_offer_title),
        subtitle = driverName,
        offerAmount = offerAmount,
        pickupLabel = pickupLabel,
        dropoffLabel = dropoffLabel,
        errorMessage = errorMessage,
        isMutating = isMutating,
        dismissible = dismissible,
        onAccept = onAccept,
        onReject = onReject,
        customContent = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Driver badge / trust details & plate
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DriverBadgeChip(
                        tier = badgeTier,
                        rating = driverRating,
                        completedShipments = completedShipments,
                    )
                    if (!vehiclePlate.isNullOrBlank()) {
                        Spacer(Modifier.width(8.dp))
                        PlatePill(plateNumber = vehiclePlate)
                    }
                }

                // Loading / Unloading help tags
                if (loadingHelp || unloadingHelp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    ) {
                        if (loadingHelp) {
                            OfferInfoTag(text = stringResource(R.string.loading_help))
                        }
                        if (unloadingHelp) {
                            OfferInfoTag(text = stringResource(R.string.unloading_help))
                        }
                    }
                }

                // Optional driver message quote
                if (!driverMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    ) {
                        Text(
                            text = "“$driverMessage”",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        },
    )
}

@Preview(name = "Winch Offer Dialog (Light)", group = "Dialogs")
@Preview(name = "Winch Offer Dialog (Dark)", group = "Dialogs", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WinchOfferDialogPreview() {
    MyApplicationTheme {
        WinchOfferDialog(
            driverName = "محمود حسن (ونش سريع)",
            offerAmount = Money.ofMajor(850.0),
            pickupLabel = "شارع الهرم، الجيزة",
            dropoffLabel = "الدائري، المعادي",
            vehiclePlate = "و ن ش 4567",
            driverRating = 4.9f,
            completedShipments = 180,
            onAccept = {},
            onReject = {},
            onDismissRequest = {},
        )
    }
}

@Preview(name = "Cargo Offer Dialog (Light)", group = "Dialogs")
@Preview(name = "Cargo Offer Dialog (Dark)", group = "Dialogs", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CargoOfferDialogPreview() {
    MyApplicationTheme {
        CargoOfferDialog(
            driverName = "أحمد ابراهيم",
            driverRating = 4.8f,
            completedShipments = 142,
            badgeTier = DriverBadgeTier.CERTIFIED,
            offerAmount = Money.ofMajor(2400.0),
            pickupLabel = "المنطقة الصناعية، السادس من أكتوبر",
            dropoffLabel = "ميناء الإسكندرية البري",
            vehiclePlate = "أ ب ج 1234",
            loadingHelp = true,
            unloadingHelp = true,
            driverMessage = "جاهز للتحميل الفوري ومعي معدات ربط كاملة.",
            onAccept = {},
            onReject = {},
            onDismissRequest = {},
        )
    }
}
