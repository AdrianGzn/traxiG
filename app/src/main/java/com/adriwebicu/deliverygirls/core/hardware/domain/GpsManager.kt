package com.adriwebicu.deliverygirls.core.hardware.domain

interface GpsManager {
    suspend fun getCurrentLocation(): Pair<Double, Double>?
    fun hasLocationPermission(): Boolean
}