package com.example.watertracker.service

import android.content.BroadcastReceiver
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager


object SoundPlayer {

    fun playReminder(context: Context, pending: BroadcastReceiver.PendingResult) {
        val prefs       = context.getSharedPreferences(
            WaterSoundGenerator.PREFS_NAME, Context.MODE_PRIVATE
        )
        val soundEnabled = prefs.getBoolean(WaterSoundGenerator.KEY_ENABLED, true)
        val vibEnabled   = prefs.getBoolean(WaterSoundGenerator.KEY_VIBRATE, true)
        val soundName    = prefs.getString(WaterSoundGenerator.KEY_NAME, "Water drop 2")
            ?: "Water drop 2"
        val volume       = prefs.getInt(WaterSoundGenerator.KEY_VOLUME, 80) / 100f

        Thread {
            try {
                if (vibEnabled)   vibrate(context)
                if (soundEnabled) playSound(context, soundName, volume)
            } finally {
                // Signal Android that the receiver has finished its async work.
                pending.finish()
            }
        }.start()
    }

    // ── Sound ─────────────────────────────────────────────────────────

    private fun playSound(context: Context, soundName: String, volume: Float) {
        try {
            val file = WaterSoundGenerator.getCachedSound(context, soundName)
            if (!file.exists()) return

            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            mp.setDataSource(file.absolutePath)
            mp.setVolume(volume, volume)
            mp.setOnCompletionListener { it.release() }
            mp.prepare()   // synchronous; safe on background thread
            mp.start()
        } catch (e: Exception) {
            // Silent fallback — the notification has already been shown
        }
    }

    // ── Vibration ─────────────────────────────────────────────────────

    private fun vibrate(context: Context) {
        try {
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE)
            } else null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
                        as? VibratorManager
                mgr?.defaultVibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (effect != null) {
                    vib?.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vib?.vibrate(300)
                }
            }
        } catch (e: Exception) {
            // Vibration is best-effort
        }
    }
}
