package com.adriwebicu.deliverygirls.features.trips.domain.usecase

import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import javax.inject.Inject

class DeleteTripUseCase @Inject constructor(
    private val repository: TripRepository
) {
    suspend operator fun invoke(tripId: Int): Result<Unit> {
        return try {
            repository.deleteTrip(tripId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}