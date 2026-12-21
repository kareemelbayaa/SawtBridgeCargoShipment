package com.tajalhowah.myapplication

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.ui.create.CreateShipmentScreen
import com.tajalhowah.myapplication.ui.details.ShipmentDetailsScreen
import com.tajalhowah.myapplication.ui.home.CustomerHomeScreen
import com.tajalhowah.myapplication.ui.map.LocationPickerScreen
import com.tajalhowah.myapplication.ui.shipments.ShipmentsScreen
import com.tajalhowah.myapplication.ui.tracking.TrackingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerNavHost(
    onLogout: () -> Unit = {},
    onPickupPointSelected: (GeoPoint) -> Unit = {},
    onDropoffPointSelected: (GeoPoint) -> Unit = {},
    navController: NavHostController = rememberNavController(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == "customer/home" || currentRoute == "customer/shipments"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "customer/home",
                        onClick = {
                            if (currentRoute != "customer/home") {
                                navController.navigate("customer/home") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home)) },
                    )
                    NavigationBarItem(
                        selected = currentRoute == "customer/shipments",
                        onClick = {
                            if (currentRoute != "customer/shipments") {
                                navController.navigate("customer/shipments") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_shipments)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "customer/home",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("customer/home") {
                CustomerHomeScreen(
                    onCreateShipmentClick = { navController.navigate("shipments/create") },
                    onViewShipmentsClick = { navController.navigate("customer/shipments") },
                    onLogout = onLogout,
                )
            }
            composable("customer/shipments") {
                ShipmentsScreen(
                    onShipmentClick = { id -> navController.navigate("shipments/$id") },
                    onCreateClick = { navController.navigate("shipments/create") },
                    onLogout = onLogout,
                )
            }
            composable("shipments/create") {
                CreateShipmentScreen(
                    onBack = { navController.popBackStack() },
                    onPickPickupLocation = { point ->
                        navController.navigate("location-picker/pickup") {
                            popUpTo("shipments/create") { inclusive = true }
                        }
                    },
                    onPickDropoffLocation = { point ->
                        navController.navigate("location-picker/dropoff") {
                            popUpTo("shipments/create") { inclusive = true }
                        }
                    },
                    onCreated = { id ->
                        navController.navigate("shipments/$id") { popUpTo("shipments/create") { inclusive = true } }
                    },
                )
            }
            composable("location-picker/pickup") {
                LocationPickerScreen(
                    initialPoint = null,
                    onPointSelected = { selected ->
                        navController.popBackStack()
                        onPickupPointSelected(selected)
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("location-picker/dropoff") {
                LocationPickerScreen(
                    initialPoint = null,
                    onPointSelected = { selected ->
                        navController.popBackStack()
                        onDropoffPointSelected(selected)
                    },
                    onBack = { navController.popBackStack() },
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
