package com.adriwebicu.deliverygirls

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.ui.lazy.AppNavigation
import com.adriwebicu.deliverygirls.ui.theme.DeliveryGirlsTheme
import com.google.firebase.messaging.FirebaseMessaging
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkAndRequestPermissions()

        val userRole = tokenManager.getRole()
        subscribeToTopics(userRole)

        setContent {
            DeliveryGirlsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        tokenManager = tokenManager
                    )
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissionsNeeded = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val permissionsToRequest = permissionsNeeded.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                100
            )
        }
    }

    private fun subscribeToTopics(userRole: String?) {
        if (userRole.equals("ADMIN", ignoreCase = true)) {
            FirebaseMessaging.getInstance().subscribeToTopic("admin_alerts")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Timber.d("FCM: Admin suscrito al tema admin_alerts")
                    } else {
                        Timber.e("FCM: Error al suscribir admin al tema admin_alerts")
                    }
                }
        }

        if (userRole.equals("DRIVER", ignoreCase = true)) {
            val driverId = tokenManager.getUserId()
            if (driverId != null) {
                FirebaseMessaging.getInstance().subscribeToTopic("driver_$driverId")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Timber.d("FCM: Driver $driverId suscrito a sus notificaciones")
                        }
                    }
            }
        }

        if (userRole.equals("PASSENGER", ignoreCase = true)) {
            val passengerId = tokenManager.getUserId()
            if (passengerId != null) {
                FirebaseMessaging.getInstance().subscribeToTopic("passenger_$passengerId")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Timber.d("FCM: Passenger $passengerId suscrito a sus notificaciones")
                        }
                    }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            val allGranted = grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (allGranted) {
                Timber.d("Todos los permisos concedidos")
            } else {
                Toast.makeText(this, "Se necesitan permisos de ubicación para las alertas de pánico", Toast.LENGTH_LONG).show()
            }
        }
    }
}