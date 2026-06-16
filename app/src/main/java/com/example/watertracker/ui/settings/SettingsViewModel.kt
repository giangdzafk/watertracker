package com.example.watertracker.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watertracker.R
import com.example.watertracker.data.local.dao.DailySummaryDao
import com.example.watertracker.data.local.entity.AppSetting
import com.example.watertracker.data.local.entity.UserProfile
import com.example.watertracker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepo: UserRepository,
    private val summaryDao: DailySummaryDao
) : ViewModel() {

    // ── Profile / Setting flows ───────────────────────────────────────

    val userProfile: StateFlow<UserProfile> = userRepo.userProfile
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    val appSetting: StateFlow<AppSetting> = userRepo.appSetting
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSetting())

    // ── Stats ─────────────────────────────────────────────────────────

    val totalMlAllTime: StateFlow<Int> = summaryDao.getTotalMlAllTime()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val totalDaysAchieved: StateFlow<Int> = summaryDao.getTotalAchievedDays()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val achievedDates: StateFlow<Set<String>> = summaryDao.getAllAchievedDates()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val currentStreak: StateFlow<Int> = achievedDates
        .map { computeStreak(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // ── Active goal (custom overrides calculated) ─────────────────────

    val activeGoalMl: StateFlow<Int> = userProfile
        .map { p -> p.customGoalMl ?: p.calculatedGoalMl }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 2000)

    // ── Mutations ─────────────────────────────────────────────────────

    fun setCustomGoal(ml: Int) = viewModelScope.launch {
        userRepo.updateCustomGoal(ml)
    }

    fun clearCustomGoal() = viewModelScope.launch {
        userRepo.updateCustomGoal(null)
    }

    fun setVolumeUnit(unit: String) = viewModelScope.launch {
        val current = appSetting.value
        userRepo.saveAppSetting(current.copy(volumeUnit = unit))
    }

    fun setWeightUnit(unit: String) = viewModelScope.launch {
        val current = appSetting.value
        userRepo.saveAppSetting(current.copy(weightUnit = unit))
    }

    fun setTimeFormat(format: String) = viewModelScope.launch {
        val current = appSetting.value
        userRepo.saveAppSetting(current.copy(timeFormat = format))
    }

    fun setFirstDayOfWeek(day: Int) = viewModelScope.launch {
        val current = appSetting.value
        userRepo.saveAppSetting(current.copy(firstDayOfWeek = day))
    }

    fun setDayStartsAt(time: String) = viewModelScope.launch {
        val current = appSetting.value
        userRepo.saveAppSetting(current.copy(dayStartsAt = time))
    }

    fun setGenderWeight(gender: String, weight: Float) = viewModelScope.launch {
        val current = userProfile.value
        userRepo.saveUserProfile(current.copy(gender = gender, weight = weight))
    }

    fun setLanguage(langCode: String) = viewModelScope.launch {
        userRepo.updateLanguage(langCode)
    }

    /** Persist both volume and weight units in one write. */
    fun setUnits(volumeUnit: String, weightUnit: String) = viewModelScope.launch {
        val current = appSetting.value
        userRepo.saveAppSetting(current.copy(volumeUnit = volumeUnit, weightUnit = weightUnit))
    }

    fun setSoundVibration(
        vibrationEnabled: Boolean,
        soundEnabled: Boolean,
        soundName: String,
        soundVolume: Int
    ) = viewModelScope.launch {
        val current = appSetting.value
        userRepo.saveAppSetting(
            current.copy(
                vibrationEnabled = vibrationEnabled,
                soundEnabled = soundEnabled,
                soundName = soundName,
                soundVolume = soundVolume
            )
        )
    }

    // ── Streak helper ─────────────────────────────────────────────────

    private fun computeStreak(dates: Set<String>): Int {
        if (dates.isEmpty()) return 0
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        val today = fmt.format(cal.time)
        if (today !in dates) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (fmt.format(cal.time) !in dates) return 0
        }
        var streak = 0
        while (fmt.format(cal.time) in dates) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    // ── Display helpers ───────────────────────────────────────────────

    fun formatTotalLiters(ml: Int): String {
        return if (ml >= 1000) "%.1f L".format(ml / 1000f) else "$ml ml"
    }

    fun genderDisplayName(context: Context, gender: String): String = when (gender.lowercase()) {
        "male" -> context.getString(R.string.male)
        "female" -> context.getString(R.string.female)
        "pregnant" -> context.getString(R.string.pregnant)
        "breastfeeding" -> context.getString(R.string.breastfeeding)
        "other", "others" -> context.getString(R.string.other)
        else -> context.getString(R.string.st_not_set)
    }

    fun weightDisplay(context: Context, profile: UserProfile, weightUnit: String): String {
        if (profile.weight == 0f) return context.getString(R.string.st_not_set)
        return if (weightUnit == "lbs") {
            "%.1f lbs".format(profile.weight * 2.20462f)
        } else {
            "%.1f kg".format(profile.weight)
        }
    }

    fun languageDisplayName(code: String): String = when (code) {
        "vi" -> "Tiếng Việt"
        "en" -> "English"
        else -> "English"
    }

    fun timeFormatDisplayName(context: Context, format: String): String = when (format) {
        "12h" -> context.getString(R.string.st_12h)
        "24h" -> context.getString(R.string.st_24h)
        else -> context.getString(R.string.st_system_default)
    }

    fun firstDayDisplayName(context: Context, day: Int): String = when (day) {
        1 -> context.getString(R.string.st_sunday)
        2 -> context.getString(R.string.st_monday)
        7 -> context.getString(R.string.st_saturday)
        else -> context.getString(R.string.st_monday)
    }
}
