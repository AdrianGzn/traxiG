package com.adriwebicu.deliverygirls.features.panic.di

import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.SseService
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.repositories.PanicRepositoryImpl
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PanicModule {

    @Provides
    @Singleton
    fun provideSseService(panicApi: PanicApi): SseService {
        return SseService(panicApi)
    }

    @Provides
    @Singleton
    fun providePanicRepository(
        panicApi: PanicApi,
        sseService: SseService
    ): PanicRepository {
        return PanicRepositoryImpl(panicApi, sseService)
    }
}