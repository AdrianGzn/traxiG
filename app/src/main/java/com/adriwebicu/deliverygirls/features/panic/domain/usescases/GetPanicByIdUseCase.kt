package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import javax.inject.Inject

class GetPanicByIdUseCase @Inject constructor(
    private val repository: PanicRepository
) {
    suspend operator fun invoke(panicId: Int): Result<PanicAlert> {
        return repository.getPanicById(panicId)
    }
}