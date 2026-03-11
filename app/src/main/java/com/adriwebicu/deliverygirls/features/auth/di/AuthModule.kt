package com.adriwebicu.deliverygirls.features.auth.di

import com.adriwebicu.deliverygirls.core.network.AuthApi
import com.adriwebicu.deliverygirls.features.auth.data.repository.AuthRepositoryImpl
import com.adriwebicu.deliverygirls.features.auth.domain.repository.AuthRepository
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
    fun provideAuthRepository(api: AuthApi): AuthRepository {
        return AuthRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideLoginUseCase(repository: AuthRepository): LoginUseCase {
        return LoginUseCase(repository)
    }
}