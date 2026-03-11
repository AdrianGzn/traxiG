package com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model

data class PanicAlertDto(
    val trip_id: Int,
    val passenger_id: Int,
    val driver_id: Int?,
    val latitude: Double,
    val longitude: Double,
    val timestamp: String
)
