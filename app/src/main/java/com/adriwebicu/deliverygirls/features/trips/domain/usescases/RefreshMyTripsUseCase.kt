package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class RefreshMyTripsUseCase(
    private val repository: TripRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return try {
            repository.refreshMyTrips()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}