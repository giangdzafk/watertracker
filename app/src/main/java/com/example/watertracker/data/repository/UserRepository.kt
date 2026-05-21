package com.example.watertracker.data.repository

import com.example.watertracker.data.local.dao.AppSettingDao
import com.example.watertracker.data.local.dao.UserProfileDao
import com.example.watertracker.data.local.entity.AppSetting
import com.example.watertracker.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val appSettingDao: AppSettingDao
) {


    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()

    suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdate(profile)
    }

    suspend fun updateCustomGoal(goalMl: Int?) {
        userProfileDao.updateCustomGoalMl(goalMl)
    }

    // Trả về goal đang active: custom nếu có, không thì dùng calculated
    suspend fun getActiveGoalMl(): Int {
        var goal = 2000
        userProfile.first()?.let {
            goal = it.customGoalMl ?: it.calculatedGoalMl
        }
        return goal
    }

    // ── AppSetting ────────────────────────────────────────

    val appSetting: Flow<AppSetting?> = appSettingDao.getAppSetting()

    suspend fun saveAppSetting(setting: AppSetting) {
        appSettingDao.insertOrUpdate(setting)
    }

    suspend fun markOnboardingDone() {
        appSettingDao.markOnboardingDone()
    }

    suspend fun updateLanguage(lang: String) {
        appSettingDao.updateLanguage(lang)
    }

    suspend fun updateNotificationGranted(granted: Boolean) {
        appSettingDao.updateNotificationGranted(granted)
    }
}