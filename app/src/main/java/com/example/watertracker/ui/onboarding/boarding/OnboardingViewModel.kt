package com.example.watertracker.ui.onboarding.boarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watertracker.data.local.entity.AppSetting
import com.example.watertracker.data.local.entity.UserProfile
import com.example.watertracker.data.repository.UserRepository
import com.example.watertracker.util.WaterGoalCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    var language: String = "vi"
    var gender: String = ""
    var age: Int = 0
    var weight: Float = 0f
    var activityLevel: String = ""
    var climate: String = ""
    var wakeUpTime: String = "07:00"
    var bedtime: String = "22:00"
    var breakfastTime: String = "07:30"
    var lunchTime: String = "12:00"
    var dinnerTime: String = "18:30"
    var weightUnit: String = "kg"

    var customGoalMl: Int = 0

    // ── State để Fragment quan sát ─────────────────────────

    private val _calculatedGoal = MutableStateFlow(0)
    val calculatedGoal: StateFlow<Int> = _calculatedGoal.asStateFlow()

    private val _onboardingComplete = MutableStateFlow(false)
    val onboardingComplete: StateFlow<Boolean> = _onboardingComplete.asStateFlow()

    // ── Actions ───────────────────────────────────────────

    fun calculateGoal() {
        _calculatedGoal.value = WaterGoalCalculator.calculate(
            gender, age, weight, activityLevel, climate
        )
    }

    fun saveAndFinish() {
        viewModelScope.launch {
            // Tạo UserProfile từ data đã thu thập
            viewModelScope.launch {
                val finalGoal = if (customGoalMl > 0) customGoalMl else _calculatedGoal.value

                val profile = UserProfile(
                    gender = gender,
                    age = age,
                    weight = weight,
                    activityLevel = activityLevel,
                    climate = climate,
                    wakeUpTime = wakeUpTime,
                    bedtime = bedtime,
                    breakfastTime = breakfastTime,
                    lunchTime = lunchTime,
                    dinnerTime = dinnerTime,
                    calculatedGoalMl = finalGoal
                )

                // Tạo AppSetting với language đã chọn
                val setting = AppSetting(language = language)

                // Lưu vào DB 1 lần duy nhất
                userRepository.saveUserProfile(profile)
                userRepository.saveAppSetting(setting)
                userRepository.markOnboardingDone()

                _onboardingComplete.value = true     // Báo cho Fragment điều hướng đi
            }
        }
    }
}