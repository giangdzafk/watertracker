package com.example.watertracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watertracker.data.local.entity.DailySummary
import com.example.watertracker.data.local.entity.WaterLog
import com.example.watertracker.data.repository.UserRepository
import com.example.watertracker.data.repository.WaterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

enum class ViewMode { DAY, WEEK, MONTH }

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val waterRepository: WaterRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val sdf        = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displaySdf = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private val monthSdf   = SimpleDateFormat("MMM yyyy",   Locale.getDefault())
    private val weekShort  = SimpleDateFormat("MMM d",      Locale.getDefault())
    private val weekLong   = SimpleDateFormat("MMM d, yyyy",Locale.getDefault())

    // ── Core state ────────────────────────────────────────────────────
    private val _viewMode = MutableStateFlow(ViewMode.DAY)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    private val _selectedDateMs = MutableStateFlow(System.currentTimeMillis())
    val selectedDateMs: StateFlow<Long> = _selectedDateMs.asStateFlow()

    // ── Tab selection ─────────────────────────────────────────────────
    fun setMode(mode: ViewMode) { _viewMode.value = mode }

    // ── Navigation ────────────────────────────────────────────────────
    fun prevPeriod() {
        _selectedDateMs.value = when (_viewMode.value) {
            ViewMode.DAY   -> _selectedDateMs.value - DAY_MS
            ViewMode.WEEK  -> _selectedDateMs.value - 7 * DAY_MS
            ViewMode.MONTH -> {
                Calendar.getInstance().apply {
                    timeInMillis = _selectedDateMs.value
                    add(Calendar.MONTH, -1)
                }.timeInMillis
            }
        }
    }

    fun nextPeriod() {
        if (!canGoNext()) return
        _selectedDateMs.value = when (_viewMode.value) {
            ViewMode.DAY   -> _selectedDateMs.value + DAY_MS
            ViewMode.WEEK  -> _selectedDateMs.value + 7 * DAY_MS
            ViewMode.MONTH -> {
                Calendar.getInstance().apply {
                    timeInMillis = _selectedDateMs.value
                    add(Calendar.MONTH, 1)
                }.timeInMillis
            }
        }
    }

    fun canGoNext(): Boolean {
        val now = System.currentTimeMillis()
        return when (_viewMode.value) {
            ViewMode.DAY   -> _selectedDateMs.value + DAY_MS <= now + DAY_MS - 1
            ViewMode.WEEK  -> _selectedDateMs.value + 7 * DAY_MS <= now + DAY_MS - 1
            ViewMode.MONTH -> {
                val selCal = Calendar.getInstance().apply { timeInMillis = _selectedDateMs.value }
                val nowCal = Calendar.getInstance()
                selCal.get(Calendar.YEAR) < nowCal.get(Calendar.YEAR) ||
                    (selCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                        selCal.get(Calendar.MONTH) < nowCal.get(Calendar.MONTH))
            }
        }
    }

    // ── Derived: date label ───────────────────────────────────────────
    val dateLabel: StateFlow<String> = combine(_selectedDateMs, _viewMode) { ms, mode ->
        when (mode) {
            ViewMode.DAY -> {
                if (sdf.format(Date(ms)) == sdf.format(Date())) TODAY
                else displaySdf.format(Date(ms))
            }
            ViewMode.WEEK -> {
                val cal = Calendar.getInstance().apply { timeInMillis = ms }
                val dow = cal.get(Calendar.DAY_OF_WEEK)
                val fromMon = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
                cal.add(Calendar.DAY_OF_MONTH, -fromMon)
                val start = weekShort.format(cal.time)
                cal.add(Calendar.DAY_OF_MONTH, 6)
                val end = weekLong.format(cal.time)
                "$start - $end"
            }
            ViewMode.MONTH -> monthSdf.format(Date(ms))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TODAY)

    // ── Logs for selected day (Day mode records list) ─────────────────
    val logs: StateFlow<List<WaterLog>> = _selectedDateMs.flatMapLatest { dateMs ->
        waterRepository.getLogsByDate(dateMs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Daily summary (Day mode stats) ───────────────────────────────
    val dailySummary: StateFlow<DailySummary?> = _selectedDateMs.flatMapLatest { dateMs ->
        waterRepository.getDailySummaryFlow(sdf.format(Date(dateMs)))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ── Goal ─────────────────────────────────────────────────────────
    val goalMl: StateFlow<Int> = userRepository.userProfile
        .map { it?.calculatedGoalMl ?: 2000 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2000)

    // ── Weekly summaries (Week mode chart) ───────────────────────────
    val weeklySummaries: StateFlow<List<DailySummary>> = _selectedDateMs.flatMapLatest { dateMs ->
        val (s, e) = getWeekRange(dateMs)
        waterRepository.getSummariesBetween(s, e)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Monthly summaries (Month mode chart) ─────────────────────────
    val monthlySummaries: StateFlow<List<DailySummary>> = _selectedDateMs.flatMapLatest { dateMs ->
        val (s, e) = getMonthRange(dateMs)
        waterRepository.getSummariesBetween(s, e)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Period totals ─────────────────────────────────────────────────
    val periodTotalMl: StateFlow<Int> = combine(
        _viewMode, dailySummary, weeklySummaries, monthlySummaries
    ) { mode, day, week, month ->
        when (mode) {
            ViewMode.DAY   -> day?.totalMl ?: 0
            ViewMode.WEEK  -> week.sumOf { it.totalMl }
            ViewMode.MONTH -> month.sumOf { it.totalMl }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val periodAverageMl: StateFlow<Int> = combine(
        _viewMode, weeklySummaries, monthlySummaries
    ) { mode, week, month ->
        when (mode) {
            ViewMode.DAY   -> 0
            ViewMode.WEEK  -> week.sumOf { it.totalMl } / 7
            ViewMode.MONTH -> {
                val daysWithData = month.count { it.totalMl > 0 }
                if (daysWithData == 0) 0 else month.sumOf { it.totalMl } / daysWithData
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ── Days in current month (for month bar chart) ───────────────────
    fun getDaysInSelectedMonth(): Int =
        Calendar.getInstance().apply { timeInMillis = _selectedDateMs.value }
            .getActualMaximum(Calendar.DAY_OF_MONTH)

    // ── Actions ───────────────────────────────────────────────────────
    fun deleteLog(log: WaterLog) {
        viewModelScope.launch { waterRepository.deleteLog(log) }
    }

    // ── Date helpers ──────────────────────────────────────────────────
    private fun getWeekRange(dateMs: Long): Pair<String, String> {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMs }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val fromMon = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_MONTH, -fromMon)
        val start = sdf.format(cal.time)
        cal.add(Calendar.DAY_OF_MONTH, 6)
        return Pair(start, sdf.format(cal.time))
    }

    private fun getMonthRange(dateMs: Long): Pair<String, String> {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMs }
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val start = sdf.format(cal.time)
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        return Pair(start, sdf.format(cal.time))
    }

    companion object {
        private const val DAY_MS = 24 * 60 * 60 * 1000L
        /** Sentinel meaning "the current day"; the UI resolves it to a localized label. */
        const val TODAY = "__TODAY__"
    }
}
