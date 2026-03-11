package com.adriwebicu.deliverygirls.features.users.di

import com.adriwebicu.deliverygirls.core.network.UsersApi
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
    fun provideUserRepository(api: UsersApi): UserRepository {
        return UserRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideGetCurrentUserUseCase(repository: UserRepository): GetCurrentUserUseCase {
        return GetCurrentUserUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpdateCurrentUserUseCase(repository: UserRepository): UpdateCurrentUserUseCase {
        return UpdateCurrentUserUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideDeactivateCurrentUserUseCase(repository: UserRepository): DeactivateCurrentUserUseCase {
        return DeactivateCurrentUserUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetAllDriversUseCase(repository: UserRepository): GetAllDriversUseCase {
        return GetAllDriversUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetUserByIdUseCase(repository: UserRepository): GetUserByIdUseCase {
        return GetUserByIdUseCase(repository)
    }
}