package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class GetAvailableTripsUseCase(private val repository: TripRepository) {
    suspend operator fun invoke(): Result<List<Trip>> {
        return try {
            Result.success(repository.getTrips()) // viajes disponibles
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
