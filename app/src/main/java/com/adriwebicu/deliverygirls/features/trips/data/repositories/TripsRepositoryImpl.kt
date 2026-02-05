package com.adriwebicu.deliverygirls.features.trips.data.repositories

import com.adriwebicu.deliverygirls.core.network.TripsApi
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.mapper.toDomain
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsDto
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class TripsRepositoryImpl(
    private val api: TripsApi
) : TripRepository {

    override suspend fun getTrips(): List<Trip> {
        return api.getTrips().toDomain()
    }

    override suspend fun createNewTrip(): Trip {
        val dto = TripsDto(
            exerciseId = "0",
            name = "Nuevo viaje",
            gifUrl = "",
            targetMuscles = emptyList(),
            instructions = listOf("Viaje creado desde la app")
        )

        return api.createTrip(dto).toDomain()
    }
}
