package com.example.watertracker.ui.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watertracker.data.local.entity.Reminder
import com.example.watertracker.data.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val repo: ReminderRepository
) : ViewModel() {

    // ── Live reminder row from DB (standard type) ─────────────────────
    private val _reminder = MutableStateFlow(
        Reminder(type = "standard", isEnabled = false)
    )
    val reminder: StateFlow<Reminder> = _reminder.asStateFlow()

    // ── Standard preset times ─────────────────────────────────────────
    private val _standardTimes = MutableStateFlow(StandardTime.DEFAULTS)
    val standardTimes: StateFlow<List<StandardTime>> = _standardTimes.asStateFlow()

    // ── Current mode ──────────────────────────────────────────────────
    private val _mode = MutableStateFlow(ReminderMode.STANDARD)
    val mode: StateFlow<ReminderMode> = _mode.asStateFlow()

    init { loadActive() }

    // ── Load ──────────────────────────────────────────────────────────

    private fun loadActive() {
        viewModelScope.launch {
            // Load each type; use the first enabled one, default to standard
            var loaded: Reminder? = null
            for (type in listOf("standard", "interval", "custom")) {
                val r = repo.getReminderByType(type).first()
                if (r?.isEnabled == true) { loaded = r; break }
                if (type == "standard" && loaded == null) loaded = r
            }
            loaded?.let { r ->
                _reminder.value = r
                _mode.value = ReminderMode.from(r.type)
                _standardTimes.value = StandardTime.listFromJson(r.timesJson)
            }
        }
    }

    // ── Mutations ─────────────────────────────────────────────────────

    fun setEnabled(enabled: Boolean) =
        updateAndSave { it.copy(isEnabled = enabled) }

    fun setMode(mode: ReminderMode) {
        _mode.value = mode
        updateAndSave { it.copy(type = mode.key) }
    }

    fun setWeekendMode(on: Boolean) =
        updateAndSave { it.copy(isWeekendMode = on) }

    fun setStopOnGoal(on: Boolean) =
        updateAndSave { it.copy(stopOnGoal = on) }

    fun setSmartSkip(on: Boolean) =
        updateAndSave { it.copy(isSmartSkip = on) }

    fun setSmartSkipMinutes(minutes: Int) =
        updateAndSave { it.copy(smartSkipMinutes = minutes) }

    fun setInterval(minutes: Int) =
        updateAndSave { it.copy(intervalMinutes = minutes) }

    fun setStartTime(hhmm: String) =
        updateAndSave { it.copy(startTime = hhmm) }

    fun setEndTime(hhmm: String) =
        updateAndSave { it.copy(endTime = hhmm) }

    fun updateStandardTime(updated: StandardTime) {
        val newList = _standardTimes.value.map { if (it.id == updated.id) updated else it }
        _standardTimes.value = newList
        updateAndSave { it.copy(timesJson = StandardTime.listToJson(newList)) }
    }

    // ── Helpers ───────────────────────────────────────────────────────

    /** Format intervalMinutes as "2h", "30min", "1h 30min" etc. */
    fun intervalLabel(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "${m}min"
            m == 0 -> "${h}h"
            else   -> "${h}h ${m}min"
        }
    }

    /** "07:00" → "07:00 AM" */
    fun toDisplay12h(hhmm: String): String {
        val parts = hhmm.split(":")
        val h = parts[0].toIntOrNull() ?: 0
        val m = parts[1].toIntOrNull() ?: 0
        val amPm = if (h < 12) "AM" else "PM"
        val h12 = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
        return "%02d:%02d %s".format(h12, m, amPm)
    }

    /** Compute the list of interval reminder times as display strings. */
    fun intervalPreviewTimes(startHhmm: String, endHhmm: String, intervalMin: Int): List<String> {
        if (intervalMin <= 0) return emptyList()
        val startH = startHhmm.substringBefore(":").toIntOrNull() ?: 7
        val startM = startHhmm.substringAfter(":").toIntOrNull() ?: 0
        val endH   = endHhmm.substringBefore(":").toIntOrNull()   ?: 23
        val endM   = endHhmm.substringAfter(":").toIntOrNull()     ?: 0

        val startTotal = startH * 60 + startM
        val endTotal   = endH   * 60 + endM

        val result = mutableListOf<String>()
        var cur = startTotal
        while (cur <= endTotal && result.size < 24) {
            val h = cur / 60
            val m = cur % 60
            val amPm = if (h < 12) "AM" else "PM"
            val h12 = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
            result.add("%02d:%02d %s".format(h12, m, amPm))
            cur += intervalMin
        }
        return result
    }

    private fun updateAndSave(transform: (Reminder) -> Reminder) {
        _reminder.value = transform(_reminder.value)
        viewModelScope.launch { repo.saveReminder(_reminder.value) }
    }
}
