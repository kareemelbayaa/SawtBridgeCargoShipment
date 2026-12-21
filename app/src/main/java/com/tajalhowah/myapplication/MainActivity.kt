package com.tajalhowah.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.compose.runtime.CompositionLocalProvider
import com.tajalhowah.myapplication.ui.auth.AuthDestination
import com.tajalhowah.myapplication.ui.auth.AuthViewModel
import com.tajalhowah.myapplication.ui.auth.LoginScreen
import com.tajalhowah.myapplication.ui.auth.RegisterScreen
import com.tajalhowah.myapplication.ui.create.CreateShipmentViewModel
import com.tajalhowah.myapplication.ui.theme.MyApplicationTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { authViewModel.state.value.isLoadingSession }
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides this) {
                MyApplicationTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        val state by authViewModel.state.collectAsStateWithLifecycle()
                        val navController = rememberNavController()
                        val createViewModel: CreateShipmentViewModel = hiltViewModel<CreateShipmentViewModel>()

                        if (state.isLoadingSession) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            when (state.destination) {
                                is AuthDestination.Login -> {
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
                                is AuthDestination.CustomerHome -> {
                                    CustomerNavHost(
                                        onLogout = { authViewModel.logoutNow() },
                                        onPickupPointSelected = { point ->
                                            createViewModel.onPickupPointSelected(point)
                                        },
                                        onDropoffPointSelected = { point ->
                                            createViewModel.onDropoffPointSelected(point)
                                        },
                                    )
                                }
                                is AuthDestination.DriverHome -> {
                                    DriverNavHost(
                                        onLogout = { authViewModel.logoutNow() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
