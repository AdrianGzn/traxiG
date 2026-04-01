package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.core.firebase.FirebaseRealtimeManager
import com.adriwebicu.deliverygirls.features.panic.domain.repository.PanicRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePanicAlertsUseCase @Inject constructor(
    private val repository: PanicRepository
) {
    operator fun invoke(): Flow<List<FirebaseRealtimeManager.PanicData>> {
        return repository.getPendingPanics()
    }
}