package com.example.watertracker.data.repository

import com.example.watertracker.data.local.dao.ReminderDao
import com.example.watertracker.data.local.entity.Reminder
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ReminderRepository @Inject constructor(
    private val reminderDao: ReminderDao
) {

    suspend fun getByType(type: String): Reminder? = reminderDao.getByType(type)

    suspend fun saveReminder(reminder: Reminder): Reminder {
        val existingForType = reminderDao.getByType(reminder.type)

        val idBelongsToThisType = reminder.id != 0 && existingForType?.id == reminder.id

        val toSave = when {
            idBelongsToThisType  -> reminder
            existingForType != null -> reminder.copy(id = existingForType.id)
            else                 -> reminder.copy(id = 0)
        }

        if (toSave.isEnabled) {
            reminderDao.disableOtherTypes(toSave.type)
        }
        reminderDao.insertOrUpdate(toSave)

        // Return with real ID (especially important for the first-ever insert)
        return reminderDao.getByType(toSave.type) ?: toSave
    }

    suspend fun getEnabledReminders(): List<Reminder> =
        reminderDao.getEnabledReminders()

    /** Live Flow of the currently enabled reminder (null if none). */
    fun getAnyEnabledReminderFlow(): Flow<Reminder?> =
        reminderDao.getAnyEnabledReminder()
}
