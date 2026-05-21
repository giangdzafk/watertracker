package com.example.watertracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminder")
data class Reminder(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "type")
    val type: String,                       // "standard" / "interval" / "custom"

    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = false,

    @ColumnInfo(name = "start_time")
    val startTime: String = "07:00",

    @ColumnInfo(name = "end_time")
    val endTime: String = "22:00",

    @ColumnInfo(name = "interval_minutes")
    val intervalMinutes: Int? = null,       // null nếu type != "interval"

    @ColumnInfo(name = "sound")
    val sound: String = "default",

    @ColumnInfo(name = "is_vibrate")
    val isVibrate: Boolean = true,

    @ColumnInfo(name = "is_night_mute")
    val isNightMute: Boolean = true,

    @ColumnInfo(name = "is_smart_skip")
    val isSmartSkip: Boolean = false
)