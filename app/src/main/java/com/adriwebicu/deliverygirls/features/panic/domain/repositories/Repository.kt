package com.adriwebicu.deliverygirls.features.panic.domain.repository

import com.adriwebicu.deliverygirls.core.firebase.FirebaseRealtimeManager
import kotlinx.coroutines.flow.Flow

interface PanicRepository {
    fun getPanics(): Flow<List<FirebaseRealtimeManager.PanicData>>
    fun getPendingPanics(): Flow<List<FirebaseRealtimeManager.PanicData>>
    suspend fun createPanic(panic: FirebaseRealtimeManager.PanicData)
    suspend fun resolvePanic(panicId: Int)
}