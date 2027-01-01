package com.tajalhowah.myapplication

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.tajalhowah.myapplication.ui.account.AccountScreen
import com.tajalhowah.myapplication.ui.details.ShipmentDetailsScreen
import com.tajalhowah.myapplication.ui.driver.DriverAvailableScreen
import com.tajalhowah.myapplication.ui.driver.DriverMyShipmentsScreen
import com.tajalhowah.myapplication.ui.onboarding.OnboardingViewModel
import com.tajalhowah.myapplication.ui.tracking.DriverDirectionsScreen
import com.tajalhowah.myapplication.ui.tracking.TripReceiptScreen
import kotlinx.coroutines.launch
import com.tajalhowah.myapplication.ui.winch.WinchTrackingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverNavHost(
    onLogout: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
    onInitialDataReady: () -> Unit = {},
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    LaunchedEffect(currentRoute) {
        if (currentRoute != null && currentRoute != "driver/available") {
            onInitialDataReady()
        }
    }

    val showBottomBar = currentRoute == "driver/available" || currentRoute == "driver/my-shipments" || currentRoute == "driver/account"
    val onboardingViewModel = hiltViewModel<OnboardingViewModel>()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val accountDeleteComingSoon = stringResource(R.string.account_delete_coming_soon)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    NavigationBarItem(
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        selected = currentRoute == "driver/available",
                        onClick = {
                            if (currentRoute != "driver/available") {
                                navController.navigate("driver/available") {
                                    popUpTo("driver/available") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_nav_available),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = if (currentRoute == "driver/available") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        },
                        label = { Text(stringResource(R.string.nav_available)) },
                    )
                    NavigationBarItem(
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        selected = currentRoute == "driver/my-shipments",
                        onClick = {
                            if (currentRoute != "driver/my-shipments") {
                                navController.navigate("driver/my-shipments") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_nav_shipments),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = if (currentRoute == "driver/my-shipments") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        },
                        label = { Text(stringResource(R.string.nav_trips)) },
                    )
                    NavigationBarItem(
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        selected = currentRoute == "driver/account",
                        onClick = {
                            if (currentRoute != "driver/account") {
                                navController.navigate("driver/account") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_nav_account),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = if (currentRoute == "driver/account") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        },
                        label = { Text(stringResource(R.string.nav_account)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "driver/available",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("driver/available") {
                DriverAvailableScreen(
                    onOpenDetails = { id -> navController.navigate("shipments/$id") },
                    onLogout = onLogout,
                    onInitialDataReady = onInitialDataReady,
                )
            }
            composable("driver/my-shipments") {
                DriverMyShipmentsScreen(
                    onOpenTracking = { id -> navController.navigate("shipments/$id/tracking") },
                    onOpenDirections = { id -> navController.navigate("shipments/$id/directions") },
                    onOpenDetails = { id -> navController.navigate("shipments/$id") },
                    onOpenWinchDirections = { id -> navController.navigate("winch/$id/tracking") },
                    onOpenWinchReceipt = { id -> navController.navigate("winch/$id/receipt") },
                )
            }
            composable("driver/account") {
                AccountScreen(
                    onLogout = onLogout,
                    onReplayWalkthrough = { onboardingViewModel.reset() },
                    onDeleteAccount = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(accountDeleteComingSoon)
                        }
                    },
                )
            }
            composable("shipments/{shipmentId}") {
                ShipmentDetailsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenTracking = { id -> navController.navigate("shipments/$id/directions") },
                )
            }
            composable("shipments/{shipmentId}/tracking") { backStackEntry ->
                val shipmentId = checkNotNull(backStackEntry.arguments?.getString("shipmentId"))
                DriverDirectionsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenReceipt = {
                        navController.navigate("shipments/$shipmentId/receipt") {
                            popUpTo("shipments/$shipmentId/tracking") { inclusive = true }
                        }
                    },
                )
            }
            composable("shipments/{shipmentId}/directions") { backStackEntry ->
                val shipmentId = checkNotNull(backStackEntry.arguments?.getString("shipmentId"))
                DriverDirectionsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenReceipt = {
                        navController.navigate("shipments/$shipmentId/receipt") {
                            popUpTo("shipments/$shipmentId/directions") { inclusive = true }
                        }
                    },
                )
            }
            composable("shipments/{shipmentId}/receipt") {
                TripReceiptScreen(
                    onDone = {
                        if (!navController.popBackStack("driver/my-shipments", inclusive = false)) {
                            navController.navigate("driver/my-shipments") {
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            composable("winch/{requestId}/tracking") { backStackEntry ->
                val requestId = checkNotNull(backStackEntry.arguments?.getString("requestId"))
                WinchTrackingScreen(
                    onBack = { navController.popBackStack() },
                    onOpenReceipt = { navController.navigate("winch/$requestId/receipt") },
                )
            }
            composable("winch/{requestId}/receipt") { backStackEntry ->
                TripReceiptScreen(
                    onDone = {
                        if (!navController.popBackStack("driver/my-shipments", inclusive = false)) {
                            navController.navigate("driver/my-shipments") {
                                popUpTo("winch/{requestId}/receipt") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
        }
    }
}
