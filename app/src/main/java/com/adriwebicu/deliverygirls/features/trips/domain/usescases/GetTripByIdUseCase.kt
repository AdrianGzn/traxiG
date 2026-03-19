package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import android.util.Log
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class GetTripByIdUseCase(
    private val repository: TripRepository
) {

    suspend operator fun invoke(tripId: String): Result<Trip> {
        return try {
            Log.d("GetTripByIdUseCase", "Buscando viaje con ID: $tripId")
            val trip = repository.getTripByID(tripId)
            Log.d("GetTripByIdUseCase", "Viaje encontrado: ${trip.id}")
            Result.success(trip)
        } catch (e: Exception) {
            Log.e("GetTripByIdUseCase", "Error al obtener viaje ID: $tripId", e)
            Result.failure(e)
        }
    }
}