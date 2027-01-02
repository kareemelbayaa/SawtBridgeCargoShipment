package com.tajalhowah.myapplication.ui.account

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.DriverBadgeEvaluator
import com.tajalhowah.myapplication.domain.model.DriverBadgeTier
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.model.label
import com.tajalhowah.myapplication.ui.auth.AuthViewModel
import com.tajalhowah.myapplication.ui.components.DriverBadgeChip
import com.tajalhowah.myapplication.ui.components.LanguageMenu
import com.tajalhowah.myapplication.ui.components.LocaleHelper
import com.tajalhowah.myapplication.ui.components.PlatePill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    onLogout: () -> Unit,
    onReplayWalkthrough: () -> Unit,
    onDeleteAccount: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val isArabic = LocaleHelper.isArabicLocale()
    val authState by authViewModel.state.collectAsStateWithLifecycle()
    val session = authState.session
    val context = LocalContext.current

    val user = session?.user
    val driverProfile = session?.driverProfile
    val isDriver = session?.isDriver == true
    val isWinchDriver = isDriver && driverProfile?.vehicleType == VehicleType.WINCH

    val name = user?.name?.takeIf { it.isNotBlank() } ?: if (isArabic) "عميل تجريبي" else "Demo Customer"
    val phone = user?.phone ?: ""
    val email = user?.email
    val roleLabel = when {
        isWinchDriver -> if (isArabic) "سائق ونش" else "Winch Driver"
        isDriver -> if (isArabic) "سائق شحن" else "Cargo Driver"
        else -> user?.role?.label ?: (if (isArabic) "عميل" else "Customer")
    }
    val completedShipments = user?.completedShipments ?: driverProfile?.completedShipments ?: 0
    val rating = user?.rating ?: driverProfile?.rating
    val isVerified = user?.isVerified == true
    val badgeTier = if (isDriver) {
        DriverBadgeEvaluator.evaluate(
            isKycApproved = isVerified,
            rating = rating,
            completedShipments = completedShipments,
            recentCancellationRate = 0f,
        )
    } else {
        DriverBadgeTier.NONE
    }
    val kycStatusLabel = if (isVerified) stringResource(R.string.kyc_approved) else stringResource(R.string.kyc_pending)

    val avatarContainerColor = if (isWinchDriver) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.account_title), fontWeight = FontWeight.Bold) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_sawt_logo_mark),
                contentDescription = stringResource(R.string.account_avatar),
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(avatarContainerColor),
            )

            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            if (phone.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text(text = phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            email?.let { em ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text(text = em, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(
                text = roleLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (isWinchDriver) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )

            if (isDriver) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = stringResource(R.string.account_driver_section), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        DriverBadgeChip(tier = badgeTier, rating = rating, completedShipments = completedShipments)
                        driverProfile?.vehicleType?.let { vType ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${if (isArabic) "نوع المركبة:" else "Vehicle:"} ${vType.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                driverProfile.vehiclePlate?.takeIf { it.isNotBlank() }?.let { plate ->
                                    PlatePill(plateNumber = plate)
                                }
                            }
                        }
                        if (badgeTier == DriverBadgeTier.VERIFIED) {
                            Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.account_trips_to_certified, completedShipments), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                LinearProgressIndicator(progress = { completedShipments.coerceAtMost(10) / 10f }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        Text(text = stringResource(R.string.account_kyc_status, kycStatusLabel), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = stringResource(R.string.language), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(text = if (isArabic) stringResource(R.string.arabic) else stringResource(R.string.english), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.weight(1f))
                    LanguageMenu()
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Sync, contentDescription = stringResource(R.string.replay_walkthrough), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(text = stringResource(R.string.replay_walkthrough), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onReplayWalkthrough) { Text(stringResource(R.string.replay)) }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.account_delete_account), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.account_delete_account), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(text = stringResource(R.string.account_delete_coming_soon), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = {
                        Toast.makeText(context, context.getString(R.string.account_delete_coming_soon), Toast.LENGTH_SHORT).show()
                        onDeleteAccount()
                    }) { Text(stringResource(R.string.coming_soon)) }
                }
            }

            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.error)) {
                Icon(Icons.Default.Logout, contentDescription = stringResource(R.string.logout), tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(R.string.logout), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
