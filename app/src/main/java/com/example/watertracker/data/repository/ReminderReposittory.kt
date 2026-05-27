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

    /** One-shot suspend lookup — used by ViewModel for mode-switching logic. */
    suspend fun getByType(type: String): Reminder? = reminderDao.getByType(type)

    /**
     * Save [reminder] and return the row as stored in DB (with its real primary-key ID).
     *
     * Root cause that this fixes:
     *   Reminder.id starts at 0 (autoGenerate default).
     *   @Insert(REPLACE) with id=0 always inserts a NEW row; every change creates a
     *   duplicate, and getReminderByType(LIMIT 1) returns the oldest (stale) row.
     *
     * Fix:
     *  1. Look up the existing row for reminder.type.
     *  2. If reminder.id is 0 or is stale (belongs to a different type after mode switch),
     *     reuse the existing row's ID so INSERT becomes a REPLACE (update).
     *  3. Return the row fetched back from DB so the caller always holds the real ID.
     */
    suspend fun saveReminder(reminder: Reminder): Reminder {
        val existingForType = reminderDao.getByType(reminder.type)

        // reminder.id is "valid" only when it actually points to a row of the SAME type
        val idBelongsToThisType = reminder.id != 0 && existingForType?.id == reminder.id

        val toSave = when {
            idBelongsToThisType  -> reminder                          // normal update
            existingForType != null -> reminder.copy(id = existingForType.id) // reuse existing id
            else                 -> reminder.copy(id = 0)             // first insert for this type
        }

        if (toSave.isEnabled) {
            reminderDao.disableOtherTypes(toSave.type)
        }
        reminderDao.insertOrUpdate(toSave)

        // Return with real ID (especially important for the first-ever insert)
        return reminderDao.getByType(toSave.type) ?: toSave
    }

    suspend fun setEnabled(type: String, enabled: Boolean) {
        if (enabled) reminderDao.disableOtherTypes(type)
        reminderDao.setEnabled(type, enabled)
    }

    suspend fun getEnabledReminders(): List<Reminder> =
        reminderDao.getEnabledReminders()

    /** Live Flow of the currently enabled reminder (null if none). */
    fun getAnyEnabledReminderFlow(): Flow<Reminder?> =
        reminderDao.getAnyEnabledReminder()
}
