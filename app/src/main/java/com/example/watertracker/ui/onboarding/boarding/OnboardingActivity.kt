package com.example.watertracker.ui.onboarding.boarding

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.watertracker.R
import com.example.watertracker.data.repository.UserRepository
import com.example.watertracker.MainActivity
import com.example.watertracker.util.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : AppCompatActivity() {

    @Inject
    lateinit var userRepository: UserRepository

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            val setting = userRepository.appSetting.first()
            if (setting?.isOnboardingDone == true) {
                startActivity(Intent(this@OnboardingActivity, MainActivity::class.java))
                finish()
            } else {
                setContentView(R.layout.activity_onboarding)
            }
        }
    }
}
