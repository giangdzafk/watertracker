package com.example.watertracker.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fires when an AlarmManager alarm triggers a reminder.
 * Shows the notification, then reschedules the next occurrence.
 */
class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra(EXTRA_LABEL) ?: "Time to drink water! 💧"
        // Show the notification immediately (main thread, instant).
        NotificationHelper.showReminder(context, label)
        // goAsync() extends the receiver's process lifetime so SoundPlayer can
        // generate the WAV and set up MediaPlayer on a background thread without
        // risking a StrictMode violation or premature process termination.
        SoundPlayer.playReminder(context, goAsync())

        val isInterval   = intent.getBooleanExtra(EXTRA_IS_INTERVAL, false)
        val requestCode  = intent.getIntExtra(EXTRA_REQUEST_CODE, -1)

        if (isInterval) {
            // Reschedule next interval tick using the embedded settings
            val intervalMin = intent.getIntExtra(EXTRA_INTERVAL_MINUTES, 120)
            val startTime   = intent.getStringExtra(EXTRA_START_TIME)  ?: "07:00"
            val endTime     = intent.getStringExtra(EXTRA_END_TIME)    ?: "23:00"
            ReminderScheduler.rescheduleInterval(context, intervalMin, startTime, endTime)
        } else {
            // Standard / custom: reschedule same slot for tomorrow
            val hour   = intent.getIntExtra(EXTRA_HOUR,   -1)
            val minute = intent.getIntExtra(EXTRA_MINUTE, -1)
            if (hour >= 0 && requestCode >= 0) {
                ReminderScheduler.rescheduleStandard(context, hour, minute, requestCode)
            }
        }
    }

    companion object {
        const val EXTRA_LABEL            = "extra_label"
        const val EXTRA_IS_INTERVAL      = "extra_is_interval"
        const val EXTRA_REQUEST_CODE     = "extra_request_code"
        const val EXTRA_HOUR             = "extra_hour"
        const val EXTRA_MINUTE           = "extra_minute"
        const val EXTRA_INTERVAL_MINUTES = "extra_interval_minutes"
        const val EXTRA_START_TIME       = "extra_start_time"
        const val EXTRA_END_TIME         = "extra_end_time"
    }
}
