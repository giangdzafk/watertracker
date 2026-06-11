package com.example.watertracker.ui.today

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watertracker.data.repository.ReminderRepository
import com.example.watertracker.data.repository.UserRepository
import com.example.watertracker.data.repository.WaterRepository
import com.example.watertracker.service.NotificationHelper
import com.example.watertracker.ui.reminder.ReminderMode
import com.example.watertracker.ui.reminder.StandardTime
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val waterRepository: WaterRepository,
    private val userRepository: UserRepository,
    private val reminderRepository: ReminderRepository
) : ViewModel() {

    val quickAddPresets = listOf(150, 200, 350, 500)

    // ── Today ─────────────────────────────────────────────────────────
    private val todayStr: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // ── DB flows ──────────────────────────────────────────────────────
    val totalMl: StateFlow<Int> = waterRepository
        .getDailySummaryFlow(todayStr)
        .map { it?.totalMl ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val goalMl: StateFlow<Int> = userRepository
        .userProfile
        .map { it?.calculatedGoalMl ?: 2000 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2000)

    val volumeUnit: StateFlow<String> = userRepository.appSetting
        .filterNotNull()
        .map { it.volumeUnit }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "ml")

    val displayAmount: StateFlow<Pair<String, String>> = combine(totalMl, volumeUnit) { ml, unit ->
        convertMl(ml, unit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair("0", "ml"))

    val percentage: StateFlow<Float> = combine(totalMl, goalMl) { total, goal ->
        if (goal > 0) total.toFloat() / goal.toFloat() * 100f else 0f
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val countPerPreset: StateFlow<Map<Int, Int>> = waterRepository
        .getTodayLogsFlow(todayStr)
        .map { logs ->
            quickAddPresets.associateWith { preset ->
                logs.count { it.amountMl == preset }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    /** Last 2 water amounts consumed today, newest-first (for the Recent dialog). */
    val recentTodayMls: StateFlow<List<Int>> = waterRepository
        .getTodayLogsFlow(todayStr)
        .map { logs ->
            logs.sortedByDescending { it.timestamp }
                .take(2)
                .map { it.amountMl }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Reminder status ───────────────────────────────────────────────
    /**
     * Combines live permission check with reminder DB state.
     * Uses a MutableStateFlow so refreshReminderStatus() can force a re-emit.
     */
    private val _permissionCheck = MutableStateFlow(
        NotificationHelper.areNotificationsEnabled(context)
    )

    val reminderStatus: StateFlow<ReminderStatus> = combine(
        _permissionCheck,
        reminderRepository.getAnyEnabledReminderFlow()
    ) { notifGranted, enabledReminder ->
        when {
            !notifGranted -> ReminderStatus.PermissionNeeded
            enabledReminder == null -> ReminderStatus.Off
            else -> {
                val label = computeNextTimeLabel(enabledReminder)
                if (label != null) ReminderStatus.Active(label.first, label.second)
                else ReminderStatus.Off
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReminderStatus.PermissionNeeded)

    // ── One-shot events ───────────────────────────────────────────────
    private val _event = MutableSharedFlow<TodayEvent>()
    val event: SharedFlow<TodayEvent> = _event.asSharedFlow()

    // ── Actions ───────────────────────────────────────────────────────

    fun addWater(ml: Int) {
        viewModelScope.launch {
            val cap     = goalMl.value * 3
            val current = totalMl.value
            if (current >= cap) return@launch

            val wasFirst      = current == 0
            val wasBeforeGoal = current < goalMl.value

            val allowedMl = minOf(ml, cap - current)
            waterRepository.insertLog(amountMl = allowedMl)

            kotlinx.coroutines.delay(100)

            when {
                wasFirst -> _event.emit(TodayEvent.FirstDrink)
                wasBeforeGoal && totalMl.value >= goalMl.value ->
                    _event.emit(TodayEvent.GoalReached)
            }
        }
    }

    fun deleteLastLog() {
        viewModelScope.launch {
            waterRepository.deleteLastLogToday(todayStr)
        }
    }

    /** Re-check actual notification permission and update the status flow. */
    fun refreshReminderStatus() {
        _permissionCheck.value = NotificationHelper.areNotificationsEnabled(context)
        viewModelScope.launch {
            userRepository.updateNotificationGranted(_permissionCheck.value)
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private fun computeNextTimeLabel(reminder: com.example.watertracker.data.local.entity.Reminder)
        : Pair<String, String>? {
        val now    = Calendar.getInstance()
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        return when (ReminderMode.from(reminder.type)) {
            ReminderMode.INTERVAL -> {
                val eh = reminder.endTime.substringBefore(":").toIntOrNull() ?: 23
                val em = reminder.endTime.substringAfter(":").toIntOrNull()  ?: 0
                val endMin = eh * 60 + em
                if (nowMin >= endMin) return null
                val nextMin = (nowMin / reminder.intervalMinutes + 1) * reminder.intervalMinutes
                if (nextMin > endMin) return null
                val timeStr = toDisplay12h(nextMin / 60, nextMin % 60)
                timeStr to timeLeftLabel(nextMin - nowMin)
            }
            else -> {
                val times = StandardTime.listFromJson(reminder.timesJson)
                    .filter { it.isEnabled }
                    .sortedBy { it.hour * 60 + it.minute }
                val next = times.firstOrNull { it.hour * 60 + it.minute > nowMin }
                    ?: times.firstOrNull()
                    ?: return null
                val timeStr = toDisplay12h(next.hour, next.minute)
                val diff = (next.hour * 60 + next.minute) - nowMin
                timeStr to timeLeftLabel(if (diff < 0) diff + 24 * 60 else diff)
            }
        }
    }

    private fun convertMl(ml: Int, unit: String): Pair<String, String> = when (unit) {
        "L"     -> Pair("%.1f".format(ml / 1000f), "L")
        "US Oz" -> Pair("%.1f".format(ml / 29.5735f), "oz")
        "UK Oz" -> Pair("%.1f".format(ml / 28.4131f), "oz")
        else    -> Pair(ml.toString(), "ml")
    }

    private fun toDisplay12h(h: Int, m: Int): String {
        val amPm = if (h < 12) "AM" else "PM"
        val h12  = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
        return "%02d:%02d %s".format(h12, m, amPm)
    }

    private fun timeLeftLabel(diffMin: Int): String {
        val h = diffMin / 60
        val m = diffMin % 60
        return when {
            h == 0 -> "${m}min left"
            m == 0 -> "${h}h left"
            else   -> "${h}h ${m}min left"
        }
    }

    // ── Sealed classes ────────────────────────────────────────────────

    sealed class ReminderStatus {
        object PermissionNeeded : ReminderStatus()
        object Off : ReminderStatus()
        data class Active(
            val time: String,
            val timeLeft: String
        ) : ReminderStatus()
    }

    sealed class TodayEvent {
        object FirstDrink : TodayEvent()
        object GoalReached : TodayEvent()
    }
}
