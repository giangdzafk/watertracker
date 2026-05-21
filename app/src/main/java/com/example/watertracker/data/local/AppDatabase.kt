package com.example.watertracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.watertracker.data.local.dao.AppSettingDao
import com.example.watertracker.data.local.dao.DailySummaryDao
import com.example.watertracker.data.local.dao.InsightArticleDao
import com.example.watertracker.data.local.dao.ReminderDao
import com.example.watertracker.data.local.dao.UserProfileDao
import com.example.watertracker.data.local.dao.WaterLogDao
import com.example.watertracker.data.local.entity.AppSetting
import com.example.watertracker.data.local.entity.DailySummary
import com.example.watertracker.data.local.entity.InsightArticle
import com.example.watertracker.data.local.entity.Reminder
import com.example.watertracker.data.local.entity.UserProfile
import com.example.watertracker.data.local.entity.WaterLog

@Database(
    entities = [
        UserProfile::class,
        AppSetting::class,
        WaterLog::class,
        DailySummary::class,
        Reminder::class,
        InsightArticle::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun appSettingDao(): AppSettingDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun dailySummaryDao(): DailySummaryDao
    abstract fun reminderDao(): ReminderDao
    abstract fun insightArticleDao(): InsightArticleDao
}