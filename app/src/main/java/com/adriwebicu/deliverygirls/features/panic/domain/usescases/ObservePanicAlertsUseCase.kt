package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePanicAlertsUseCase @Inject constructor(
    private val repository: PanicRepository
) {
    operator fun invoke(): Flow<PanicAlert> {
        return repository.observePanicAlerts()
    }
}