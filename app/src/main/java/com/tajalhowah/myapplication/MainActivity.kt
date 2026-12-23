package com.tajalhowah.myapplication

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.tajalhowah.myapplication.ui.auth.AuthDestination
import com.tajalhowah.myapplication.ui.auth.AuthViewModel
import com.tajalhowah.myapplication.ui.auth.LoginScreen
import com.tajalhowah.myapplication.ui.auth.RegisterScreen
import com.tajalhowah.myapplication.ui.onboarding.OnboardingScreen
import com.tajalhowah.myapplication.ui.onboarding.OnboardingViewModel
import com.tajalhowah.myapplication.ui.theme.MyApplicationTheme
import com.tajalhowah.myapplication.ui.BrandSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val onboardingViewModel: OnboardingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { false }
        splash.setOnExitAnimationListener { provider -> provider.remove() }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides this) {
                MyApplicationTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        val state by authViewModel.state.collectAsStateWithLifecycle()
                        val onboarding by onboardingViewModel.completed.collectAsStateWithLifecycle()
                        val navController = rememberNavController()

                        var showBrandSplash by remember { mutableStateOf(true) }
                        LaunchedEffect(Unit) {
                            delay(2200L)
                            showBrandSplash = false
                        }

                        Box(modifier = Modifier.fillMaxSize()) {
                            when (state.destination) {
                                is AuthDestination.Login -> {
                                    if (onboarding == false) {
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
                                    CustomerNavHost(
                                        onLogout = { authViewModel.logoutNow() },
                                    )
                                }
                                is AuthDestination.DriverHome -> {
                                    DriverNavHost(
                                        onLogout = { authViewModel.logoutNow() }
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = showBrandSplash || state.isLoadingSession || onboarding == null,
                                exit = fadeOut(tween(350)),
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
