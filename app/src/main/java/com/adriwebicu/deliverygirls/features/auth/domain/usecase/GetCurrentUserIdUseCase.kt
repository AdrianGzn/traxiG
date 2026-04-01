package com.adriwebicu.deliverygirls.features.auth.domain.usecase

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.firebase.FirebaseAuthManager
import javax.inject.Inject

class GetCurrentUserIdUseCase @Inject constructor(
    private val firebaseAuthManager: FirebaseAuthManager,
    private val tokenManager: TokenManager
) {
    suspend operator fun invoke(): Int {
        val cachedId = tokenManager.getUserId()
        if (cachedId != null) {
            return cachedId
        }
        return firebaseAuthManager.getCurrentUserId()
    }
}