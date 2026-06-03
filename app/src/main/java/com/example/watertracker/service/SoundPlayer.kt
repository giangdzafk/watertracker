package com.example.watertracker.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Plays a water reminder sound and optionally vibrates.
 * Reads preferences from [WaterSoundGenerator.PREFS_NAME] SharedPreferences so
 * this can be called safely from a BroadcastReceiver (no Hilt / Room needed).
 */
object SoundPlayer {

    /**
     * Play the sound and/or vibrate according to the saved settings.
     * Safe to call from [android.content.BroadcastReceiver.onReceive]; the
     * MediaPlayer is released automatically on completion.
     */
    fun playReminder(context: Context) {
        val prefs = context.getSharedPreferences(
            WaterSoundGenerator.PREFS_NAME, Context.MODE_PRIVATE
        )
        val soundEnabled = prefs.getBoolean(WaterSoundGenerator.KEY_ENABLED, true)
        val vibEnabled   = prefs.getBoolean(WaterSoundGenerator.KEY_VIBRATE, true)
        val soundName    = prefs.getString(WaterSoundGenerator.KEY_NAME, "Water drop 2")
            ?: "Water drop 2"
        val volume       = prefs.getInt(WaterSoundGenerator.KEY_VOLUME, 80) / 100f

        if (vibEnabled) vibrate(context)
        if (soundEnabled) playSound(context, soundName, volume)
    }

    // ── Sound ─────────────────────────────────────────────────────────

    private fun playSound(context: Context, soundName: String, volume: Float) {
        try {
            val file = WaterSoundGenerator.getCachedSound(context, soundName)
            if (!file.exists()) return

            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(file.absolutePath)
                setVolume(volume, volume)
                setOnCompletionListener { release() }
                prepare()
                start()
            }
        } catch (_: Exception) {
            // Silent fallback — the notification itself has already been shown
        }
    }

    // ── Vibration ─────────────────────────────────────────────────────

    private fun vibrate(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
                        as VibratorManager
                mgr.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib.vibrate(
                        VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vib.vibrate(300)
                }
            }
        } catch (_: Exception) { }
    }
}
