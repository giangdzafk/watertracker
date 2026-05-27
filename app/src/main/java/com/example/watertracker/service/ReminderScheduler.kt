package com.example.watertracker.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.watertracker.data.local.entity.Reminder
import com.example.watertracker.ui.reminder.ReminderMode
import com.example.watertracker.ui.reminder.StandardTime
import java.util.Calendar

object ReminderScheduler {

    // ── Request code registry ─────────────────────────────────────────
    // Standard preset slots use codes 100-107; interval uses 200.
    // Custom-added times use codes 300..399 (abs(id.hashCode) % 100 + 300).

    private val PRESET_CODES = mapOf(
        "after_wake_up"    to 100,
        "before_breakfast" to 101,
        "after_breakfast"  to 102,
        "before_lunch"     to 103,
        "after_lunch"      to 104,
        "before_dinner"    to 105,
        "after_dinner"     to 106,
        "before_sleep"     to 107
    )
    private const val INTERVAL_CODE = 200

    // ── Public API ────────────────────────────────────────────────────

    /**
     * Cancel all pending reminder alarms, then reschedule based on [reminder].
     * [standardTimes] is only used in STANDARD / CUSTOM mode.
     */
    fun schedule(context: Context, reminder: Reminder, standardTimes: List<StandardTime>) {
        cancelAll(context)
        if (!reminder.isEnabled) return

        when (ReminderMode.from(reminder.type)) {
            ReminderMode.STANDARD, ReminderMode.CUSTOM -> {
                standardTimes.filter { it.isEnabled }.forEach { time ->
                    val code = codeFor(time.id)
                    setAlarm(context, nextOccurrenceMs(time.hour, time.minute), code,
                        buildStandardIntent(context, time.hour, time.minute, code))
                }
            }
            ReminderMode.INTERVAL -> {
                scheduleIntervalFromReminder(context, reminder)
            }
        }
    }

    /** Called from [ReminderAlarmReceiver] to reschedule a standard slot for tomorrow. */
    fun rescheduleStandard(context: Context, hour: Int, minute: Int, requestCode: Int) {
        val next = nextOccurrenceMs(hour, minute)  // always ≥1 day ahead since we just fired
        setAlarm(context, next, requestCode,
            buildStandardIntent(context, hour, minute, requestCode))
    }

    /** Called from [ReminderAlarmReceiver] to fire the next interval tick. */
    fun rescheduleInterval(
        context: Context,
        intervalMinutes: Int,
        startTime: String,
        endTime: String
    ) {
        val nextMs = computeNextIntervalMs(intervalMinutes, startTime, endTime) ?: return
        setAlarm(context, nextMs, INTERVAL_CODE,
            buildIntervalIntent(context, intervalMinutes, startTime, endTime))
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // Cancel standard slots
        PRESET_CODES.values.forEach { code ->
            alarmManager.cancel(makePendingIntent(context, code))
        }
        // Cancel interval
        alarmManager.cancel(makePendingIntent(context, INTERVAL_CODE))
        // Cancel any custom slots (300-399)
        for (code in 300..399) {
            alarmManager.cancel(makePendingIntent(context, code))
        }
    }

    // ── Private helpers ───────────────────────────────────────────────

    private fun scheduleIntervalFromReminder(context: Context, reminder: Reminder) {
        val nextMs = computeNextIntervalMs(
            reminder.intervalMinutes, reminder.startTime, reminder.endTime
        ) ?: return
        setAlarm(context, nextMs, INTERVAL_CODE,
            buildIntervalIntent(context, reminder.intervalMinutes,
                reminder.startTime, reminder.endTime))
    }

    private fun computeNextIntervalMs(
        intervalMinutes: Int,
        startTime: String,
        endTime: String
    ): Long? {
        val sh = startTime.substringBefore(":").toIntOrNull() ?: 7
        val sm = startTime.substringAfter(":").toIntOrNull()  ?: 0
        val eh = endTime.substringBefore(":").toIntOrNull()   ?: 23
        val em = endTime.substringAfter(":").toIntOrNull()    ?: 0

        val now = System.currentTimeMillis()
        val startMs = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, sh); set(Calendar.MINUTE, sm)
            set(Calendar.SECOND, 0);       set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endMs = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, eh); set(Calendar.MINUTE, em)
            set(Calendar.SECOND, 0);       set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        if (now > endMs) return null  // past today's window
        val next = maxOf(now + intervalMinutes * 60_000L, startMs)
        return if (next <= endMs) next else null
    }

    private fun nextOccurrenceMs(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    @Suppress("DEPRECATION")
    private fun setAlarm(context: Context, triggerMs: Long, code: Int, intent: Intent) {
        val pi = makePendingIntent(context, code, intent)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
                }
            }
            else -> am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
        }
    }

    private fun buildStandardIntent(
        context: Context, hour: Int, minute: Int, code: Int
    ) = Intent(context, ReminderAlarmReceiver::class.java).apply {
        putExtra(ReminderAlarmReceiver.EXTRA_LABEL,        "Time to drink water! 💧")
        putExtra(ReminderAlarmReceiver.EXTRA_IS_INTERVAL,  false)
        putExtra(ReminderAlarmReceiver.EXTRA_REQUEST_CODE, code)
        putExtra(ReminderAlarmReceiver.EXTRA_HOUR,         hour)
        putExtra(ReminderAlarmReceiver.EXTRA_MINUTE,       minute)
    }

    private fun buildIntervalIntent(
        context: Context,
        intervalMinutes: Int,
        startTime: String,
        endTime: String
    ) = Intent(context, ReminderAlarmReceiver::class.java).apply {
        putExtra(ReminderAlarmReceiver.EXTRA_LABEL,            "Time to drink water! 💧")
        putExtra(ReminderAlarmReceiver.EXTRA_IS_INTERVAL,      true)
        putExtra(ReminderAlarmReceiver.EXTRA_REQUEST_CODE,     INTERVAL_CODE)
        putExtra(ReminderAlarmReceiver.EXTRA_INTERVAL_MINUTES, intervalMinutes)
        putExtra(ReminderAlarmReceiver.EXTRA_START_TIME,       startTime)
        putExtra(ReminderAlarmReceiver.EXTRA_END_TIME,         endTime)
    }

    private fun makePendingIntent(
        context: Context, code: Int,
        intent: Intent = Intent(context, ReminderAlarmReceiver::class.java)
    ) = PendingIntent.getBroadcast(
        context, code, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun codeFor(id: String) =
        PRESET_CODES[id] ?: (300 + Math.abs(id.hashCode()) % 100)
}
