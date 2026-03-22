package com.adriwebicu.deliverygirls.features.panic.domain.entities

data class PanicAlert(
    val id: Int,
    val date: String,
    val status: String,
    val driverId: Int,
    val driverLatitude: Double,
    val driverLongitude: Double,
    val driverEmail: String?,
    val driverPhone: String?,
    val driverName: String?,
    val passengerId: Int,
    val passengerLatitude: Double,
    val passengerLongitude: Double,
    val passengerEmail: String?,
    val passengerPhone: String?,
    val passengerName: String?,
    val tripId: Int? = null
)

data class PanicStatusUpdate(
    val status: String
)