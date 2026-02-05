package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsResponse
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface TripsApi {


    @GET("trips")
    suspend fun getTrips(): TripsResponse


    @POST("trips")
    suspend fun createTrip(
        @Body trip: TripsDto
    ): TripsDto
}
