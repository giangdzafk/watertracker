package com.example.watertracker.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.watertracker.MainActivity
import com.example.watertracker.R

object NotificationHelper {

    const val CHANNEL_ID          = "water_reminder"
    const val NOTIF_ID            = 1001
    const val PROGRESS_CHANNEL_ID = "water_progress"

    // ── Channels ──────────────────────────────────────────────────────

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Water Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description     = "Reminders to drink water throughout the day"
                enableVibration(true)
                setShowBadge(true)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    /**
     * Recreates the reminder channel as a **silent / no-vibration** channel.
     *
     * Sound and vibration are now handled entirely by [SoundPlayer] which fires
     * from [ReminderAlarmReceiver]. Keeping the channel silent prevents the OS
     * from playing a duplicate sound on top of the custom water sound.
     *
     * The [soundEnabled] / [vibrationEnabled] parameters are kept for API
     * compatibility but are no longer applied to the channel; they are written
     * to SharedPreferences so [SoundPlayer] can read them directly.
     */
    fun applyReminderChannel(
        context: Context,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ) {
        // Persist settings for SoundPlayer (readable from BroadcastReceiver without Hilt)
        context.getSharedPreferences(
            com.example.watertracker.service.WaterSoundGenerator.PREFS_NAME,
            android.content.Context.MODE_PRIVATE
        ).edit()
            .putBoolean(com.example.watertracker.service.WaterSoundGenerator.KEY_ENABLED, soundEnabled)
            .putBoolean(com.example.watertracker.service.WaterSoundGenerator.KEY_VIBRATE, vibrationEnabled)
            .apply()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Delete and recreate the channel as silent so the OS doesn't play a
        // duplicate sound when the notification is posted.
        nm.deleteNotificationChannel(CHANNEL_ID)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Water Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders to drink water throughout the day"
            enableVibration(false)
            setSound(null, null)
            setShowBadge(true)
        }
        nm.createNotificationChannel(channel)
    }

    /**
     * Silent, low-importance channel for the persistent progress notification.
     * No sound, no vibration, no badge — just a quiet status bar entry.
     */
    fun createProgressChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                PROGRESS_CHANNEL_ID,
                "Water Progress",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description  = "Shows your daily water intake in the status bar"
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    // ── Show notification ─────────────────────────────────────────────

    fun showReminder(context: Context, body: String = "Time to drink water! 💧") {
        if (!areNotificationsEnabled(context)) return

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(
            context, 0, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, notification)
    }

    // ── Permission checks ─────────────────────────────────────────────

    /** True if POST_NOTIFICATIONS is granted (or device is < API 33). */
    fun areNotificationsEnabled(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

    /** True if the app is already exempt from battery optimisation. */
    fun isBatteryOptimizationExempt(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }
}
