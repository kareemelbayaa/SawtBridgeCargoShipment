package com.tajalhowah.myapplication

import android.os.Bundle
import android.content.Intent
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.ui.auth.AuthDestination
import com.tajalhowah.myapplication.ui.auth.AuthViewModel
import com.tajalhowah.myapplication.ui.auth.LoginScreen
import com.tajalhowah.myapplication.ui.auth.RegisterScreen
import com.tajalhowah.myapplication.ui.components.ErrorState
import com.tajalhowah.myapplication.ui.onboarding.OnboardingScreen
import com.tajalhowah.myapplication.ui.onboarding.OnboardingViewModel
import com.tajalhowah.myapplication.ui.theme.MyApplicationTheme
import com.tajalhowah.myapplication.ui.BrandSplashScreen
import com.tajalhowah.myapplication.data.notification.TripNotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val onboardingViewModel: OnboardingViewModel by viewModels()
    private var notificationTrackingShipmentId by mutableStateOf<String?>(null)
    private var notificationTrackingWinchRequestId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { false }
        splash.setOnExitAnimationListener { provider -> provider.remove() }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val (intentTrackingShipmentId, intentTrackingWinchRequestId) = consumeTrackingIntent(intent)
        notificationTrackingShipmentId =
            savedInstanceState?.getString(STATE_NOTIFICATION_TRACKING_SHIPMENT_ID)
                ?: intentTrackingShipmentId
        notificationTrackingWinchRequestId =
            savedInstanceState?.getString(STATE_NOTIFICATION_TRACKING_WINCH_REQUEST_ID)
                ?: intentTrackingWinchRequestId
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides this) {
                MyApplicationTheme {
                    val focusManager = LocalFocusManager.current
                    val keyboardController = LocalSoftwareKeyboardController.current
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                    },
                                )
                            },
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        val state by authViewModel.state.collectAsStateWithLifecycle()
                        val onboarding by onboardingViewModel.completed.collectAsStateWithLifecycle()
                        val navController = rememberNavController()

                        var minimumSplashDurationElapsed by rememberSaveable { mutableStateOf(false) }
                        var startupSplashDismissed by rememberSaveable { mutableStateOf(false) }
                        var driverInitialDataReady by rememberSaveable { mutableStateOf(false) }

                        LaunchedEffect(startupSplashDismissed) {
                            if (!startupSplashDismissed && !minimumSplashDurationElapsed) {
                                delay(1500L.milliseconds)
                                minimumSplashDurationElapsed = true
                            }
                        }

                        val startupStateReady = !state.isLoadingSession && onboarding != null
                        val initialDestinationDataReady = when {
                            !startupStateReady || state.sessionError != null -> true
                            state.destination is AuthDestination.DriverHome &&
                                notificationTrackingShipmentId == null &&
                                notificationTrackingWinchRequestId == null -> driverInitialDataReady
                            else -> true
                        }

                        LaunchedEffect(startupStateReady) {
                            if (startupStateReady && !startupSplashDismissed) {
                                delay(3000L.milliseconds)
                                startupSplashDismissed = true
                            }
                        }

                        LaunchedEffect(
                            minimumSplashDurationElapsed,
                            startupStateReady,
                            initialDestinationDataReady,
                        ) {
                            if (
                                minimumSplashDurationElapsed &&
                                startupStateReady &&
                                initialDestinationDataReady
                            ) {
                                startupSplashDismissed = true
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (startupStateReady && state.sessionError == null) {
                                when (state.destination) {
                                    is AuthDestination.Login -> {
                                        if (onboarding == false) {
                                            // Keep the persisted first-run walkthrough gate easy to revise.
                                            OnboardingScreen(
                                                onComplete = { onboardingViewModel.complete() },
                                                onReset = { onboardingViewModel.reset() },
                                            )
                                        } else {
                                            NavHost(
                                                navController = navController,
                                                startDestination = "login",
                                            ) {
                                                composable("login") {
                                                    LoginScreen(
                                                        onLoginSuccess = {},
                                                        onRegisterClick = { navController.navigate("register") },
                                                    )
                                                }
                                                composable("register") {
                                                    RegisterScreen(
                                                        onBackToLogin = { navController.popBackStack() },
                                                        onRegisterSuccess = {},
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    is AuthDestination.CustomerHome -> {
                                        renderCustomerHost()
                                    }
                                    is AuthDestination.DriverHome -> {
                                        if (notificationTrackingShipmentId != null || notificationTrackingWinchRequestId != null) {
                                            renderCustomerHost()
                                        } else {
                                            DriverNavHost(
                                                onLogout = { authViewModel.logoutNow() },
                                                onInitialDataReady = { driverInitialDataReady = true },
                                            )
                                        }
                                    }
                                }
                            }

                            if (startupSplashDismissed && state.sessionError != null) {
                                ErrorState(
                                    message = stringResource(R.string.session_restore_failed),
                                    onRetry = authViewModel::retrySession,
                                )
                            }

                            if (!startupSplashDismissed) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(Unit) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    awaitPointerEvent(PointerEventPass.Initial)
                                                        .changes
                                                        .forEach { it.consume() }
                                                }
                                            }
                                        },
                                ) {
                                    BrandSplashScreen()
                                }
                            }

                        }
                    }
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun renderCustomerHost() {
        CustomerNavHost(
            onLogout = { authViewModel.logoutNow() },
            pendingTrackingShipmentId = notificationTrackingShipmentId,
            onTrackingDismissed = {
                notificationTrackingShipmentId = null
            },
            pendingTrackingWinchRequestId = notificationTrackingWinchRequestId,
            onWinchTrackingDismissed = {
                notificationTrackingWinchRequestId = null
            },
        )
    }

    private fun consumeTrackingIntent(launchIntent: Intent): Pair<String?, String?> {
        val openTracking = launchIntent.getBooleanExtra(TripNotificationHelper.EXTRA_OPEN_TRACKING, false)
        val shipmentId = if (openTracking) {
            launchIntent.getStringExtra(TripNotificationHelper.EXTRA_SHIPMENT_ID)
                ?.takeIf(String::isNotBlank)
        } else {
            null
        }
        val winchRequestId = if (openTracking) {
            launchIntent.getStringExtra(TripNotificationHelper.EXTRA_WINCH_REQUEST_ID)
                ?.takeIf(String::isNotBlank)
        } else {
            null
        }
        launchIntent.removeExtra(TripNotificationHelper.EXTRA_OPEN_TRACKING)
        launchIntent.removeExtra(TripNotificationHelper.EXTRA_SHIPMENT_ID)
        launchIntent.removeExtra(TripNotificationHelper.EXTRA_WINCH_REQUEST_ID)
        setIntent(launchIntent)
        return shipmentId to winchRequestId
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val (shipmentId, winchRequestId) = consumeTrackingIntent(intent)
        notificationTrackingShipmentId = shipmentId
        notificationTrackingWinchRequestId = winchRequestId
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_NOTIFICATION_TRACKING_SHIPMENT_ID, notificationTrackingShipmentId)
        outState.putString(STATE_NOTIFICATION_TRACKING_WINCH_REQUEST_ID, notificationTrackingWinchRequestId)
        super.onSaveInstanceState(outState)
    }

    private companion object {
        const val STATE_NOTIFICATION_TRACKING_SHIPMENT_ID = "notification_tracking_shipment_id"
        const val STATE_NOTIFICATION_TRACKING_WINCH_REQUEST_ID = "notification_tracking_winch_request_id"
    }
}
