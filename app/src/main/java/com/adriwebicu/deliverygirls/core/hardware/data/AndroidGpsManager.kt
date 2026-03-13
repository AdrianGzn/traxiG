package com.adriwebicu.deliverygirls.core.hardware.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.adriwebicu.deliverygirls.core.hardware.domain.GpsManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume

class AndroidGpsManager @Inject constructor(
    @ApplicationContext private val context: Context
) : GpsManager {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    override fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    override suspend fun getCurrentLocation(): Pair<Double, Double>? {
        if (!hasLocationPermission()) {
            Timber.w("AndroidGpsManager - No location permission")
            return null
        }

        return suspendCancellableCoroutine { continuation ->
            val cancellationTokenSource = CancellationTokenSource()

            try {
                try {
                    fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        cancellationTokenSource.token
                    ).addOnSuccessListener { location ->
                        if (location != null) {
                            Timber.d("AndroidGpsManager - Location: ${location.latitude}, ${location.longitude}")
                            if (!continuation.isCompleted) {
                                continuation.resume(Pair(location.latitude, location.longitude))
                            }
                        } else {
                            Timber.w("AndroidGpsManager - Location is null")
                            if (!continuation.isCompleted) {
                                continuation.resume(null)
                            }
                        }
                    }.addOnFailureListener { e ->
                        if (e is SecurityException) {
                            Timber.e(e, "AndroidGpsManager - SecurityException getting current location")
                        } else {
                            Timber.e(e, "AndroidGpsManager - Error getting location")
                        }
                        if (!continuation.isCompleted) {
                            continuation.resume(null)
                        }
                    }
                } catch (e: SecurityException) {
                    Timber.e(e, "AndroidGpsManager - SecurityException in getCurrentLocation call")
                    if (!continuation.isCompleted) {
                        continuation.resume(null)
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "AndroidGpsManager - Unexpected exception")
                if (!continuation.isCompleted) {
                    continuation.resume(null)
                }
            }

            continuation.invokeOnCancellation {
                try {
                    cancellationTokenSource.cancel()
                } catch (e: Exception) {
                    Timber.e(e, "AndroidGpsManager - Error cancelling token")
                }
            }
        }
    }
}