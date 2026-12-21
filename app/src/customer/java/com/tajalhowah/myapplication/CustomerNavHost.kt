package com.tajalhowah.myapplication

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tajalhowah.myapplication.ui.shipments.ShipmentsScreen
import com.tajalhowah.myapplication.ui.create.CreateShipmentScreen
import com.tajalhowah.myapplication.ui.details.ShipmentDetailsScreen
import com.tajalhowah.myapplication.ui.tracking.TrackingScreen

@Composable
fun CustomerNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = "shipments") {
        composable("shipments") {
            ShipmentsScreen(
                onShipmentClick = { id -> navController.navigate("shipments/$id") },
                onCreateClick = { navController.navigate("shipments/create") },
            )
        }
        composable("shipments/create") {
            CreateShipmentScreen(
                onBack = { navController.popBackStack() },
                onCreated = { id -> navController.navigate("shipments/$id") { popUpTo("shipments") } },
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
