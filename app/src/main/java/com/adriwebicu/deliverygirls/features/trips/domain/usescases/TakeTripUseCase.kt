package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class TakeTripUseCase(private val repository: TripRepository) {
    suspend operator fun invoke(id: String): Result<Trip> {
        return try {
            val trip = repository.takeTrip(id)
            Result.success(trip)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
