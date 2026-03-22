package com.adriwebicu.deliverygirls.core.di

import com.adriwebicu.deliverygirls.core.network.AuthApi
import com.adriwebicu.deliverygirls.core.network.FcmApi
import com.adriwebicu.deliverygirls.core.network.TripsApi
import com.adriwebicu.deliverygirls.core.network.UsersApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Provides
    @Singleton
    fun provideAuthApi(@DelivaryServiceRetrofit retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTripsApi(@DelivaryServiceRetrofit retrofit: Retrofit): TripsApi {
        return retrofit.create(TripsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUsersApi(@DelivaryServiceRetrofit retrofit: Retrofit): UsersApi {
        return retrofit.create(UsersApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFcmApi(@DelivaryServiceRetrofit retrofit: Retrofit): FcmApi {
        return retrofit.create(FcmApi::class.java)
    }
}