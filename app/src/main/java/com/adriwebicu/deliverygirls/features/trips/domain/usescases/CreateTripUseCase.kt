package com.adriwebicu.deliverygirls.features.trips.domain.usescases
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class CreateTripUseCase(
    private val repository: TripRepository
) {

    suspend operator fun invoke(): Result<Trip> {
        return try {
            Result.success(repository.createNewTrip())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
