package com.adriwebicu.deliverygirls.features.panic.di

import com.adriwebicu.deliverygirls.features.panic.data.repository.PanicRepositoryImpl
import com.adriwebicu.deliverygirls.features.panic.domain.repository.PanicRepository
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PanicModule {

    @Provides
    @Singleton
    fun providePanicRepository(repository: PanicRepositoryImpl): PanicRepository {
        return repository
    }

    @Provides
    @Singleton
    fun provideCreatePanicAlertUseCase(useCase: CreatePanicAlertUseCase): CreatePanicAlertUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideGetPanicsUseCase(useCase: GetPanicsUseCase): GetPanicsUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideUpdatePanicStatusUseCase(useCase: UpdatePanicStatusUseCase): UpdatePanicStatusUseCase {
        return useCase
    }

    @Provides
    @Singleton
    fun provideObservePanicAlertsUseCase(useCase: ObservePanicAlertsUseCase): ObservePanicAlertsUseCase {
        return useCase
    }
}