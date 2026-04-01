package com.adriwebicu.deliverygirls.ui.lazy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.components.Sidebar
import com.adriwebicu.deliverygirls.features.auth.presentation.ui.screens.LoginScreen
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModel
import com.adriwebicu.deliverygirls.features.panic.presentation.screens.AdminPanicScreen
import com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels.PanicViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.CreateTripScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripDetailScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.AvailableTripsScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModel
import timber.log.Timber

@Composable
fun AppNavigation(
    tokenManager: TokenManager,
    navController: NavHostController = rememberNavController()
) {
    val panicViewModel: PanicViewModel = hiltViewModel()
    val tripsViewModel: TripsViewModel = hiltViewModel()

    val token = tokenManager.getToken()
    val userRole = tokenManager.getRole()
    val isPassenger = userRole.equals("PASSENGER", ignoreCase = true)
    val isDriver = userRole.equals("DRIVER", ignoreCase = true)
    val isAdmin = userRole.equals("ADMIN", ignoreCase = true)

    var startDestination by remember { mutableStateOf(Screen.Login.route) }

    LaunchedEffect(Unit) {
        Timber.d("AppNavigation - Token: $token, Role: $userRole, isAdmin: $isAdmin, isDriver: $isDriver, isPassenger: $isPassenger")
    }

    LaunchedEffect(isAdmin, isDriver, isPassenger) {
        if (isAdmin) {
            panicViewModel.startObservingFirebase()
            panicViewModel.loadAllPanics()
        }
    }

    LaunchedEffect(token, userRole) {
        startDestination = when {
            token == null -> Screen.Login.route
            isAdmin -> Screen.AdminPanic.route
            isDriver -> Screen.TripsList.route
            isPassenger -> Screen.TripsList.route
            else -> Screen.Login.route
        }
        Timber.d("AppNavigation - Start destination set to: $startDestination")
    }

    Sidebar(
        navController = navController,
        tokenManager = tokenManager,
        panicViewModel = panicViewModel,
        userRole = userRole ?: "",
        onLogout = {
            Timber.d("AppNavigation - Logging out")
            tokenManager.clear()
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        },
        content = {
            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(Screen.Login.route) {
                    Timber.d("AppNavigation - LoginScreen")
                    val viewModel: LoginViewModel = hiltViewModel()
                    LoginScreen(
                        viewModel = viewModel,
                        navController = navController
                    )
                }

                composable(Screen.AdminPanic.route) {
                    Timber.d("AppNavigation - AdminPanicScreen")
                    AdminPanicScreen(viewModel = panicViewModel)
                }

                composable(Screen.TripsList.route) {
                    Timber.d("AppNavigation - TripsScreen")
                    TripsScreen(
                        viewModel = tripsViewModel,
                        onAddTrip = { navController.navigate(Screen.CreateTrip.route) },
                        onEditTrip = { trip ->
                            navController.navigate(Screen.TripDetail.createRoute(trip.id.toString()))
                        },
                        onViewTrip = { trip ->
                            navController.navigate(Screen.TripDetail.createRoute(trip.id.toString()))
                        }
                    )
                }

                composable(Screen.AvailableTrips.route) {
                    Timber.d("AppNavigation - AvailableTripsScreen")
                    AvailableTripsScreen(
                        viewModel = tripsViewModel,
                        onViewTrip = { trip ->
                            navController.navigate(Screen.TripDetail.createRoute(trip.id.toString()))
                        }
                    )
                }

                composable(Screen.CreateTrip.route) {
                    val viewModel: CreateTripViewModel = hiltViewModel()
                    CreateTripScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onTripCreated = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.TripDetail.route,
                    arguments = listOf(navArgument("tripId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val tripId = backStackEntry.arguments?.getInt("tripId") ?: return@composable
                    val viewModel: TripDetailViewModel = hiltViewModel()
                    TripDetailScreen(
                        viewModel = viewModel,
                        tripId = tripId,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    )
}