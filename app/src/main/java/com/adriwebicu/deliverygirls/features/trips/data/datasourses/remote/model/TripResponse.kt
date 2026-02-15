package com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model

data class TripsResponse(
    val data: List<TripsDto>
)

data class TripsDto(
    val id: Int,
    val pickup_location: String,
    val pickup_latitude: Double,
    val pickup_longitude: Double,
    val dropoff_location: String,
    val dropoff_latitude: Double,
    val dropoff_longitude: Double,
    val notes: String?,
    val passenger_id: Int,
    val driver_id: Int?,
    val vehicle_id: Int?,
    val status: String,
    val fare: Double?,
    val distance_km: Double?,
    val duration_minutes: Int?,
    val requested_at: String,
    val accepted_at: String?,
    val started_at: String?,
    val completed_at: String?,
    val cancelled_at: String?
)

data class TripDeletetResponse(
    val result: String
)