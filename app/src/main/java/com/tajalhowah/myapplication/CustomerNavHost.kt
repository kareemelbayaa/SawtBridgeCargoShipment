package com.tajalhowah.myapplication

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.ui.account.AccountScreen
import com.tajalhowah.myapplication.ui.create.CreateShipmentScreen
import com.tajalhowah.myapplication.ui.create.CreateShipmentViewModel
import com.tajalhowah.myapplication.ui.details.CustomerCargoOffersViewModel
import com.tajalhowah.myapplication.ui.details.ShipmentDetailsScreen
import com.tajalhowah.myapplication.ui.home.CustomerHomeScreen
import com.tajalhowah.myapplication.ui.map.LocationPickerScreen
import com.tajalhowah.myapplication.ui.onboarding.OnboardingViewModel
import com.tajalhowah.myapplication.ui.shipments.ShipmentsScreen
import com.tajalhowah.myapplication.ui.tracking.TrackingScreen
import com.tajalhowah.myapplication.ui.tracking.TripReceiptScreen
import kotlinx.coroutines.launch
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.ui.winch.CustomerWinchOffersViewModel
import com.tajalhowah.myapplication.ui.components.WinchOfferDialog
import com.tajalhowah.myapplication.ui.components.CargoOfferDialog
import com.tajalhowah.myapplication.ui.winch.WinchRequestScreen
import com.tajalhowah.myapplication.ui.winch.WinchRequestViewModel
import com.tajalhowah.myapplication.ui.winch.WinchTrackingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerNavHost(
    onLogout: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
    pendingTrackingShipmentId: String? = null,
    onTrackingDismissed: () -> Unit = {},
    pendingTrackingWinchRequestId: String? = null,
    onWinchTrackingDismissed: () -> Unit = {},
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val accountDeleteComingSoon = stringResource(R.string.account_delete_coming_soon)
    BackHandler(
        enabled = pendingTrackingShipmentId != null &&
            currentRoute == "shipments/{shipmentId}/tracking",
    ) {
        onTrackingDismissed()
    }
    BackHandler(
        enabled = pendingTrackingWinchRequestId != null &&
            currentRoute == "winch/{requestId}/tracking",
    ) {
        onWinchTrackingDismissed()
    }
    LaunchedEffect(pendingTrackingShipmentId) {
        pendingTrackingShipmentId?.let { shipmentId ->
            navController.navigate("shipments/$shipmentId/tracking") {
                launchSingleTop = true
            }
        }
    }
    LaunchedEffect(pendingTrackingWinchRequestId) {
        pendingTrackingWinchRequestId?.let { requestId ->
            navController.navigate("winch/$requestId/tracking") {
                launchSingleTop = true
            }
        }
    }

    val showBottomBar = currentRoute == "customer/home" || currentRoute == "customer/shipments" || currentRoute == "customer/account"
    val onboardingViewModel = hiltViewModel<OnboardingViewModel>()
    val offersViewModel: CustomerWinchOffersViewModel = hiltViewModel()
    val offersState by offersViewModel.state.collectAsStateWithLifecycle()

    val cargoOffersViewModel: CustomerCargoOffersViewModel = hiltViewModel()
    val cargoOffersState by cargoOffersViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(offersViewModel) {
        offersViewModel.acceptedRequestId.collect { requestId ->
            navController.navigate("winch/$requestId/tracking") {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(cargoOffersViewModel) {
        cargoOffersViewModel.acceptedShipmentId.collect { shipmentId ->
            navController.navigate("shipments/$shipmentId/tracking") {
                launchSingleTop = true
            }
        }
    }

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
                        selected = currentRoute == "customer/home",
                        onClick = {
                            if (currentRoute != "customer/home") {
                                navController.navigate("customer/home") {
                                    popUpTo("customer/home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_stat_sawt_truck),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = if (currentRoute == "customer/home") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        },
                        label = { Text(stringResource(R.string.nav_home)) },
                    )
                    NavigationBarItem(
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        selected = currentRoute == "customer/shipments",
                        onClick = {
                            if (currentRoute != "customer/shipments") {
                                navController.navigate("customer/shipments") {
                                    popUpTo("customer/home") { saveState = true }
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
                                tint = if (currentRoute == "customer/shipments") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        },
                        label = { Text(stringResource(R.string.nav_shipments)) },
                    )
                    NavigationBarItem(
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        selected = currentRoute == "customer/account",
                        onClick = {
                            if (currentRoute != "customer/account") {
                                navController.navigate("customer/account") {
                                    popUpTo("customer/home") { saveState = true }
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
                                tint = if (currentRoute == "customer/account") {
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
            startDestination = "customer/home",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("customer/home") {
                CustomerHomeScreen(
                    onCreateShipmentClick = { navController.navigate("shipments/create") },
                    onViewShipmentsClick = { navController.navigate("customer/shipments") },
                    onWinchClick = { navController.navigate("winch/request") },
                    onWinchRequestClick = { id, status ->
                        navController.navigate(if (status == WinchStatus.COMPLETED) "winch/$id/receipt" else "winch/$id/tracking")
                    },
                    onLogout = onLogout,
                )
            }
            composable("customer/shipments") {
                ShipmentsScreen(
                    onShipmentClick = { id -> navController.navigate("shipments/$id") },
                    onCreateClick = { navController.navigate("shipments/create") },
                    onWinchClick = { navController.navigate("winch/request") },
                    onWinchRequestClick = { id, status ->
                        navController.navigate(if (status == WinchStatus.COMPLETED) "winch/$id/receipt" else "winch/$id/tracking")
                    },
                    onLogout = onLogout,
                )
            }
            composable("customer/account") {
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
            composable("shipments/create") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("shipments/create")
                }
                val createViewModel = hiltViewModel<CreateShipmentViewModel>(parentEntry)
                CreateShipmentScreen(
                    viewModel = createViewModel,
                    onBack = { navController.popBackStack() },
                    onPickPickupLocation = { point ->
                        navController.navigate("location-picker/pickup")
                    },
                    onPickDropoffLocation = { point ->
                        navController.navigate("location-picker/dropoff")
                    },
                    onCreated = { id ->
                        navController.navigate("shipments/$id") { popUpTo("shipments/create") { inclusive = true } }
                    },
                )
            }
            composable("location-picker/pickup") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("shipments/create")
                }
                val createViewModel = hiltViewModel<CreateShipmentViewModel>(parentEntry)
                val currentState by createViewModel.state.collectAsStateWithLifecycle()
                LocationPickerScreen(
                    initialPoint = currentState.pickupPoint,
                    onPointSelected = { selected ->
                        createViewModel.onPickupPointSelected(selected)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("location-picker/dropoff") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("shipments/create")
                }
                val createViewModel = hiltViewModel<CreateShipmentViewModel>(parentEntry)
                val currentState by createViewModel.state.collectAsStateWithLifecycle()
                LocationPickerScreen(
                    initialPoint = currentState.dropoffPoint,
                    onPointSelected = { selected ->
                        createViewModel.onDropoffPointSelected(selected)
                        navController.popBackStack()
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
                TrackingScreen(
                    onBack = {
                        navController.popBackStack()
                        if (pendingTrackingShipmentId != null) onTrackingDismissed()
                    },
                )
            }
            composable("winch/request") { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry("winch/request") }
                val winchViewModel = hiltViewModel<WinchRequestViewModel>(parentEntry)
                WinchRequestScreen(
                    onBack = { navController.popBackStack() },
                    onRequestCreated = { id ->
                        navController.navigate("winch/$id/tracking") {
                            popUpTo("winch/request") { inclusive = true }
                        }
                    },
                    onPickPickup = { navController.navigate("winch/location/pickup") },
                    onPickDropoff = { navController.navigate("winch/location/dropoff") },
                    viewModel = winchViewModel,
                )
            }
            composable("winch/location/pickup") { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry("winch/request") }
                val winchViewModel = hiltViewModel<WinchRequestViewModel>(parentEntry)
                val state by winchViewModel.state.collectAsStateWithLifecycle()
                LocationPickerScreen(
                    initialPoint = state.pickupPoint,
                    onPointSelected = { winchViewModel.onPickupSelected(it); navController.popBackStack() },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("winch/location/dropoff") { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry("winch/request") }
                val winchViewModel = hiltViewModel<WinchRequestViewModel>(parentEntry)
                val state by winchViewModel.state.collectAsStateWithLifecycle()
                LocationPickerScreen(
                    initialPoint = state.dropoffPoint,
                    onPointSelected = { winchViewModel.onDropoffSelected(it); navController.popBackStack() },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("winch/{requestId}/tracking") { backStackEntry ->
                val requestId = checkNotNull(backStackEntry.arguments?.getString("requestId"))
                WinchTrackingScreen(
                    onBack = {
                        navController.popBackStack()
                        if (pendingTrackingWinchRequestId != null) onWinchTrackingDismissed()
                    },
                    onOpenReceipt = { navController.navigate("winch/$requestId/receipt") },
                )
            }
            composable("winch/{requestId}/receipt") {
                TripReceiptScreen(onDone = { navController.popBackStack() })
            }
        }
    }

    if (offersState.offer != null) {
        val offer = offersState.offer!!
        WinchOfferDialog(
            driverName = offer.bid.driverName ?: stringResource(R.string.driver),
            offerAmount = offer.bid.amount,
            pickupLabel = offer.request.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
            dropoffLabel = offer.request.dropoffLocation?.point?.addressLabel ?: stringResource(R.string.dropoff),
            vehiclePlate = offer.bid.driverVehiclePlate,
            driverRating = offer.bid.driverRating,
            completedShipments = offer.bid.driverCompletedShipments,
            errorMessage = if (offersState.actionFailed) stringResource(R.string.winch_action_failed) else null,
            isMutating = offersState.isMutating,
            dismissible = false,
            onAccept = { offersViewModel.accept(offer.request.id, offer.bid.id) },
            onReject = { offersViewModel.reject(offer.request.id, offer.bid.id) },
            onDismissRequest = {},
        )
    } else {
        cargoOffersState.offer?.let { offer ->
            CargoOfferDialog(
                driverName = offer.bid.driverName ?: stringResource(R.string.driver),
                driverRating = offer.bid.driverRating,
                completedShipments = offer.bid.driverCompletedShipments,
                badgeTier = offer.bid.driverBadgeTier,
                offerAmount = offer.bid.amount,
                pickupLabel = offer.shipment.pickupLocation.point.addressLabel ?: stringResource(R.string.pickup),
                dropoffLabel = offer.shipment.dropoffLocation.point.addressLabel ?: stringResource(R.string.dropoff),
                vehiclePlate = offer.bid.driverVehiclePlate,
                errorMessage = if (cargoOffersState.actionFailed) stringResource(R.string.error_accept_offer) else null,
                isMutating = cargoOffersState.isMutating,
                dismissible = false,
                onAccept = { cargoOffersViewModel.accept(offer.shipment.id, offer.bid.id) },
                onReject = { cargoOffersViewModel.reject(offer.bid.id) },
                onDismissRequest = {},
            )
        }
    }
}
