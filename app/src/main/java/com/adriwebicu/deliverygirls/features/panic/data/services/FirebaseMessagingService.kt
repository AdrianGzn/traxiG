package com.adriwebicu.deliverygirls.features.panic.data.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.adriwebicu.deliverygirls.core.network.FcmApi
import com.adriwebicu.deliverygirls.core.network.FcmTokenRequest
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.dao.PanicDao
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.entity.PanicEntity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var panicDao: PanicDao

    @Inject
    lateinit var fcmApi: FcmApi  // Inyecta el API en lugar de usar RetrofitClient directamente

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Timber.d("Firebase new token: $token")
        sendTokenToServer(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Timber.d("Firebase message received: ${remoteMessage.data}")

        remoteMessage.data.let { data ->
            val type = data["type"] ?: ""

            when (type) {
                "panic_alert" -> handlePanicAlert(data)
                "trip_status_update" -> handleTripStatusUpdate(data)
                else -> handleNotification(remoteMessage)
            }
        }

        remoteMessage.notification?.let { notification ->
            showLocalNotification(
                title = notification.title ?: "TaxiGirls",
                message = notification.body ?: "Tienes una nueva notificación"
            )
        }
    }

    private fun handlePanicAlert(data: Map<String, String>) {
        try {
            val panicId = data["panic_id"]?.toIntOrNull() ?: 0
            val driverName = data["driver_name"] ?: "Conductora"
            val passengerName = data["passenger_name"] ?: "Pasajera"
            val driverLat = data["driver_latitude"]?.toDoubleOrNull() ?: 0.0
            val driverLng = data["driver_longitude"]?.toDoubleOrNull() ?: 0.0
            val passengerLat = data["passenger_latitude"]?.toDoubleOrNull() ?: 0.0
            val passengerLng = data["passenger_longitude"]?.toDoubleOrNull() ?: 0.0
            val tripId = data["trip_id"]?.toIntOrNull()

            val panicEntity = PanicEntity(
                id = panicId,
                date = System.currentTimeMillis().toString(),
                status = "pendiente",
                driverId = 0,
                driverName = driverName,
                driverEmail = "",
                driverPhone = "",
                driverLatitude = driverLat,
                driverLongitude = driverLng,
                passengerId = 0,
                passengerName = passengerName,
                passengerEmail = "",
                passengerPhone = "",
                passengerLatitude = passengerLat,
                passengerLongitude = passengerLng,
                tripId = tripId,
                timestamp = System.currentTimeMillis()
            )

            CoroutineScope(Dispatchers.IO).launch {
                panicDao.insertPanic(panicEntity)
                Timber.d("Panic alert saved: ID=${panicEntity.id}")
            }

            showLocalNotification(
                title = "🚨 ALERTA DE PÁNICO",
                message = "¡$passengerName ha activado una alerta de emergencia!"
            )

        } catch (e: Exception) {
            Timber.e(e, "Error handling panic alert")
        }
    }

    private fun handleTripStatusUpdate(data: Map<String, String>) {
        val tripId = data["trip_id"] ?: ""
        val newStatus = data["new_status"] ?: ""

        val message = when (newStatus) {
            "accepted" -> "Tu viaje ha sido aceptado"
            "in_progress" -> "Tu viaje ha comenzado"
            "completed" -> "Tu viaje ha finalizado"
            "cancelled" -> "Tu viaje ha sido cancelado"
            else -> "Estado del viaje actualizado"
        }

        showLocalNotification(
            title = "🚖 Actualización de Viaje",
            message = "$message (ID: $tripId)"
        )
    }

    private fun handleNotification(remoteMessage: RemoteMessage) {
        remoteMessage.notification?.let { notification ->
            showLocalNotification(
                title = notification.title ?: "TaxiGirls",
                message = notification.body ?: "Tienes una nueva notificación"
            )
        }
    }

    private fun showLocalNotification(title: String, message: String) {
        val channelId = "taxigirls_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "TaxiGirls Notificaciones",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "Notificaciones de la aplicación TaxiGirls"
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun sendTokenToServer(token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                val authToken = sharedPref.getString("auth_token", null)

                if (authToken != null) {
                    // Usa fcmApi inyectado en lugar de RetrofitClient.instance
                    val response = fcmApi.registerFcmToken(
                        "Bearer $authToken",
                        FcmTokenRequest(token)
                    )
                    if (response.isSuccessful) {
                        Timber.d("✅ FCM token registrado en servidor")
                    } else {
                        Timber.e("❌ Error registrando token: ${response.code()}")
                    }
                } else {
                    Timber.d("⚠️ Usuario no autenticado, token guardado localmente")
                    sharedPref.edit().putString("fcm_token", token).apply()
                }
            } catch (e: Exception) {
                Timber.e(e, "❌ Error registrando token FCM")
            }
        }
    }
}