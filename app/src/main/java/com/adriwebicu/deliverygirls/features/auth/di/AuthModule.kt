package com.adriwebicu.deliverygirls.features.auth.di

import com.adriwebicu.deliverygirls.features.auth.data.repository.AuthRepositoryImpl
import com.adriwebicu.deliverygirls.features.auth.domain.repository.AuthRepository
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserIdUseCase
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserRoleUseCase
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.LoginUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideAuthRepository(repository: AuthRepositoryImpl): AuthRepository {
        return repository
    }

    @Provides
    @Singleton
    fun provideLoginUseCase(repository: AuthRepository): LoginUseCase {
        return LoginUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetCurrentUserIdUseCase(useCase: GetCurrentUserIdUseCase): GetCurrentUserIdUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideGetCurrentUserRoleUseCase(useCase: GetCurrentUserRoleUseCase): GetCurrentUserRoleUseCase {
        return useCase
    }
}