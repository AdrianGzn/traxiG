package com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model

data class TripsResponse(
    val data: List<TripsDto>
)

data class TripsDto(
    val pickup_location: String,
    val pickup_latitude: Int,
    val pickup_longitude: Int,
    val dropoff_location: String,
    val dropoff_latitude: Int,
    val dropoff_longitude: Int,
    val notes: String,
    val id: Int,
    val passenger_id: Int,
    val driver_id: Int,
    val vehicle_id: Int,
    val status: String,
    val fare: Int,
    val distance_km: Int,
    val duration_minutes: Int,
    val requested_at: String,
    val accepted_at: String,
    val started_at: String,
    val completed_at: String,
    val cancelled_at: String
)

data class TripDeletetResponse(
    val result: String
)