package com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.mapper

import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsDto
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsResponse
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip


fun TripsDto.toDomain(): Trip {
    return Trip(
        pickup_location = pickup_location,
        pickup_latitude = pickup_latitude,
        pickup_longitude = pickup_longitude,
        dropoff_location = dropoff_location,
        dropoff_latitude = dropoff_latitude,
        dropoff_longitude = dropoff_longitude,
        notes = notes,
        id = id,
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
}


fun TripsResponse.toDomain(): List<Trip> {
    return data.map { it.toDomain() }
}
