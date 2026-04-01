package com.adriwebicu.deliverygirls.features.trips.domain.models

data class Trip(
    val id: Int = 0,
    val pickup_location: String = "",
    val pickup_latitude: Double = 0.0,
    val pickup_longitude: Double = 0.0,
    val dropoff_location: String = "",
    val dropoff_latitude: Double = 0.0,
    val dropoff_longitude: Double = 0.0,
    val notes: String? = null,
    val passenger_id: Int = 0,
    val driver_id: Int? = null,
    val vehicle_id: Int? = null,
    val status: String = "REQUESTED",
    val fare: Double? = null,
    val distance_km: Double? = null,
    val duration_minutes: Int? = null,
    val requested_at: String = "",
    val accepted_at: String? = null,
    val started_at: String? = null,
    val completed_at: String? = null,
    val cancelled_at: String? = null
)