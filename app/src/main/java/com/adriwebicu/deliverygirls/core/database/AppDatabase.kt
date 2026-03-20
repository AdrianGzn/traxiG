package com.adriwebicu.deliverygirls.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

import com.adriwebicu.deliverygirls.features.panic.data.datasources.local.dao.PanicDao
import com.adriwebicu.deliverygirls.features.panic.data.datasources.local.entity.PanicEntity
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.dao.TripDao
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.entity.TripEntity


@Database(
    entities = [TripEntity::class, PanicEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun panicDao(): PanicDao
}