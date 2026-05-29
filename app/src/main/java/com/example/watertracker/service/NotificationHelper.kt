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
     * Recreates the reminder channel so it reflects the user's Sounds & Vibration
     * preferences. On Android O+ a channel's sound/vibration are immutable after
     * creation, so the channel must be deleted and rebuilt to apply changes.
     *
     * @param soundEnabled     play the default notification sound on each reminder
     * @param vibrationEnabled vibrate on each reminder
     */
    fun applyReminderChannel(context: Context, soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Delete the old channel so the new sound/vibration config takes effect.
        nm.deleteNotificationChannel(CHANNEL_ID)

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Water Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders to drink water throughout the day"
            enableVibration(vibrationEnabled)
            setShowBadge(true)
            if (soundEnabled) {
                val uri = android.media.RingtoneManager
                    .getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                val attrs = android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                setSound(uri, attrs)
            } else {
                setSound(null, null)
            }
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
