package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class UpdateTripUseCase(
    private val repository: TripRepository
) {

    suspend operator fun invoke(trip: Trip): Result<Trip> {
        return try {
            val updatedTrip = repository.putTrip(trip)
            Result.success(updatedTrip)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
