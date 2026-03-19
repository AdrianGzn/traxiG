package com.adriwebicu.deliverygirls.features.trips.data.repositories

import android.util.Log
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
import java.io.IOException
import javax.inject.Inject

class TripsRepositoryImpl @Inject constructor(
    private val api: TripsApi,
    private val dao: TripDao
) : TripRepository {

    override fun getMyTrips(): Flow<List<Trip>> {
        return dao.getAllTrips().map { entities ->
            Log.d("TripsRepository", "📖 Leyendo de BD local: ${entities.size} viajes")
            entities.forEach { entity ->
                Log.d("TripsRepository", "   - Viaje ID: ${entity.id}, driver_id: ${entity.driver_id}, estado: ${entity.status}")
            }
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refreshMyTrips() {
        Log.d("TripsRepository", "🌐 Obteniendo datos de la API para refreshMyTrips...")
        val response = api.getMyTrips()
        Log.d("TripsRepository", "✅ API respondió con ${response.size} viajes")

        response.forEachIndexed { index, dto ->
            Log.d("TripsRepository", "   API[$index]: ID=${dto.id}, driver_id=${dto.driver_id}, pickup=${dto.pickup_location}")
        }

        val entities = response.map {
            it.toDomain().toEntity()
        }

        val withDriverCount = entities.count { it.driver_id != null }
        Log.d("TripsRepository", "📊 Viajes con driver_id: $withDriverCount/${entities.size}")

        dao.deleteAllTrips()
        Log.d("TripsRepository", "🗑️ BD local limpiada")

        dao.insertTrips(entities)
        Log.d("TripsRepository", "💾 Guardados ${entities.size} viajes en BD local")

        val verifyCount = dao.getCount()
        Log.d("TripsRepository", "🔍 Verificación: BD contiene $verifyCount viajes totales")
    }

    override suspend fun getTrips(): List<Trip> {
        Log.d("TripsRepository", "🌐 Obteniendo viajes disponibles (getTrips)...")
        return try {
            val response = api.getTripsAvailables()
            Log.d("TripsRepository", "✅ Viajes disponibles: ${response.size}")

            response.forEachIndexed { index, dto ->
                Log.d("TripsRepository", "   📌 Disponible[$index]: ID=${dto.id}, pickup=${dto.pickup_location}, driver_id=${dto.driver_id}")
            }

            response.map { it.toDomain() }
        } catch (e: Exception) {
            Log.e("TripsRepository", "❌ Error al obtener viajes disponibles", e)
            emptyList()
        }
    }

    override suspend fun getTripByID(id: String): Trip {
        Log.d("TripsRepository", "🔍 Buscando viaje ID: $id")
        return try {
            val result = api.getTripByID(id)
            Log.d("TripsRepository", "✅ Viaje encontrado: ID=${result.id}, pickup=${result.pickup_location}")
            result.toDomain()
        } catch (e: Exception) {
            Log.e("TripsRepository", "❌ Error al obtener viaje por ID: $id", e)
            throw e
        }
    }

    override suspend fun createNewTrip(trip: Trip): Trip {
        Log.d("TripsRepository", "➕ Creando viaje...")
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
        val createdTrip = api.createTrip(dto).toDomain()
        refreshMyTrips()
        return createdTrip
    }

    override suspend fun putTrip(trip: Trip): Trip {
        Log.d("TripsRepository", "✏️ Actualizando viaje ${trip.id}")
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
        val updatedTrip = api.updateTrip(trip.id.toString(), dto).toDomain()
        refreshMyTrips()
        return updatedTrip
    }

    override suspend fun deleteTrip(id: String): String {
        Log.d("TripsRepository", "🗑️ Eliminando viaje $id")
        val result = api.deleteTrip(id).result
        refreshMyTrips()
        return result
    }

    override suspend fun takeTrip(id: String): Trip {
        Log.d("TripsRepository", "🎯 Tomando viaje $id")
        val takenTrip = api.takeTrip(id).toDomain()
        refreshMyTrips()
        return takenTrip
    }

    override suspend fun sendPanicAlert(alert: PanicAlertDto): Result<Unit> {
        Log.d("TripsRepository", "🚨 Alerta de pánico para viaje ${alert.trip_id}")
        return try {
            val tripId = alert.trip_id
            Log.d("TripsRepository", "   Enviando alerta a la API con tripId: $tripId")

            val response = api.sendPanicAlert(tripId, alert)

            if (response.isSuccessful) {
                Log.d("TripsRepository", "✅ Alerta enviada correctamente")
                Result.success(Unit)
            } else {
                Log.e("TripsRepository", "❌ Error al enviar alerta: ${response.code()}")
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("TripsRepository", "❌ Excepción al enviar alerta", e)
            Result.failure(e)
        }
    }
}