package com.example.watertracker.data.local.dao

import androidx.room.*
import com.example.watertracker.data.local.entity.WaterLog
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterLogDao {

    // ── INSERT / UPDATE / DELETE ──────────────────────────

    @Insert
    suspend fun insert(waterLog: WaterLog): Long        // trả về id vừa insert

    @Update
    suspend fun update(waterLog: WaterLog)

    @Delete
    suspend fun delete(waterLog: WaterLog)

    // ── TODAY SCREEN ──────────────────────────────────────

    // Tổng ml uống trong khoảng thời gian (dùng cho Today: từ đầu ngày → hiện tại)
    @Query("""
        SELECT COALESCE(SUM(amount_ml), 0) 
        FROM water_log 
        WHERE timestamp BETWEEN :startMs AND :endMs
    """)
    fun getTotalMlBetween(startMs: Long, endMs: Long): Flow<Int>

    // ── HISTORY DAY ───────────────────────────────────────

    // Toàn bộ record trong 1 ngày, sắp xếp theo giờ uống
    @Query("""
        SELECT * FROM water_log 
        WHERE timestamp BETWEEN :startMs AND :endMs 
        ORDER BY timestamp ASC
    """)
    fun getLogsBetween(startMs: Long, endMs: Long): Flow<List<WaterLog>>

    // ── DELETE BY ID (History → swipe xoá) ───────────────

    @Query("DELETE FROM water_log WHERE id = :logId")
    suspend fun deleteById(logId: Int)
}