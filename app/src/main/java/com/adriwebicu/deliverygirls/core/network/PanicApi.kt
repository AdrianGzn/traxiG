package com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.api

import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicResponseDto
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicStatusUpdateDto
import retrofit2.http.*

interface PanicApi {
    @POST("panic/")
    suspend fun createPanicAlert(@Body alert: PanicAlertDto): PanicResponseDto

    @GET("panic/")
    suspend fun getAllPanics(): List<PanicResponseDto>

    @GET("panic/my")
    suspend fun getMyPanics(): List<PanicResponseDto>

    @GET("panic/{panicId}")
    suspend fun getPanicById(@Path("panicId") panicId: Int): PanicResponseDto

    @PUT("panic/{panicId}")
    suspend fun updatePanicStatus(
        @Path("panicId") panicId: Int,
        @Body statusUpdate: PanicStatusUpdateDto
    ): PanicResponseDto

    @GET("panic/sse")
    suspend fun connectToPanicSSE(): retrofit2.Response<okhttp3.ResponseBody>
}