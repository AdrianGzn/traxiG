package com.adriwebicu.deliverygirls.core.firebase

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseRealtimeManager @Inject constructor() {

    private val database = FirebaseDatabase.getInstance().reference

    fun listenTrips(): Flow<List<TripData>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val trips = mutableListOf<TripData>()
                snapshot.children.forEach { child ->
                    child.getValue(TripData::class.java)?.let { trip ->
                        trips.add(trip.copy(id = child.key?.toIntOrNull() ?: 0))
                    }
                }
                trySend(trips)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        }

        database.child("trips").addValueEventListener(listener)

        awaitClose {
            database.child("trips").removeEventListener(listener)
        }
    }

    fun listenTripsByDriver(driverId: Int): Flow<List<TripData>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val trips = mutableListOf<TripData>()
                snapshot.children.forEach { child ->
                    child.getValue(TripData::class.java)?.let { trip ->
                        if (trip.driver_id == driverId) {
                            trips.add(trip.copy(id = child.key?.toIntOrNull() ?: 0))
                        }
                    }
                }
                trySend(trips)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        }

        database.child("trips").addValueEventListener(listener)

        awaitClose {
            database.child("trips").removeEventListener(listener)
        }
    }

    fun listenTripsByPassenger(passengerId: Int): Flow<List<TripData>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val trips = mutableListOf<TripData>()
                snapshot.children.forEach { child ->
                    child.getValue(TripData::class.java)?.let { trip ->
                        if (trip.passenger_id == passengerId) {
                            trips.add(trip.copy(id = child.key?.toIntOrNull() ?: 0))
                        }
                    }
                }
                trySend(trips)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        }

        database.child("trips").addValueEventListener(listener)

        awaitClose {
            database.child("trips").removeEventListener(listener)
        }
    }

    fun listenTripById(tripId: Int): Flow<TripData> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val trip = snapshot.getValue(TripData::class.java)?.copy(id = tripId)
                if (trip != null) {
                    trySend(trip)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        }

        database.child("trips").child(tripId.toString()).addValueEventListener(listener)

        awaitClose {
            database.child("trips").child(tripId.toString()).removeEventListener(listener)
        }
    }

    suspend fun createTrip(trip: TripData): Int {
        val newId = (System.currentTimeMillis() % 1000000).toInt()
        val tripWithId = trip.copy(id = newId)
        database.child("trips").child(newId.toString()).setValue(tripWithId).await()
        return newId
    }

    suspend fun updateTripStatus(tripId: Int, status: String) {
        database.child("trips").child(tripId.toString()).child("status").setValue(status).await()

        val timestamp = getCurrentTimestamp()
        when (status) {
            "ACCEPTED" -> database.child("trips").child(tripId.toString()).child("accepted_at").setValue(timestamp).await()
            "IN_PROGRESS" -> database.child("trips").child(tripId.toString()).child("started_at").setValue(timestamp).await()
            "COMPLETED" -> database.child("trips").child(tripId.toString()).child("completed_at").setValue(timestamp).await()
            "CANCELLED" -> database.child("trips").child(tripId.toString()).child("cancelled_at").setValue(timestamp).await()
        }
    }

    suspend fun updateTripDriver(tripId: Int, driverId: Int) {
        database.child("trips").child(tripId.toString()).child("driver_id").setValue(driverId).await()
    }

    suspend fun deleteTrip(tripId: Int) {
        database.child("trips").child(tripId.toString()).removeValue().await()
    }

    fun listenPanics(): Flow<List<PanicData>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val panics = mutableListOf<PanicData>()
                snapshot.children.forEach { child ->
                    child.getValue(PanicData::class.java)?.let { panic ->
                        panics.add(panic.copy(id = child.key?.toIntOrNull() ?: 0))
                    }
                }
                trySend(panics)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        }

        database.child("panics").addValueEventListener(listener)

        awaitClose {
            database.child("panics").removeEventListener(listener)
        }
    }

    fun listenPendingPanics(): Flow<List<PanicData>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val panics = mutableListOf<PanicData>()
                snapshot.children.forEach { child ->
                    child.getValue(PanicData::class.java)?.let { panic ->
                        if (panic.status == "PENDING") {
                            panics.add(panic.copy(id = child.key?.toIntOrNull() ?: 0))
                        }
                    }
                }
                trySend(panics)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        }

        database.child("panics").addValueEventListener(listener)

        awaitClose {
            database.child("panics").removeEventListener(listener)
        }
    }

    suspend fun createPanic(panic: PanicData) {
        val newId = (System.currentTimeMillis() % 1000000).toInt()
        database.child("panics").child(newId.toString()).setValue(panic.copy(id = newId, date = getCurrentTimestamp())).await()
    }

    suspend fun resolvePanic(panicId: Int) {
        database.child("panics").child(panicId.toString()).child("status").setValue("RESOLVED").await()
    }

    private fun getCurrentTimestamp(): String {
        return android.text.format.DateFormat.format("yyyy-MM-dd'T'HH:mm:ss", System.currentTimeMillis()).toString()
    }

    data class TripData(
        val id: Int = 0,
        val passenger_id: Int = 0,
        val driver_id: Int? = null,
        val vehicle_id: Int? = null,
        val pickup_location: String = "",
        val pickup_latitude: Double = 0.0,
        val pickup_longitude: Double = 0.0,
        val dropoff_location: String = "",
        val dropoff_latitude: Double = 0.0,
        val dropoff_longitude: Double = 0.0,
        val status: String = "REQUESTED",
        val fare: Double? = null,
        val distance_km: Double? = null,
        val duration_minutes: Int? = null,
        val notes: String? = null,
        val requested_at: String? = null,
        val accepted_at: String? = null,
        val started_at: String? = null,
        val completed_at: String? = null,
        val cancelled_at: String? = null
    )

    data class PanicData(
        val id: Int = 0,
        val date: String = "",
        val status: String = "PENDING",
        val driver_id: Int = 0,
        val driver_latitude: Double = 0.0,
        val driver_longitude: Double = 0.0,
        val passenger_id: Int = 0,
        val passenger_latitude: Double = 0.0,
        val passenger_longitude: Double = 0.0,
        val trip_id: Int? = null
    )
}