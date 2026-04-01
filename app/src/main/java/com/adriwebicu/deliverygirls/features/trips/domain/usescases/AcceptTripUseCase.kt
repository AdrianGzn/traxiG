package com.adriwebicu.deliverygirls.features.trips.domain.usecase

import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import javax.inject.Inject

class AcceptTripUseCase @Inject constructor(
    private val repository: TripRepository,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase
) {
    suspend operator fun invoke(tripId: Int): Result<Unit> {
        return try {
            val currentDriverId = getCurrentUserIdUseCase()
            repository.acceptTrip(tripId, currentDriverId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}