package com.example.watertracker.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/**
 * Receives BOOT_COMPLETED:
 *  1. Enqueues [RescheduleWorker] to reload reminder settings from DB
 *     and re-register all alarms.
 *  2. Restarts [WaterForegroundService] so the progress notification
 *     reappears after the device reboots.
 *
 * BOOT_COMPLETED is an allowed state for starting foreground services
 * on all Android versions, so no exemption checks are needed here.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        WorkManager.getInstance(context)
            .enqueue(OneTimeWorkRequestBuilder<RescheduleWorker>().build())
        WaterForegroundService.start(context)
    }
}
