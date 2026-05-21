package com.example.watertracker.data.repository

import com.example.watertracker.data.local.dao.DailySummaryDao
import com.example.watertracker.data.local.dao.UserProfileDao
import com.example.watertracker.data.local.dao.WaterLogDao
import com.example.watertracker.data.local.entity.DailySummary
import com.example.watertracker.data.local.entity.WaterLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class WaterRepository @Inject constructor(
    private val waterLogDao: WaterLogDao,
    private val dailySummaryDao: DailySummaryDao,
    private val userProfileDao: UserProfileDao
) {

    // ── TODAY SCREEN ──────────────────────────────────────

    fun getTodayTotalMl(): Flow<Int> {
        val (start, end) = getTodayRange()
        return waterLogDao.getTotalMlBetween(start, end)
    }

    fun getTodayLogs(): Flow<List<WaterLog>> {
        val (start, end) = getTodayRange()
        return waterLogDao.getLogsBetween(start, end)
    }
    // 1. DailySummary theo date string → ViewModel lấy totalMl
    fun getDailySummaryFlow(date: String): Flow<DailySummary?> {
        return dailySummaryDao.getSummaryByDate(date)
        // dailySummaryDao.getSummaryByDate() đã có sẵn trong DAO ✅
    }

    // 2. Logs theo date string → ViewModel đếm badge
    fun getTodayLogsFlow(date: String): Flow<List<WaterLog>> {
        val (start, end) = getDateRange(date)  // hàm này đã có sẵn ✅
        return waterLogDao.getLogsBetween(start, end)
    }
    // ── HISTORY ───────────────────────────────────────────

    fun getLogsByDate(dateMs: Long): Flow<List<WaterLog>> {
        val (start, end) = getDayRange(dateMs)
        return waterLogDao.getLogsBetween(start, end)
    }

    fun getSummariesBetween(startDate: String, endDate: String) =
        dailySummaryDao.getSummariesBetween(startDate, endDate)

    // ── INSERT / UPDATE / DELETE ──────────────────────────

    suspend fun insertLog(amountMl: Int, note: String? = null) {
        val log = WaterLog(amountMl = amountMl, note = note)
        waterLogDao.insert(log)
        syncDailySummary(getTodayDateString())
    }

    suspend fun updateLog(waterLog: WaterLog) {
        waterLogDao.update(waterLog)
        val date = timestampToDateString(waterLog.timestamp)
        syncDailySummary(date)
    }

    suspend fun deleteLog(waterLog: WaterLog) {
        waterLogDao.delete(waterLog)
        val date = timestampToDateString(waterLog.timestamp)
        syncDailySummary(date)
    }

    suspend fun deleteLastLogToday(date: String) {
        val (start, end) = getDateRange(date)
        val logs = waterLogDao.getLogsBetween(start, end).first()
        val lastLog = logs.maxByOrNull { it.timestamp } ?: return
        waterLogDao.delete(lastLog)
        syncDailySummary(date)
    }
    // ── SYNC DAILY SUMMARY (logic cốt lõi) ───────────────

    private suspend fun syncDailySummary(date: String) {
        val (startMs, endMs) = getDateRange(date)

        val totalMl = waterLogDao.getTotalMlBetween(startMs, endMs).first()
        val recordCount = waterLogDao.getLogsBetween(startMs, endMs).first().size
        val goalMl = getActiveGoal()

        val summary = DailySummary(
            date = date,
            totalMl = totalMl,
            goalMl = goalMl,
            isGoalAchieved = totalMl >= goalMl,
            recordCount = recordCount
        )
        dailySummaryDao.insertOrUpdate(summary)
    }

    private suspend fun getActiveGoal(): Int {
        val profile = userProfileDao.getUserProfile().first()
        return profile?.customGoalMl ?: profile?.calculatedGoalMl ?: 2000
    }

    // ── DATE HELPERS ──────────────────────────────────────

    private fun getTodayRange(): Pair<Long, Long> {
        return getDayRange(System.currentTimeMillis())
    }

    private fun getDayRange(timestampMs: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0);      cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        val end = start + 24 * 60 * 60 * 1000 - 1
        return Pair(start, end)
    }

    private fun getDateRange(date: String): Pair<Long, Long> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayMs = sdf.parse(date)?.time ?: System.currentTimeMillis()
        return getDayRange(dayMs)
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(Date())
    }

    private fun timestampToDateString(timestamp: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(Date(timestamp))
    }
}