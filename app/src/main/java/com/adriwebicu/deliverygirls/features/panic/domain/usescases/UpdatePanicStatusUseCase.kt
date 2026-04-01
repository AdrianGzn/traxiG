package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.features.panic.domain.repository.PanicRepository
import javax.inject.Inject

class UpdatePanicStatusUseCase @Inject constructor(
    private val repository: PanicRepository
) {
    suspend operator fun invoke(panicId: Int, status: String): Result<Unit> {
        return try {
            if (status.equals("RESOLVED", ignoreCase = true)) {
                repository.resolvePanic(panicId)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}