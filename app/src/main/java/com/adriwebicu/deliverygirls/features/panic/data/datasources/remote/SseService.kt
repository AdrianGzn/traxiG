package com.adriwebicu.deliverygirls.features.panic.data.datasources.remote

import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicResponseDto
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicSSEMessage
import com.adriwebicu.deliverygirls.features.panic.data.mappers.toPanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Job
import okhttp3.ResponseBody
import java.io.BufferedReader
import java.io.InputStreamReader

@Singleton
class SseService @Inject constructor(
    private val panicApi: PanicApi
) {
    private var currentCall: retrofit2.Call<ResponseBody>? = null
    private var readJob: Job? = null
    private val eventChannel = Channel<PanicAlert>(Channel.BUFFERED)

    fun connect(): Flow<PanicAlert> {
        Timber.d("SSE Service - 🔵 Connecting to SSE stream")
        Timber.d("SSE Service - 🔵 URL: https://adri-web.icu/api/panic/sse")

        if (currentCall != null) {
            Timber.d("SSE Service - Already connected, cancelling previous connection")
            disconnect()
        }

        currentCall = panicApi.connectToPanicSSE()
        Timber.d("SSE Service - 🔵 Call created: ${currentCall != null}")

        currentCall?.enqueue(object : retrofit2.Callback<ResponseBody> {
            override fun onResponse(
                call: retrofit2.Call<ResponseBody>,
                response: retrofit2.Response<ResponseBody>
            ) {
                Timber.d("SSE Service - onResponse called, isSuccessful: ${response.isSuccessful}")
                Timber.d("SSE Service - Response code: ${response.code()}")

                if (response.isSuccessful) {
                    Timber.d("SSE Service - ✅ SSE CONNECTION ESTABLISHED SUCCESSFULLY")
                    val responseBody = response.body()
                    if (responseBody != null) {
                        Timber.d("SSE Service - Starting to read stream")
                        readJob = CoroutineScope(Dispatchers.IO).launch {
                            readSseStream(responseBody)
                        }
                    } else {
                        Timber.e("SSE Service - Response body is null")
                        eventChannel.close()
                    }
                } else {
                    Timber.e("SSE Service - ❌ Connection failed: ${response.code()} ${response.message()}")
                    response.errorBody()?.let {
                        try {
                            val errorText = it.string()
                            Timber.e("SSE Service - Error body: $errorText")
                        } catch (e: Exception) {
                            Timber.e(e, "SSE Service - Error reading error body")
                        }
                    }
                    eventChannel.close()
                }
            }

            override fun onFailure(call: retrofit2.Call<ResponseBody>, t: Throwable) {
                Timber.e(t, "SSE Service - ❌ Connection failure: ${t.message}")
                eventChannel.close()
            }
        })

        return eventChannel.receiveAsFlow()
    }

    private suspend fun readSseStream(responseBody: ResponseBody) {
        try {
            val reader = BufferedReader(InputStreamReader(responseBody.byteStream()))
            var line: String?
            val eventData = StringBuilder()

            Timber.d("SSE Service - 📡 Starting to read SSE stream")

            while (reader.readLine().also { line = it } != null) {
                when {
                    line?.startsWith("data:") == true -> {
                        val data = line?.substring(5)?.trim()
                        if (!data.isNullOrEmpty()) {
                            eventData.append(data)
                            Timber.d("SSE Service - 📨 Received data chunk: ${data.take(100)}...")
                        }
                    }
                    line.isNullOrEmpty() -> {
                        if (eventData.isNotEmpty()) {
                            try {
                                val jsonData = eventData.toString()
                                Timber.d("SSE Service - 📦 Complete event received: $jsonData")

                                val gson = com.google.gson.Gson()

                                // Primero parsear como SSE Message para ver el tipo
                                val sseMessage = gson.fromJson(jsonData, PanicSSEMessage::class.java)
                                Timber.d("SSE Service - Message type: ${sseMessage.type}")

                                if (sseMessage.type == "panic_alert" && sseMessage.data != null) {
                                    // Extraer los datos del objeto data
                                    val panicData = sseMessage.data
                                    Timber.d("SSE Service - ✅ Processing panic alert")

                                    // Convertir a PanicAlert usando el mapper
                                    val panicAlert = panicData.toPanicAlert()
                                    Timber.d("SSE Service - Alert converted: ID=${panicAlert.id}")

                                    eventChannel.send(panicAlert)
                                } else if (sseMessage.type == "connected") {
                                    Timber.d("SSE Service - ✅ Connection confirmed by server: ${sseMessage.message}")
                                } else {
                                    Timber.d("SSE Service - Received non-panic message type: ${sseMessage.type}")
                                }

                                eventData.clear()
                            } catch (e: Exception) {
                                Timber.e(e, "SSE Service - Error processing event")
                                eventData.clear()
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "SSE Service - Error reading stream")
        } finally {
            responseBody.close()
            disconnect()
        }
    }

    fun disconnect() {
        Timber.d("SSE Service - Disconnecting")
        readJob?.cancel()
        readJob = null

        currentCall?.cancel()
        currentCall = null

        eventChannel.close()
    }
}