package com.example.watertracker

import android.app.Application
import android.content.Context
import com.example.watertracker.util.LocaleHelper
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WaterApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.wrap(base))
    }
}
