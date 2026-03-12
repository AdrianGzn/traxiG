package com.adriwebicu.deliverygirls.ui.lazy

import androidx.compose.runtime.Composable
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
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModel

@Composable
fun AppNavigation(
    tokenManager: TokenManager,
    navController: NavHostController = rememberNavController()
) {
    val panicViewModel: PanicViewModel = hiltViewModel()
    val tripsViewModel: TripsViewModel = hiltViewModel()

    Sidebar(
        navController = navController,
        tokenManager = tokenManager,
        panicViewModel = panicViewModel,
        onLogout = {
            tokenManager.clearToken()
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        },
        content = {
            NavHost(
                navController = navController,
                startDestination = if (tokenManager.getToken() != null) {
                    val role = tokenManager.getRoleFromToken()
                    if (role == "admin") {
                        Screen.AdminPanic.route
                    } else {
                        Screen.TripsList.route
                    }
                } else {
                    Screen.Login.route
                }
            ) {
                composable(Screen.TripsList.route) {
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
                    arguments = listOf(navArgument("tripId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val tripId = backStackEntry.arguments?.getString("tripId") ?: return@composable
                    val viewModel: TripDetailViewModel = hiltViewModel()
                    TripDetailScreen(
                        viewModel = viewModel,
                        tripId = tripId,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Login.route) {
                    val viewModel: LoginViewModel = hiltViewModel()
                    LoginScreen(
                        viewModel = viewModel,
                        navController = navController
                    )
                }

                composable(Screen.AdminPanic.route) {
                    AdminPanicScreen(viewModel = panicViewModel)
                }
            }
        }
    )
}