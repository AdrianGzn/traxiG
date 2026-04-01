package com.adriwebicu.deliverygirls.features.panic.data.repository

import com.adriwebicu.deliverygirls.core.firebase.FirebaseRealtimeManager
import com.adriwebicu.deliverygirls.features.panic.domain.repository.PanicRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PanicRepositoryImpl @Inject constructor(
    private val realtimeManager: FirebaseRealtimeManager
) : PanicRepository {

    override fun getPanics(): Flow<List<FirebaseRealtimeManager.PanicData>> {
        return realtimeManager.listenPanics()
    }

    override fun getPendingPanics(): Flow<List<FirebaseRealtimeManager.PanicData>> {
        return realtimeManager.listenPendingPanics()
    }

    override suspend fun createPanic(panic: FirebaseRealtimeManager.PanicData) {
        realtimeManager.createPanic(panic)
    }

    override suspend fun resolvePanic(panicId: Int) {
        realtimeManager.resolvePanic(panicId)
    }
}