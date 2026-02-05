package com.adriwebicu.deliverygirls.core.di

import android.content.Context
import com.adriwebicu.deliverygirls.core.network.TripsApi
import com.adriwebicu.deliverygirls.features.trips.data.repositories.TripsRepositoryImpl
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class AppContainer(context: Context) {

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://adri-web.icu.app/api/trips/my-trips")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val exerciseApi: TripsApi by lazy {
        retrofit.create(TripsApi::class.java)
    }

    val exerciseRepository: TripRepository by lazy {
        TripsRepositoryImpl(exerciseApi)
    }
}
