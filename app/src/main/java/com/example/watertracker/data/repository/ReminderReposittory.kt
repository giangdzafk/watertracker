package com.example.watertracker.data.repository

import com.example.watertracker.data.local.dao.ReminderDao
import com.example.watertracker.data.local.entity.Reminder
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ReminderRepository @Inject constructor(
    private val reminderDao: ReminderDao
) {

    fun getReminderByType(type: String): Flow<Reminder?> =
        reminderDao.getReminderByType(type)

    suspend fun saveReminder(reminder: Reminder) {
        // Bật reminder này → tắt tất cả type khác
        if (reminder.isEnabled) {
            reminderDao.disableOtherTypes(reminder.type)
        }
        reminderDao.insertOrUpdate(reminder)
    }

    suspend fun setEnabled(type: String, enabled: Boolean) {
        if (enabled) reminderDao.disableOtherTypes(type)
        reminderDao.setEnabled(type, enabled)
    }

    suspend fun getEnabledReminders(): List<Reminder> =
        reminderDao.getEnabledReminders()
}