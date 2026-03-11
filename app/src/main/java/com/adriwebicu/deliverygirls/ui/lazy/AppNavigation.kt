package com.adriwebicu.deliverygirls.ui.lazy

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModelFactory
import com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels.PanicViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.CreateTripScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripDetailScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.*

@Composable
fun AppNavigation(
    loginViewModelFactory: LoginViewModelFactory,
    tripsViewModelFactory: TripsViewModelFactory,
    tripDetailViewModelFactory: TripDetailViewModelFactory,
    createTripViewModelFactory: CreateTripViewModelFactory,
    tokenManager: TokenManager,
    navController: NavHostController = rememberNavController()
) {
    val panicViewModel: PanicViewModel = hiltViewModel()

    Sidebar(
        navController = navController,
        tokenManager = tokenManager,
        panicViewModel = panicViewModel,
        onLogout = {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        },
        content = {
            NavHost(
                navController = navController,
                startDestination = if (tokenManager.getToken() != null) {
                    Screen.TripsList.route
                } else {
                    Screen.Login.route
                }
            ) {
                composable(Screen.TripsList.route) {
                    val viewModel: TripsViewModel = viewModel(factory = tripsViewModelFactory)
                    TripsScreen(
                        viewModel = viewModel,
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
                    CreateTripScreen(
                        factory = createTripViewModelFactory,
                        onBack = { navController.popBackStack() },
                        onTripCreated = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.TripDetail.route,
                    arguments = listOf(navArgument("tripId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val tripId = backStackEntry.arguments?.getString("tripId")
                        ?: return@composable
                    TripDetailScreen(
                        factory = tripDetailViewModelFactory,
                        tripId = tripId,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Login.route) {
                    val loginViewModel: LoginViewModel = viewModel(factory = loginViewModelFactory)
                    LoginScreen(
                        viewModel = loginViewModel,
                        navController = navController
                    )
                }
            }
        }
    )
}