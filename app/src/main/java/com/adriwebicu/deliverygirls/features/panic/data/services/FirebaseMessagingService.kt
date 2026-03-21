package com.adriwebicu.deliverygirls.features.panic.data.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.dao.PanicDao
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.entity.PanicEntity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var panicDao: PanicDao

    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        remoteMessage.data.let { data ->
            val message = data["message"] ?: "Alerta de pánico recibida"
            val lat = data["latitude"]?.toDoubleOrNull() ?: 0.0
            val lon = data["longitude"]?.toDoubleOrNull() ?: 0.0

            val newPanic = PanicEntity(
                message = message,
                latitude = lat,
                longitude = lon,
                timestamp = System.currentTimeMillis()
            )

            CoroutineScope(Dispatchers.IO).launch {
                panicDao.insertPanics(listOf(newPanic))
            }

            showLocalNotification(message)
        }
    }

    private fun showLocalNotification(message: String) {
        val channelId = "panic_alerts_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Alertas de Pánico",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("¡EMERGENCIA!")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}