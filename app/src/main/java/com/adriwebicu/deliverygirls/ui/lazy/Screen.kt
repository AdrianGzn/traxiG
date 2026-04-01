package com.adriwebicu.deliverygirls.ui.lazy

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object TripsList : Screen("trips_list")
    object AvailableTrips : Screen("available_trips")
    object CreateTrip : Screen("create_trip")
    object TripDetail : Screen("trip_detail/{tripId}") {
        fun createRoute(tripId: String) = "trip_detail/$tripId"
    }
    object AdminPanic : Screen("adminPanic")
}