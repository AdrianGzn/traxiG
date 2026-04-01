package com.adriwebicu.deliverygirls.features.auth.domain.usecase

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import javax.inject.Inject

class GetCurrentUserRoleUseCase @Inject constructor(
    private val tokenManager: TokenManager
) {
    operator fun invoke(): String {
        return tokenManager.getRole() ?: ""
    }
}