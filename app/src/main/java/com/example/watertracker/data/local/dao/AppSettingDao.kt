package com.example.watertracker.data.local.dao

import androidx.room.*
import androidx.room.Dao
import com.example.watertracker.data.local.entity.AppSetting
import kotlinx.coroutines.flow.Flow


@Dao
interface AppSettingDao {
    @Query("SELECT * FROM app_setting WHERE id = 1")
    fun getAppSetting(): Flow<AppSetting?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(appSetting: AppSetting)

    @Query("UPDATE app_setting SET is_onboarding_done = 1 WHERE id = 1")
    suspend fun markOnboardingDone()

    @Query("UPDATE app_setting SET is_notification_granted = :granted WHERE id = 1")
    suspend fun updateNotificationGranted(granted: Boolean)

    @Query("UPDATE app_setting SET language = :lang WHERE id = 1")
    suspend fun updateLanguage(lang: String)

    @Query("UPDATE app_setting SET volume_unit = :unit WHERE id = 1")
    suspend fun updateVolumeUnit(unit: String)
}