package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class DeleteTripUseCase(
    private val repository: TripRepository
) {

    suspend operator fun invoke(tripId: String): Result<String> {
        return try {
            val message = repository.deleteTrip(tripId)
            Result.success(message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
