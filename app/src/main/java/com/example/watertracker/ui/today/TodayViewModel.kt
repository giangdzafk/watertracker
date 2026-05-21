package com.example.watertracker.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watertracker.data.local.entity.WaterLog
import com.example.watertracker.data.repository.UserRepository
import com.example.watertracker.data.repository.WaterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val waterRepository: WaterRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    val quickAddPresets = listOf(150, 200, 350, 500)

    // ── Ngày hôm nay ──────────────────────────────────────────────────
    private val todayStr: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // ── Data từ DB ────────────────────────────────────────────────────
    val totalMl: StateFlow<Int> = waterRepository
        .getDailySummaryFlow(todayStr)
        .map { it?.totalMl ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val goalMl: StateFlow<Int> = userRepository
        .userProfile
        .map { it?.calculatedGoalMl ?: 2000 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2000)

    // percentage = totalMl / goalMl * 100 (bao gồm >100%)
    val percentage: StateFlow<Float> = combine(totalMl, goalMl) { total, goal ->
        if (goal > 0) total.toFloat() / goal.toFloat() * 100f else 0f
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    // Count per preset amount today — để hiện badge
    val countPerPreset: StateFlow<Map<Int, Int>> = waterRepository
        .getTodayLogsFlow(todayStr)
        .map { logs ->
            quickAddPresets.associateWith { preset ->
                logs.count { it.amountMl == preset }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // ── Reminder status ────────────────────────────────────────────────
    val reminderStatus: StateFlow<ReminderStatus> = userRepository
        .appSetting
        .map { setting ->
            when {
                setting == null -> ReminderStatus.PermissionNeeded
                !setting.isNotificationGranted -> ReminderStatus.PermissionNeeded
                else -> ReminderStatus.Off  // TODO: kết nối với Reminder thật sau
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReminderStatus.PermissionNeeded)

    // ── One-shot events ────────────────────────────────────────────────
    private val _event = MutableSharedFlow<TodayEvent>()
    val event: SharedFlow<TodayEvent> = _event.asSharedFlow()

    // ── Actions ────────────────────────────────────────────────────────

    fun addWater(ml: Int) {
        viewModelScope.launch {
            val wasFirst = totalMl.value == 0
            val wasBeforeGoal = totalMl.value < goalMl.value

            waterRepository.insertLog(amountMl = ml)

            // Delay nhỏ để DB cập nhật trước khi check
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

    /** Re-evaluate reminder status after a permission change. */
    fun refreshReminderStatus() {
        // reminderStatus already derives from appSetting flow — just trigger a re-check
        // by updating the setting in the DB via userRepository if needed.
        // For now the Flow will auto-update when the Activity returns.
    }

    // ── Sealed classes ─────────────────────────────────────────────────

    sealed class ReminderStatus {
        object PermissionNeeded : ReminderStatus()
        object Off : ReminderStatus()
        data class Active(
            val time: String,       // "11:00 AM"
            val timeLeft: String    // "4h32 min left"
        ) : ReminderStatus()
    }

    sealed class TodayEvent {
        object FirstDrink : TodayEvent()  // uống lần đầu trong ngày
        object GoalReached : TodayEvent() // đạt goal
    }
}