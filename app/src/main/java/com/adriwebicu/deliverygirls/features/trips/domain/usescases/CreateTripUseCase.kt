package com.adriwebicu.deliverygirls.features.trips.domain.usecase

import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class CreateTripUseCase @Inject constructor(
    private val repository: TripRepository,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase
) {
    suspend operator fun invoke(tripData: CreateTripData): Result<Trip> {
        return try {
            val currentUserId = getCurrentUserIdUseCase()
            val now = getCurrentTimestamp()

            val trip = Trip(
                pickup_location = tripData.pickupLocation,
                pickup_latitude = tripData.pickupLatitude,
                pickup_longitude = tripData.pickupLongitude,
                dropoff_location = tripData.dropoffLocation,
                dropoff_latitude = tripData.dropoffLatitude,
                dropoff_longitude = tripData.dropoffLongitude,
                notes = tripData.notes,
                passenger_id = currentUserId,
                status = "REQUESTED",
                fare = tripData.distance * 100,
                distance_km = tripData.distance,
                duration_minutes = tripData.duration,
                requested_at = now
            )

            val createdTrip = repository.createTrip(trip)
            Result.success(createdTrip)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
    }

    data class CreateTripData(
        val pickupLocation: String,
        val pickupLatitude: Double,
        val pickupLongitude: Double,
        val dropoffLocation: String,
        val dropoffLatitude: Double,
        val dropoffLongitude: Double,
        val notes: String,
        val distance: Double,
        val duration: Int
    )
}