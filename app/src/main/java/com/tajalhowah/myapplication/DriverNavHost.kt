package com.tajalhowah.myapplication

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.tajalhowah.myapplication.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tajalhowah.myapplication.ui.details.ShipmentDetailsScreen
import com.tajalhowah.myapplication.ui.driver.DriverAvailableScreen
import com.tajalhowah.myapplication.ui.driver.DriverMyShipmentsScreen
import com.tajalhowah.myapplication.ui.tracking.TrackingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverNavHost(
    onLogout: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == "driver/available" || currentRoute == "driver/my-shipments"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "driver/available",
                        onClick = {
                            if (currentRoute != "driver/available") {
                                navController.navigate("driver/available") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Image(painter = painterResource(R.drawable.ic_nav_available), contentDescription = null, modifier = Modifier.size(24.dp)) },
                        label = { Text(stringResource(R.string.nav_available)) },
                    )
                    NavigationBarItem(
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
                        icon = { Image(painter = painterResource(R.drawable.ic_nav_shipments), contentDescription = null, modifier = Modifier.size(24.dp)) },
                        label = { Text(stringResource(R.string.nav_shipments)) },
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
                )
            }
            composable("driver/my-shipments") {
                DriverMyShipmentsScreen(
                    onOpenTracking = { id -> navController.navigate("shipments/$id/tracking") },
                    onOpenDetails = { id -> navController.navigate("shipments/$id") },
                )
            }
            composable("shipments/{shipmentId}") {
                ShipmentDetailsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenTracking = { id -> navController.navigate("shipments/$id/tracking") },
                )
            }
            composable("shipments/{shipmentId}/tracking") {
                TrackingScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
