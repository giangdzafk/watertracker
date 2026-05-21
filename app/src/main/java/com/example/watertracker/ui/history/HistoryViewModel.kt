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

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val waterRepository: WaterRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _selectedDateMs = MutableStateFlow(System.currentTimeMillis())
    val selectedDateMs: StateFlow<Long> = _selectedDateMs.asStateFlow()

    fun prevDay() {
        _selectedDateMs.value -= DAY_MS
    }

    fun nextDay() {
        val next = _selectedDateMs.value + DAY_MS
        // Don't allow going past today
        val todayStart = getTodayStartMs()
        if (next <= todayStart + DAY_MS - 1) {
            _selectedDateMs.value = next
        }
    }

    fun isToday(): Boolean {
        val selDay = sdf.format(Date(_selectedDateMs.value))
        val today = sdf.format(Date())
        return selDay == today
    }

    // Logs for selected day
    val logs: StateFlow<List<WaterLog>> = _selectedDateMs.flatMapLatest { dateMs ->
        waterRepository.getLogsByDate(dateMs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Daily summary for selected day
    val dailySummary: StateFlow<DailySummary?> = _selectedDateMs.flatMapLatest { dateMs ->
        val dateStr = sdf.format(Date(dateMs))
        waterRepository.getDailySummaryFlow(dateStr)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Goal ml
    val goalMl: StateFlow<Int> = userRepository.userProfile
        .map { it?.calculatedGoalMl ?: 2000 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2000)

    // Weekly summaries for bar chart (Mon–Sun of the week containing selected date)
    val weeklySummaries: StateFlow<List<DailySummary>> = _selectedDateMs.flatMapLatest { dateMs ->
        val (startDate, endDate) = getWeekRange(dateMs)
        waterRepository.getSummariesBetween(startDate, endDate)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteLog(log: WaterLog) {
        viewModelScope.launch {
            waterRepository.deleteLog(log)
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────

    private fun getTodayStartMs(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getWeekRange(dateMs: Long): Pair<String, String> {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMs }
        // Find Monday
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val daysFromMon = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_MONTH, -daysFromMon)
        val startDate = sdf.format(cal.time)
        cal.add(Calendar.DAY_OF_MONTH, 6)
        val endDate = sdf.format(cal.time)
        return Pair(startDate, endDate)
    }

    companion object {
        private const val DAY_MS = 24 * 60 * 60 * 1000L
    }
}
