package com.example.watertracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.watertracker.data.local.entity.DailySummary
import kotlinx.coroutines.flow.Flow

@Dao
interface DailySummaryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(summary: DailySummary)

    @Query("SELECT * FROM daily_summary WHERE date = :date")
    fun getSummaryByDate(date: String): Flow<DailySummary?>

    // History WEEK: lấy 7 ngày liên tiếp
    @Query("""
        SELECT * FROM daily_summary 
        WHERE date BETWEEN :startDate AND :endDate 
        ORDER BY date ASC
    """)
    fun getSummariesBetween(startDate: String, endDate: String): Flow<List<DailySummary>>

    // Setting Stats: đếm số ngày đạt mục tiêu
    @Query("SELECT COUNT(*) FROM daily_summary WHERE is_goal_achieved = 1")
    fun getTotalAchievedDays(): Flow<Int>

    // Setting Stats: tổng ml đã uống toàn bộ lịch sử
    @Query("SELECT COALESCE(SUM(total_ml), 0) FROM daily_summary")
    fun getTotalMlAllTime(): Flow<Int>

    // Achievement calendar: all dates where goal was achieved
    @Query("SELECT date FROM daily_summary WHERE is_goal_achieved = 1")
    fun getAllAchievedDates(): Flow<List<String>>
}