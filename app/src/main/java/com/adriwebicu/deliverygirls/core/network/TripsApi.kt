package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripDeletetResponse
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsResponse
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsDto
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.PanicAlertDto

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.Response

interface TripsApi {

    @GET("trips/my-trips")
    suspend fun getMyTrips(): List<TripsDto>

    @GET("trips/available")
    suspend fun getTripsAvailables(): List<TripsDto>

    @GET("trips/{id}")
    suspend fun getTripByID(@Path("id") id: String): TripsDto

    @POST("trips/")
    suspend fun createTrip(@Body trip: TripsDto): TripsDto

    @POST("trips/{id}/take")
    suspend fun takeTrip(@Path("id") id: String): TripsDto


    @PUT("trips/{id}")
    suspend fun updateTrip(@Path("id") id: String, @Body trip: TripsDto): TripsDto

    @DELETE("trips/{id}")
    suspend fun deleteTrip(@Path("id") id: String): TripDeletetResponse

    @POST("trips/{id}/panic")
    suspend fun sendPanicAlert(
        @Path("id") tripId: Int,
        @Body alert: PanicAlertDto
    ): Response<Unit>


}