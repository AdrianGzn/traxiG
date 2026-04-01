package com.adriwebicu.deliverygirls.features.panic.domain.entities

data class PanicAlert(
    val id: Int,
    val date: String,
    val status: String,
    val driverId: Int,
    val driverLatitude: Double,
    val driverLongitude: Double,
    val driverEmail: String? = null,
    val driverPhone: String? = null,
    val driverName: String? = null,
    val passengerId: Int,
    val passengerLatitude: Double,
    val passengerLongitude: Double,
    val passengerEmail: String? = null,
    val passengerPhone: String? = null,
    val passengerName: String? = null,
    val tripId: Int? = null
)

data class PanicStatusUpdate(
    val status: String
)