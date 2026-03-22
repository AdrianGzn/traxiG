package com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "panic_alerts")
data class PanicEntity(
    @PrimaryKey
    val id: Int,
    val date: String,
    val status: String,
    val driverId: Int,
    val driverName: String,
    val driverEmail: String,
    val driverPhone: String,
    val driverLatitude: Double,
    val driverLongitude: Double,
    val passengerId: Int,
    val passengerName: String,
    val passengerEmail: String,
    val passengerPhone: String,
    val passengerLatitude: Double,
    val passengerLongitude: Double,
    val tripId: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)