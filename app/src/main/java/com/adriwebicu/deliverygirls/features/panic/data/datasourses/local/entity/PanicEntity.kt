package com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "panic_alerts")
data class PanicEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val message: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long
)