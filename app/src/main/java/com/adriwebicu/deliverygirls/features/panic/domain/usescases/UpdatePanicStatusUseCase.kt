package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import javax.inject.Inject

class UpdatePanicStatusUseCase @Inject constructor(
    private val repository: PanicRepository
) {
    suspend operator fun invoke(panicId: Int, status: String): Result<PanicAlert> {
        return repository.updatePanicStatus(panicId, status)
    }
}