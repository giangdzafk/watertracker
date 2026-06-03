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
        // The UI is designed for a light background; force light mode so the
        // screens render correctly even when the device has Dark Mode enabled.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        NotificationHelper.createChannel(this)
        NotificationHelper.createProgressChannel(this)
        // Seed SharedPreferences with default sound settings on first run so
        // SoundPlayer has valid values before the user opens Settings.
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
