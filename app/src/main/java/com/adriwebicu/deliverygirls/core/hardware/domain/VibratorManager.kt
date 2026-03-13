package com.adriwebicu.deliverygirls.core.hardware.domain

interface VibratorManager {
    fun vibrate(durationMillis: Long = 500)
    fun vibratePattern(pattern: LongArray)
    fun hasVibrator(): Boolean
}