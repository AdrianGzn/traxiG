package com.adriwebicu.deliverygirls.ui.lazy

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.adriwebicu.deliverygirls.features.auth.presentation.ui.screens.LoginScreen
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModel
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.CreateTripScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripDetailScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsScreen
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.*

@Composable
fun AppNavigation(
    loginViewModelFactory: LoginViewModelFactory, // 1. AGREGAR ESTO
    tripsViewModelFactory: TripsViewModelFactory,
    tripDetailViewModelFactory: TripDetailViewModelFactory,
    createTripViewModelFactory: CreateTripViewModelFactory,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        // LISTADO DE VIAJES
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

        // CREAR VIAJE
        composable(Screen.CreateTrip.route) {
            CreateTripScreen(
                factory = createTripViewModelFactory,
                onBack = { navController.popBackStack() },
                onTripCreated = { navController.popBackStack() }
            )
        }

        // DETALLE DE VIAJE
        composable(
            route = Screen.TripDetail.route,
            arguments = listOf(navArgument("tripId") { type = NavType.StringType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: return@composable
            TripDetailScreen(
                factory = tripDetailViewModelFactory,
                tripId = tripId,
                onBack = { navController.popBackStack() },
                onTripUpdated = { navController.popBackStack() },
                onTripDeleted = { navController.popBackStack() }
            )
        }

        // LOGIN
        composable(Screen.Login.route) {
            // 2. USAR EL FACTORY AQUÍ
            val loginViewModel: LoginViewModel = viewModel(factory = loginViewModelFactory)

            LoginScreen(viewModel = loginViewModel, navController)
        }
    }
}