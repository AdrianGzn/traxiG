package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class UpdateTripStatusUseCase(
    private val repository: TripRepository
) {
    suspend operator fun invoke(tripId: String, status: String): Result<Trip> {
        return try {
            val currentTrip = repository.getTripByID(tripId)
            val updatedTrip = currentTrip.copy(status = status)
            val result = repository.putTrip(updatedTrip)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}