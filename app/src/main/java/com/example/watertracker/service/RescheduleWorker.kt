package com.example.watertracker.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.watertracker.data.repository.ReminderRepository
import com.example.watertracker.ui.reminder.StandardTime
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Re-registers all AlarmManager alarms after device reboot.
 * Injected by Hilt so it can access [ReminderRepository].
 */
@HiltWorker
class RescheduleWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val reminderRepository: ReminderRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val reminders = reminderRepository.getEnabledReminders()
        for (reminder in reminders) {
            val standardTimes = StandardTime.listFromJson(reminder.timesJson)
            ReminderScheduler.schedule(applicationContext, reminder, standardTimes)
        }
        return Result.success()
    }
}
