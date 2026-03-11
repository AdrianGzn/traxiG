package com.adriwebicu.deliverygirls.ui.lazy

sealed class Screen(val route: String) {
    object TripsList : Screen("trips_list")
    object CreateTrip : Screen("create_trip")
    object TripDetail : Screen("trip_detail/{tripId}") {
        fun createRoute(tripId: String) = "trip_detail/$tripId"
    }
    object Login : Screen("login")
    object Panic : Screen("panic")
    object AdminPanic : Screen("adminPanic")
}