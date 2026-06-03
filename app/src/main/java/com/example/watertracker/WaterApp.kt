package com.example.watertracker

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.watertracker.service.NotificationHelper
import com.example.watertracker.service.WaterSoundGenerator
import com.example.watertracker.util.LocaleHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WaterApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        NotificationHelper.createChannel(this)
        NotificationHelper.createProgressChannel(this)
        getSharedPreferences(WaterSoundGenerator.PREFS_NAME, MODE_PRIVATE).apply {
            if (!contains(WaterSoundGenerator.KEY_NAME)) {
                edit()
                    .putBoolean(WaterSoundGenerator.KEY_ENABLED, true)
                    .putBoolean(WaterSoundGenerator.KEY_VIBRATE, true)
                    .putString(WaterSoundGenerator.KEY_NAME, "Water drop 2")
                    .putInt(WaterSoundGenerator.KEY_VOLUME, 80)
                    .apply()
            }
        }
    }
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
