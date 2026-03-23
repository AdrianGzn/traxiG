package com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.entity.PanicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PanicDao {
    @Query("SELECT * FROM panic_alerts ORDER BY id DESC")
    fun getAllPanics(): Flow<List<PanicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPanic(panic: PanicEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPanics(panics: List<PanicEntity>)

    @Query("SELECT * FROM panic_alerts WHERE id = :id")
    suspend fun getPanicById(id: Int): PanicEntity?

    @Query("DELETE FROM panic_alerts")
    suspend fun deleteAllPanics()
}
