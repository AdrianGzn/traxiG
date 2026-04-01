package com.adriwebicu.deliverygirls.features.trips.domain.usecase

import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserRoleUseCase
import javax.inject.Inject

class GetCurrentUserRoleUseCase @Inject constructor(
    private val getRoleUseCase: GetCurrentUserRoleUseCase
) {
    operator fun invoke(): String {
        return getRoleUseCase()
    }
}