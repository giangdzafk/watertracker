package com.example.watertracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_summary")
data class DailySummary(

    @PrimaryKey
    @ColumnInfo(name = "date")
    val date: String,

    @ColumnInfo(name = "total_ml")
    val totalMl: Int = 0,

    @ColumnInfo(name = "goal_ml")
    val goalMl: Int,

    @ColumnInfo(name = "is_goal_achieved")
    val isGoalAchieved: Boolean = false,

    @ColumnInfo(name = "record_count")
    val recordCount: Int = 0
)