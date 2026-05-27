package com.example.watertracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.watertracker.data.local.entity.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(reminder: Reminder)

    // Lấy reminder theo type — mỗi type 1 row
    @Query("SELECT * FROM reminder WHERE type = :type LIMIT 1")
    fun getReminderByType(type: String): Flow<Reminder?>

    // Suspend version — dùng để resolve ID trước khi save
    @Query("SELECT * FROM reminder WHERE type = :type LIMIT 1")
    suspend fun getByType(type: String): Reminder?

    // Lấy tất cả reminder đang bật — WorkManager cần khi reschedule
    @Query("SELECT * FROM reminder WHERE is_enabled = 1")
    suspend fun getEnabledReminders(): List<Reminder>

    // Flow: reminder đang bật (nếu có) — TodayViewModel dùng để hiện trạng thái
    @Query("SELECT * FROM reminder WHERE is_enabled = 1 LIMIT 1")
    fun getAnyEnabledReminder(): Flow<Reminder?>

    @Query("UPDATE reminder SET is_enabled = :enabled WHERE type = :type")
    suspend fun setEnabled(type: String, enabled: Boolean)

    // Tắt tất cả type khác khi bật 1 type (chỉ 1 type active tại 1 thời điểm)
    @Query("UPDATE reminder SET is_enabled = 0 WHERE type != :activeType")
    suspend fun disableOtherTypes(activeType: String)
}