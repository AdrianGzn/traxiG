package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import javax.inject.Inject

class GetAllPanicsUseCase @Inject constructor(
    private val repository: PanicRepository
) {
    suspend operator fun invoke(): Result<List<PanicAlert>> {
        return repository.getAllPanics()
    }
}