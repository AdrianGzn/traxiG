package com.adriwebicu.deliverygirls.core.hardware.data

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.adriwebicu.deliverygirls.core.hardware.domain.VibratorManager as VibratorManagerInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject

class AndroidVibratorManager @Inject constructor(
    @ApplicationContext private val context: Context
) : VibratorManagerInterface {

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun hasVibrator(): Boolean = vibrator.hasVibrator()

    override fun vibrate(durationMillis: Long) {
        if (!hasVibrator()) {
            Timber.w("AndroidVibratorManager - Device has no vibrator")
            return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        durationMillis,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMillis)
            }
            Timber.d("AndroidVibratorManager - Vibrating for ${durationMillis}ms")
        } catch (e: Exception) {
            Timber.e(e, "AndroidVibratorManager - Error vibrating")
        }
    }

    override fun vibratePattern(pattern: LongArray) {
        if (!hasVibrator()) {
            Timber.w("AndroidVibratorManager - Device has no vibrator")
            return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(pattern, -1)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
            Timber.d("AndroidVibratorManager - Vibrating pattern")
        } catch (e: Exception) {
            Timber.e(e, "AndroidVibratorManager - Error vibrating pattern")
        }
    }
}