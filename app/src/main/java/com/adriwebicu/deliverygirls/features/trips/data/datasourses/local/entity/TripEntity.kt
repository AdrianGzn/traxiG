package com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey val id: Int,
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

fun TripEntity.toDomain(): Trip = Trip(
    id = id,
    pickup_location = pickup_location,
    pickup_latitude = pickup_latitude,
    pickup_longitude = pickup_longitude,
    dropoff_location = dropoff_location,
    dropoff_latitude = dropoff_latitude,
    dropoff_longitude = dropoff_longitude,
    notes = notes,
    passenger_id = passenger_id,
    driver_id = driver_id,
    vehicle_id = vehicle_id,
    status = status,
    fare = fare,
    distance_km = distance_km,
    duration_minutes = duration_minutes,
    requested_at = requested_at,
    accepted_at = accepted_at,
    started_at = started_at,
    completed_at = completed_at,
    cancelled_at = cancelled_at
)

fun Trip.toEntity(): TripEntity = TripEntity(
    id = id,
    pickup_location = pickup_location,
    pickup_latitude = pickup_latitude,
    pickup_longitude = pickup_longitude,
    dropoff_location = dropoff_location,
    dropoff_latitude = dropoff_latitude,
    dropoff_longitude = dropoff_longitude,
    notes = notes,
    passenger_id = passenger_id,
    driver_id = driver_id,
    vehicle_id = vehicle_id,
    status = status,
    fare = fare,
    distance_km = distance_km,
    duration_minutes = duration_minutes,
    requested_at = requested_at,
    accepted_at = accepted_at,
    started_at = started_at,
    completed_at = completed_at,
    cancelled_at = cancelled_at
)