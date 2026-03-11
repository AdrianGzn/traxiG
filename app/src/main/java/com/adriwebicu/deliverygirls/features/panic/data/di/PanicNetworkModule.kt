package com.adriwebicu.deliverygirls.features.panic.data.di

import com.adriwebicu.deliverygirls.core.di.DelivaryServiceRetrofit
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.api.PanicApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PanicNetworkModule {

    @Provides
    @Singleton
    fun providePanicApi(@DelivaryServiceRetrofit retrofit: Retrofit): PanicApi {
        return retrofit.create(PanicApi::class.java)
    }
}