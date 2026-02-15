package com.adriwebicu.deliverygirls.core.di

import android.content.Context
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.network.AuthApi
import com.adriwebicu.deliverygirls.core.network.AuthInterceptor
import com.adriwebicu.deliverygirls.core.network.TripsApi
import com.adriwebicu.deliverygirls.core.network.UsersApi
import com.adriwebicu.deliverygirls.features.trips.data.repositories.TripsRepositoryImpl
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository
import com.adriwebicu.deliverygirls.features.users.data.repositories.UserRepositoryImpl
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {

    val tokenManager = TokenManager(context)

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://adri-web.icu/api/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // APIs
    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    val tripsApi: TripsApi by lazy {
        retrofit.create(TripsApi::class.java)
    }

    val usersApi: UsersApi by lazy {
        retrofit.create(UsersApi::class.java)
    }

    // Repositories
    val tripRepository: TripRepository by lazy {
        TripsRepositoryImpl(tripsApi)
    }

    val userRepository: UserRepository by lazy {
        UserRepositoryImpl(usersApi)
    }
}