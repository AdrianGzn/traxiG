package com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.dao

import android.util.Log
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity.TripEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Dao
interface TripDao {
    @Query("SELECT * FROM trips")
    fun getAllTrips(): Flow<List<TripEntity>>

    fun getAllTripsWithLogging(): Flow<List<TripEntity>> {
        return getAllTrips().map { entities ->
            Log.d("TripDao", "getAllTrips() devuelve ${entities.size} viajes")
            entities.forEach {
                Log.d("TripDao", "  - ID: ${it.id}, driver_id: ${it.driver_id}")
            }
            entities
        }
    }

    @Query("SELECT * FROM trips WHERE driver_id IS NOT NULL")
    fun getMyTrips(): Flow<List<TripEntity>>

    fun getMyTripsWithLogging(): Flow<List<TripEntity>> {
        return getMyTrips().map { entities ->
            Log.d("TripDao", "getMyTrips() devuelve ${entities.size} viajes")
            entities.forEach {
                Log.d("TripDao", "  - ID: ${it.id}, driver_id: ${it.driver_id}")
            }
            entities
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrips(trips: List<TripEntity>)

    suspend fun insertTripsWithLogging(trips: List<TripEntity>) {
        Log.d("TripDao", "insertTrips: ${trips.size} viajes")
        trips.forEach {
            Log.d("TripDao", "  + ID: ${it.id}, driver_id: ${it.driver_id}")
        }
        insertTrips(trips)
    }

    @Query("DELETE FROM trips")
    suspend fun deleteAllTrips()

    suspend fun deleteAllTripsWithLogging() {
        Log.d("TripDao", "deleteAllTrips()")
        deleteAllTrips()
    }

    @Query("SELECT COUNT(*) FROM trips")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM trips WHERE driver_id IS NOT NULL")
    suspend fun getCountWithDriver(): Int
}