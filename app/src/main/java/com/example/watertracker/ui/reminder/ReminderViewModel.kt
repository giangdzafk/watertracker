package com.example.watertracker.ui.reminder

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watertracker.data.local.entity.Reminder
import com.example.watertracker.data.repository.ReminderRepository
import com.example.watertracker.service.NotificationHelper
import com.example.watertracker.service.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReminderViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: ReminderRepository
) : ViewModel() {

    // ── Core state ────────────────────────────────────────────────────
    private val _reminder = MutableStateFlow(Reminder(type = "standard", isEnabled = false))
    val reminder: StateFlow<Reminder> = _reminder.asStateFlow()

    private val _mode = MutableStateFlow(ReminderMode.STANDARD)
    val mode: StateFlow<ReminderMode> = _mode.asStateFlow()

    // ── Standard preset times ─────────────────────────────────────────
    private val _standardTimes = MutableStateFlow(StandardTime.DEFAULTS)
    val standardTimes: StateFlow<List<StandardTime>> = _standardTimes.asStateFlow()

    // ── Custom times (grid chips) ─────────────────────────────────────
    private val _customTimes = MutableStateFlow(StandardTime.CUSTOM_DEFAULTS)
    val customTimes: StateFlow<List<StandardTime>> = _customTimes.asStateFlow()

    // ── Notification permission ───────────────────────────────────────
    private val _notifGranted = MutableStateFlow(false)
    val notifGranted: StateFlow<Boolean> = _notifGranted.asStateFlow()

    // ── Subtitle state (Fragment resolves to localized string) ───────────
    val subtitle: StateFlow<ReminderSubtitle> = combine(
        _notifGranted, _reminder, _mode, _standardTimes, _customTimes
    ) { granted, reminder, mode, stdTimes, customTimes ->
        when {
            !granted            -> ReminderSubtitle.PermissionNeeded
            !reminder.isEnabled -> ReminderSubtitle.Off
            else -> {
                val times = if (mode == ReminderMode.CUSTOM) customTimes else stdTimes
                computeNextSubtitle(reminder, mode, times) ?: ReminderSubtitle.On
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReminderSubtitle.Off)

    init {
        refreshPermission()
        loadAll()
    }

    // ── Load ──────────────────────────────────────────────────────────

    private fun loadAll() {
        viewModelScope.launch {
            // Load saved data for each type
            val stdRow    = repo.getByType("standard")
            val customRow = repo.getByType("custom")

            stdRow?.let    { _standardTimes.value = StandardTime.listFromJson(it.timesJson) }
            customRow?.let { _customTimes.value   = StandardTime.listFromCustomJson(it.timesJson) }

            // Find active mode
            val active = listOf("custom", "interval", "standard")
                .mapNotNull { repo.getByType(it) }
                .firstOrNull { it.isEnabled }
                ?: stdRow
                ?: Reminder(type = "standard")

            _reminder.value = active
            _mode.value = ReminderMode.from(active.type)
        }
    }

    // ── Permission ────────────────────────────────────────────────────

    fun refreshPermission() {
        _notifGranted.value = NotificationHelper.areNotificationsEnabled(context)
    }

    // ── Main toggle ───────────────────────────────────────────────────

    fun setEnabled(enabled: Boolean) = updateAndSave { it.copy(isEnabled = enabled) }

    // ── Mode switching ────────────────────────────────────────────────

    fun setMode(mode: ReminderMode) {
        val wasEnabled = _reminder.value.isEnabled
        _mode.value = mode
        viewModelScope.launch {
            // Load (or build default) row for the new mode
            val modeRow = repo.getByType(mode.key)
            val targetReminder = modeRow?.copy(isEnabled = wasEnabled)
                ?: Reminder(
                    type             = mode.key,
                    isEnabled        = wasEnabled,
                    startTime        = _reminder.value.startTime,
                    endTime          = _reminder.value.endTime,
                    intervalMinutes  = _reminder.value.intervalMinutes,
                    stopOnGoal       = _reminder.value.stopOnGoal,
                    isWeekendMode    = _reminder.value.isWeekendMode,
                    isSmartSkip      = _reminder.value.isSmartSkip,
                    smartSkipMinutes = _reminder.value.smartSkipMinutes
                )

            _reminder.value = targetReminder

            // Sync mode-specific time lists
            when (mode) {
                ReminderMode.STANDARD ->
                    _standardTimes.value = StandardTime.listFromJson(targetReminder.timesJson)
                ReminderMode.CUSTOM   ->
                    _customTimes.value = StandardTime.listFromCustomJson(targetReminder.timesJson)
                else -> {}
            }

            val saved = repo.saveReminder(targetReminder)
            _reminder.value = saved
            ReminderScheduler.schedule(context, saved, getCurrentTimes())
        }
    }
    // ── General settings ─────────────────────────────────────────────

    fun setWeekendMode(on: Boolean)           = updateAndSave { it.copy(isWeekendMode = on) }
    fun setStopOnGoal(on: Boolean)            = updateAndSave { it.copy(stopOnGoal = on) }
    fun setSmartSkip(on: Boolean)             = updateAndSave { it.copy(isSmartSkip = on) }
    fun setSmartSkipMinutes(minutes: Int)     = updateAndSave { it.copy(smartSkipMinutes = minutes) }
    fun setInterval(minutes: Int)             = updateAndSave { it.copy(intervalMinutes = minutes) }
    fun setStartTime(hhmm: String)            = updateAndSave { it.copy(startTime = hhmm) }
    fun setEndTime(hhmm: String)              = updateAndSave { it.copy(endTime = hhmm) }

    // ── Standard time editing ─────────────────────────────────────────

    fun updateStandardTime(updated: StandardTime) {
        val newList = _standardTimes.value.map { if (it.id == updated.id) updated else it }
        _standardTimes.value = newList
        updateAndSave { it.copy(timesJson = StandardTime.listToJson(newList)) }
    }

    // ── Custom time operations ────────────────────────────────────────

    fun toggleCustomTime(id: String) {
        val updated = _customTimes.value.map {
            if (it.id == id) it.copy(isEnabled = !it.isEnabled) else it
        }
        applyCustomTimes(updated)
    }

    /** Returns false if another slot already has the same hour:minute. */
    fun editCustomTime(id: String, hour: Int, minute: Int): Boolean {
        if (_customTimes.value.any { it.id != id && it.hour == hour && it.minute == minute }) return false
        val updated = _customTimes.value
            .map { if (it.id == id) it.copy(hour = hour, minute = minute) else it }
            .sortedBy { it.hour * 60 + it.minute }
        applyCustomTimes(updated)
        return true
    }

    /** Returns false if the list is full (≥ 30) or the time already exists. */
    fun addCustomTime(hour: Int, minute: Int): Boolean {
        if (_customTimes.value.size >= 30) return false
        if (_customTimes.value.any { it.hour == hour && it.minute == minute }) return false
        val id = "ct_${System.currentTimeMillis()}"
        val new = StandardTime(id, "", hour, minute, isEnabled = true)
        val updated = (_customTimes.value + new).sortedBy { it.hour * 60 + it.minute }
        applyCustomTimes(updated)
        return true
    }

    fun removeCustomTime(id: String) {
        val updated = _customTimes.value.filter { it.id != id }
        applyCustomTimes(updated)
    }

    private fun applyCustomTimes(updated: List<StandardTime>) {
        _customTimes.value = updated
        _reminder.value    = _reminder.value.copy(timesJson = StandardTime.listToJson(updated))
        viewModelScope.launch {
            val saved = repo.saveReminder(_reminder.value)
            _reminder.value = saved
            ReminderScheduler.schedule(context, saved, updated)
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private fun getCurrentTimes(): List<StandardTime> = when (_mode.value) {
        ReminderMode.STANDARD -> _standardTimes.value
        ReminderMode.CUSTOM   -> _customTimes.value
        else                  -> emptyList()
    }

    private fun updateAndSave(transform: (Reminder) -> Reminder) {
        _reminder.value = transform(_reminder.value)
        viewModelScope.launch {
            val saved = repo.saveReminder(_reminder.value)
            _reminder.value = saved
            ReminderScheduler.schedule(context, saved, getCurrentTimes())
        }
    }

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
        val h = hhmm.substringBefore(":").toIntOrNull() ?: 0
        val m = hhmm.substringAfter(":").toIntOrNull()  ?: 0
        return toDisplay12h(h, m)
    }

    /** Compute preview times for interval mode. */
    fun intervalPreviewTimes(startHhmm: String, endHhmm: String, intervalMin: Int): List<String> {
        if (intervalMin <= 0) return emptyList()
        val startH = startHhmm.substringBefore(":").toIntOrNull() ?: 7
        val startM = startHhmm.substringAfter(":").toIntOrNull()  ?: 0
        val endH   = endHhmm.substringBefore(":").toIntOrNull()   ?: 23
        val endM   = endHhmm.substringAfter(":").toIntOrNull()    ?: 0

        val startTotal = startH * 60 + startM
        val endTotal   = endH   * 60 + endM

        val result = mutableListOf<String>()
        var cur = startTotal
        while (cur <= endTotal && result.size < 24) {
            result.add(toDisplay12h(cur / 60, cur % 60))
            cur += intervalMin
        }
        return result
    }

    private fun computeNextSubtitle(
        reminder: Reminder,
        mode: ReminderMode,
        times: List<StandardTime>
    ): ReminderSubtitle.Next? {
        val now    = Calendar.getInstance()
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        return when (mode) {
            ReminderMode.INTERVAL -> {
                val eh = reminder.endTime.substringBefore(":").toIntOrNull() ?: 23
                val em = reminder.endTime.substringAfter(":").toIntOrNull()  ?: 0
                val endMin = eh * 60 + em
                if (nowMin >= endMin) return null
                val nextMin = (nowMin / reminder.intervalMinutes + 1) * reminder.intervalMinutes
                if (nextMin > endMin) return null
                ReminderSubtitle.Next(toDisplay12h(nextMin / 60, nextMin % 60), nextMin - nowMin)
            }
            else -> {
                val active = times.filter { it.isEnabled }.sortedBy { it.hour * 60 + it.minute }
                val next   = active.firstOrNull { it.hour * 60 + it.minute > nowMin }
                    ?: active.firstOrNull()
                    ?: return null
                val diff = (next.hour * 60 + next.minute) - nowMin
                ReminderSubtitle.Next(toDisplay12h(next.hour, next.minute), if (diff < 0) diff + 1440 else diff)
            }
        }
    }

    fun toDisplay12h(h: Int, m: Int): String {
        val amPm = if (h < 12) "AM" else "PM"
        val h12  = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
        return "%02d:%02d %s".format(h12, m, amPm)
    }
}

sealed class ReminderSubtitle {
    object Off               : ReminderSubtitle()
    object PermissionNeeded  : ReminderSubtitle()
    object On                : ReminderSubtitle()
    data class Next(val timeStr: String, val diffMin: Int) : ReminderSubtitle()
}
