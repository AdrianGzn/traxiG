package com.adriwebicu.deliverygirls.core.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

interface FcmApi {
    @POST("fcm/register")
    suspend fun registerFcmToken(
        @Header("Authorization") authorization: String,
        @Body request: FcmTokenRequest
    ): Response<Unit>
}

data class FcmTokenRequest(
    @SerializedName("fcm_token") val fcmToken: String
)