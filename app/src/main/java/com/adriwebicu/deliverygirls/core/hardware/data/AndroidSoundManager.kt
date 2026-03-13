package com.adriwebicu.deliverygirls.core.hardware.data

import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.media.MediaPlayer
import com.adriwebicu.deliverygirls.core.hardware.domain.SoundManager
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject

class AndroidSoundManager @Inject constructor(
    @ApplicationContext private val context: Context
) : SoundManager {

    private var mediaPlayer: MediaPlayer? = null

    override fun playAlertSound() {
        try {
            stopSound()

            val alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, alertUri)
                isLooping = false
                prepare()
                start()
                Timber.d("AndroidSoundManager - Notification sound playing")
            }

            mediaPlayer?.setOnCompletionListener {
                Timber.d("AndroidSoundManager - Sound completed")
                stopSound()
            }

        } catch (e: Exception) {
            Timber.e(e, "AndroidSoundManager - Error playing sound")
        }
    }

    override fun stopSound() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
            mediaPlayer = null
            Timber.d("AndroidSoundManager - Sound stopped")
        } catch (e: Exception) {
            Timber.e(e, "AndroidSoundManager - Error stopping sound")
        }
    }
}