package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripDeletetResponse
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsResponse
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TripsApi {


    @GET("trips/my-trips")
    suspend fun getMyTrips(): TripsResponse

    @GET("trips/available")
    suspend fun getTripsAvailables(): TripsResponse

    @GET("trips/my-trips")
    suspend fun getTripsByID(): TripsDto

    @POST("trips")
    suspend fun createTrip(
        @Body trip: TripsDto
    ): TripsDto

    @PUT("trips/{my-trips}")
    suspend fun putTrip(): TripsDto

    @DELETE("trips/{id}")
    suspend fun deleteTrip(@Path("id") id: String): TripDeletetResponse

}
