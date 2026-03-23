package com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote

import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.model.PanicSSEMessage
import com.adriwebicu.deliverygirls.features.panic.data.mappers.toPanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import timber.log.Timber
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SseService @Inject constructor(
    private val panicApi: PanicApi
) {
    private val gson = Gson()

    fun connect(): Flow<PanicAlert> = callbackFlow {
        Timber.d("SSE Service - Connecting to SSE stream")

        var currentCall: Call<ResponseBody>? = null

        currentCall = panicApi.connectToPanicSSE()

        currentCall.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(
                call: Call<ResponseBody>,
                response: Response<ResponseBody>
            ) {
                Timber.d("SSE Service - onResponse: ${response.code()}")

                if (!response.isSuccessful) {
                    Timber.e("SSE Service -  Connection failed: ${response.code()} ${response.message()}")
                    close(Exception("SSE connection failed: ${response.code()}"))
                    return
                }

                val responseBody = response.body()
                if (responseBody == null) {
                    Timber.e("SSE Service - Response body is null")
                    close(Exception("SSE response body is null"))
                    return
                }

                Timber.d("SSE Service - SSE CONNECTION ESTABLISHED")

                try {
                    val reader = BufferedReader(InputStreamReader(responseBody.byteStream()))
                    val eventData = StringBuilder()

                    Timber.d("SSE Service - 📡 Starting to read SSE stream")

                    while (isActive) {
                        val line = reader.readLine() ?: break

                        when {
                            line.startsWith("data:") -> {
                                val data = line.substring(5).trim()
                                if (data.isNotEmpty()) {
                                    eventData.append(data)
                                    Timber.d("SSE Service -  Data chunk: ${data.take(100)}")
                                }
                            }

                            line.isEmpty() -> {

                                if (eventData.isNotEmpty()) {
                                    val jsonData = eventData.toString()
                                    eventData.clear()

                                    Timber.d("SSE Service -  Complete event: $jsonData")

                                    try {
                                        val sseMessage = gson.fromJson(jsonData, PanicSSEMessage::class.java)
                                        Timber.d("SSE Service - Message type: ${sseMessage.type}")

                                        when (sseMessage.type) {
                                            "panic_alert" -> {
                                                if (sseMessage.data != null) {
                                                    val panicAlert = sseMessage.data.toPanicAlert()
                                                    Timber.d("SSE Service - ✅ Sending alert: ID=${panicAlert.id}")
                                                    trySend(panicAlert)
                                                }
                                            }
                                            "connected" -> {
                                                Timber.d("SSE Service - ✅ Server confirmed connection: ${sseMessage.message}")
                                            }
                                            else -> {
                                                Timber.d("SSE Service - Ignored message type: ${sseMessage.type}")
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Timber.e(e, "SSE Service - Error parsing event")
                                    }
                                }
                            }
                        }
                    }

                    Timber.w("SSE Service - Stream ended (isActive=$isActive)")
                    responseBody.close()
                    close()

                } catch (e: Exception) {
                    Timber.e(e, "SSE Service - Error reading stream")
                    responseBody.close()
                    close(e)
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Timber.e(t, "SSE Service - Connection failure: ${t.message}")
                close(t)
            }
        })

        awaitClose {
            Timber.d("SSE Service -  Flow cancelled, disconnecting")
            currentCall?.cancel()
        }
    }.flowOn(Dispatchers.IO) //Todo el trabajo de red en IO, sin CoroutineScope huérfano
}