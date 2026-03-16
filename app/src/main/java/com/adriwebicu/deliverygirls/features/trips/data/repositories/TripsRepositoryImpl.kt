package com.adriwebicu.deliverygirls.features.trips.data.repositories

import com.adriwebicu.deliverygirls.core.network.TripsApi
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.dao.TripDao
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity.toDomain
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity.toEntity
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.mapper.toDomain
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsDto
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TripsRepositoryImpl @Inject constructor(
    private val api: TripsApi,
    private val dao: TripDao
) : TripRepository {

    override fun getMyTrips(): Flow<List<Trip>> {
        return dao.getMyTrips().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refreshMyTrips() {
        val response = api.getMyTrips()
        val entities = response.map { it.toDomain().toEntity() }
        dao.insertTrips(entities)
    }

    override suspend fun getTrips(): List<Trip> {
        val response = api.getTripsAvailables()
        return response.map { it.toDomain() }
    }

    override suspend fun getTripByID(id: String): Trip {
        return api.getTripByID(id).toDomain()
    }

    override suspend fun createNewTrip(trip: Trip): Trip {
        val dto = TripsDto(
            pickup_location = trip.pickup_location,
            pickup_latitude = trip.pickup_latitude,
            pickup_longitude = trip.pickup_longitude,
            dropoff_location = trip.dropoff_location,
            dropoff_latitude = trip.dropoff_latitude,
            dropoff_longitude = trip.dropoff_longitude,
            notes = trip.notes,
            id = trip.id,
            passenger_id = trip.passenger_id,
            driver_id = trip.driver_id,
            vehicle_id = trip.vehicle_id,
            status = trip.status,
            fare = trip.fare,
            distance_km = trip.distance_km,
            duration_minutes = trip.duration_minutes,
            requested_at = trip.requested_at,
            accepted_at = trip.accepted_at,
            started_at = trip.started_at,
            completed_at = trip.completed_at,
            cancelled_at = trip.cancelled_at
        )
        return api.createTrip(dto).toDomain()
    }

    override suspend fun putTrip(trip: Trip): Trip {
        val dto = TripsDto(
            pickup_location = trip.pickup_location,
            pickup_latitude = trip.pickup_latitude,
            pickup_longitude = trip.pickup_longitude,
            dropoff_location = trip.dropoff_location,
            dropoff_latitude = trip.dropoff_latitude,
            dropoff_longitude = trip.dropoff_longitude,
            notes = trip.notes,
            id = trip.id,
            passenger_id = trip.passenger_id,
            driver_id = trip.driver_id,
            vehicle_id = trip.vehicle_id,
            status = trip.status,
            fare = trip.fare,
            distance_km = trip.distance_km,
            duration_minutes = trip.duration_minutes,
            requested_at = trip.requested_at,
            accepted_at = trip.accepted_at,
            started_at = trip.started_at,
            completed_at = trip.completed_at,
            cancelled_at = trip.cancelled_at
        )
        return api.updateTrip(trip.id.toString(), dto).toDomain()
    }

    override suspend fun deleteTrip(id: String): String {
        return api.deleteTrip(id).result
    }

    override suspend fun takeTrip(id: String): Trip {
        val response = api.takeTrip(id)
        return response.toDomain()
    }

    override suspend fun sendPanicAlert(alert: PanicAlertDto): Result<Unit> {
        return try {
            val response = api.sendPanicAlert(alert.trip_id, alert)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al enviar alerta: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}