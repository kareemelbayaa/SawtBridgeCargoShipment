package com.tajalhowah.myapplication

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tajalhowah.myapplication.ui.driver.DriverAvailableScreen
import com.tajalhowah.myapplication.ui.driver.DriverMyShipmentsScreen
import com.tajalhowah.myapplication.ui.details.ShipmentDetailsScreen
import com.tajalhowah.myapplication.ui.tracking.TrackingScreen

@Composable
fun DriverNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = "driver/home") {
        composable("driver/home") {
            DriverAvailableScreen(
                onOpenDetails = { id -> navController.navigate("shipments/$id") },
                onLogout = { navController.popBackStack() },
            )
        }
        composable("driver/my-shipments") {
            DriverMyShipmentsScreen(
                onOpenTracking = { id -> navController.navigate("shipments/$id/tracking") },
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
