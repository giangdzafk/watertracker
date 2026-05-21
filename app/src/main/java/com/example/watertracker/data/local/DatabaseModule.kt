package com.example.watertracker.data.local

import android.content.Context
import androidx.room.Room
import com.example.watertracker.data.local.dao.AppSettingDao
import com.example.watertracker.data.local.dao.DailySummaryDao
import com.example.watertracker.data.local.dao.InsightArticleDao
import com.example.watertracker.data.local.dao.ReminderDao
import com.example.watertracker.data.local.dao.UserProfileDao
import com.example.watertracker.data.local.dao.WaterLogDao
import com.example.watertracker.data.repository.InsightRepository
import com.example.watertracker.data.repository.ReminderRepository
import com.example.watertracker.data.repository.UserRepository
import com.example.watertracker.data.repository.WaterRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "water_tracker.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun provideUserProfileDao(db: AppDatabase) = db.userProfileDao()
    @Provides fun provideAppSettingDao(db: AppDatabase) = db.appSettingDao()
    @Provides fun provideWaterLogDao(db: AppDatabase) = db.waterLogDao()
    @Provides fun provideDailySummaryDao(db: AppDatabase) = db.dailySummaryDao()
    @Provides fun provideReminderDao(db: AppDatabase) = db.reminderDao()
    @Provides fun provideInsightArticleDao(db: AppDatabase) = db.insightArticleDao()

    @Provides
    @Singleton
    fun provideUserRepository(
        userProfileDao: UserProfileDao,
        appSettingDao: AppSettingDao
    ) = UserRepository(userProfileDao, appSettingDao)

    @Provides
    @Singleton
    fun provideWaterRepository(
        waterLogDao: WaterLogDao,
        dailySummaryDao: DailySummaryDao,
        userProfileDao: UserProfileDao
    ) = WaterRepository(waterLogDao, dailySummaryDao, userProfileDao)

    @Provides
    @Singleton
    fun provideReminderRepository(
        reminderDao: ReminderDao
    ) = ReminderRepository(reminderDao)

    @Provides
    @Singleton
    fun provideInsightRepository(
        insightArticleDao: InsightArticleDao
    ) = InsightRepository(insightArticleDao)
}