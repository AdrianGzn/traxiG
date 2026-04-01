package com.adriwebicu.deliverygirls.features.users.di

import com.adriwebicu.deliverygirls.features.users.data.repositories.UserRepositoryImpl
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository
import com.adriwebicu.deliverygirls.features.users.domain.usecases.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UserModule {

    @Provides
    @Singleton
    fun provideUserRepository(repository: UserRepositoryImpl): UserRepository {
        return repository
    }

    @Provides
    @Singleton
    fun provideGetCurrentUserUseCase(useCase: GetCurrentUserUseCase): GetCurrentUserUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideUpdateCurrentUserUseCase(useCase: UpdateCurrentUserUseCase): UpdateCurrentUserUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideDeactivateCurrentUserUseCase(useCase: DeactivateCurrentUserUseCase): DeactivateCurrentUserUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideGetAllDriversUseCase(useCase: GetAllDriversUseCase): GetAllDriversUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideGetUserByIdUseCase(useCase: GetUserByIdUseCase): GetUserByIdUseCase {
        return useCase
    }
}