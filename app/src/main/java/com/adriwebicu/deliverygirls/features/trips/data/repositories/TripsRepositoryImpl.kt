package com.adriwebicu.deliverygirls.features.trips.data.repository

import com.adriwebicu.deliverygirls.core.firebase.FirebaseRealtimeManager
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.dao.TripDao
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity.TripEntity
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity.toDomain
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity.toEntity
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class TripRepositoryImpl @Inject constructor(
    private val realtimeManager: FirebaseRealtimeManager,
    private val tripDao: TripDao
) : TripRepository {

    override fun getAllTrips(): Flow<List<Trip>> {
        return combine(
            tripDao.getAllTrips(),
            realtimeManager.listenTrips()
        ) { localTrips, remoteTrips ->
            if (remoteTrips.isNotEmpty()) {
                remoteTrips.map { it.toDomain() }
            } else {
                localTrips.map { it.toDomain() }
            }
        }
    }

    override fun getTripsByDriver(driverId: Int): Flow<List<Trip>> {
        return combine(
            tripDao.getAllTrips(),
            realtimeManager.listenTripsByDriver(driverId)
        ) { localTrips, remoteTrips ->
            if (remoteTrips.isNotEmpty()) {
                remoteTrips.map { it.toDomain() }
            } else {
                localTrips.filter { it.driver_id == driverId }.map { it.toDomain() }
            }
        }
    }

    override fun getTripsByPassenger(passengerId: Int): Flow<List<Trip>> {
        return combine(
            tripDao.getAllTrips(),
            realtimeManager.listenTripsByPassenger(passengerId)
        ) { localTrips, remoteTrips ->
            if (remoteTrips.isNotEmpty()) {
                remoteTrips.map { it.toDomain() }
            } else {
                localTrips.filter { it.passenger_id == passengerId }.map { it.toDomain() }
            }
        }
    }

    override fun getAvailableTrips(): Flow<List<Trip>> {
        return combine(
            tripDao.getAllTrips(),
            realtimeManager.listenTrips()
        ) { localTrips, remoteTrips ->
            if (remoteTrips.isNotEmpty()) {
                remoteTrips.filter { it.status == "REQUESTED" && it.driver_id == null }
                    .map { it.toDomain() }
            } else {
                localTrips.filter { it.status == "REQUESTED" && it.driver_id == null }
                    .map { it.toDomain() }
            }
        }
    }

    override fun getTripById(tripId: Int): Flow<Trip> {
        return flow {
            val remoteFlow = realtimeManager.listenTripById(tripId)
            remoteFlow.collect { remoteTrip ->
                if (remoteTrip.id != 0) {
                    emit(remoteTrip.toDomain())
                } else {
                    val localTrip = tripDao.getAllTrips().map { trips ->
                        trips.find { it.id == tripId }?.toDomain()
                    }.first()
                    if (localTrip != null) {
                        emit(localTrip)
                    }
                }
            }
        }
    }

    override suspend fun createTrip(trip: Trip): Trip {
        val tripData = trip.toFirebaseData()
        val newId = realtimeManager.createTrip(tripData)
        val createdTrip = trip.copy(id = newId)
        tripDao.insertTrips(listOf(createdTrip.toEntity()))
        return createdTrip
    }

    override suspend fun updateTripStatus(tripId: Int, status: String) {
        realtimeManager.updateTripStatus(tripId, status)
        val localTrips = tripDao.getAllTrips().first()
        val updatedTrip = localTrips.find { it.id == tripId }?.copy(status = status)
        if (updatedTrip != null) {
            tripDao.insertTrips(listOf(updatedTrip))
        }
    }

    override suspend fun acceptTrip(tripId: Int, driverId: Int) {
        realtimeManager.updateTripDriver(tripId, driverId)
        realtimeManager.updateTripStatus(tripId, "ACCEPTED")
        val localTrips = tripDao.getAllTrips().first()
        val updatedTrip = localTrips.find { it.id == tripId }?.copy(
            driver_id = driverId,
            status = "ACCEPTED"
        )
        if (updatedTrip != null) {
            tripDao.insertTrips(listOf(updatedTrip))
        }
    }

    override suspend fun deleteTrip(tripId: Int) {
        realtimeManager.deleteTrip(tripId)
        tripDao.deleteAllTrips()
    }

    suspend fun syncTripsFromRemote() {
        try {
            val remoteTrips = realtimeManager.listenTrips().first()
            if (remoteTrips.isNotEmpty()) {
                tripDao.deleteAllTrips()
                val entities = remoteTrips.map { it.toDomain().toEntity() }
                tripDao.insertTrips(entities)
            }
        } catch (e: Exception) {
        }
    }

    private fun Trip.toFirebaseData(): FirebaseRealtimeManager.TripData {
        return FirebaseRealtimeManager.TripData(
            id = this.id,
            passenger_id = this.passenger_id,
            driver_id = this.driver_id,
            vehicle_id = this.vehicle_id,
            pickup_location = this.pickup_location,
            pickup_latitude = this.pickup_latitude,
            pickup_longitude = this.pickup_longitude,
            dropoff_location = this.dropoff_location,
            dropoff_latitude = this.dropoff_latitude,
            dropoff_longitude = this.dropoff_longitude,
            status = this.status,
            fare = this.fare,
            distance_km = this.distance_km,
            duration_minutes = this.duration_minutes,
            notes = this.notes,
            requested_at = this.requested_at,
            accepted_at = this.accepted_at,
            started_at = this.started_at,
            completed_at = this.completed_at,
            cancelled_at = this.cancelled_at
        )
    }

    private fun FirebaseRealtimeManager.TripData.toDomain(): Trip {
        return Trip(
            id = this.id,
            pickup_location = this.pickup_location,
            pickup_latitude = this.pickup_latitude,
            pickup_longitude = this.pickup_longitude,
            dropoff_location = this.dropoff_location,
            dropoff_latitude = this.dropoff_latitude,
            dropoff_longitude = this.dropoff_longitude,
            notes = this.notes,
            passenger_id = this.passenger_id,
            driver_id = this.driver_id,
            vehicle_id = this.vehicle_id,
            status = this.status,
            fare = this.fare,
            distance_km = this.distance_km,
            duration_minutes = this.duration_minutes,
            requested_at = this.requested_at ?: getCurrentTimestamp(),
            accepted_at = this.accepted_at,
            started_at = this.started_at,
            completed_at = this.completed_at,
            cancelled_at = this.cancelled_at
        )
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
    }
}