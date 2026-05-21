package com.example.watertracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminder")
data class Reminder(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "type")
    val type: String = "standard",           // "standard" / "interval" / "custom"

    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = false,

    @ColumnInfo(name = "start_time")
    val startTime: String = "07:00",         // wake / interval start

    @ColumnInfo(name = "end_time")
    val endTime: String = "23:00",           // sleep / interval end

    @ColumnInfo(name = "interval_minutes")
    val intervalMinutes: Int = 120,          // interval mode: every X minutes

    @ColumnInfo(name = "sound")
    val sound: String = "default",

    @ColumnInfo(name = "is_vibrate")
    val isVibrate: Boolean = true,

    @ColumnInfo(name = "is_night_mute")
    val isNightMute: Boolean = true,

    @ColumnInfo(name = "is_smart_skip")
    val isSmartSkip: Boolean = false,

    // ── v2 additions ──────────────────────────────────────────────────

    /** JSON array of StandardTime objects (standard & custom modes). */
    @ColumnInfo(name = "times_json")
    val timesJson: String = "[]",

    /** Stop sending reminders once daily goal is reached. */
    @ColumnInfo(name = "stop_on_goal")
    val stopOnGoal: Boolean = true,

    /** Minutes to skip the next reminder after logging a drink. */
    @ColumnInfo(name = "smart_skip_minutes")
    val smartSkipMinutes: Int = 60,

    /** Also send reminders on weekends. */
    @ColumnInfo(name = "is_weekend_mode")
    val isWeekendMode: Boolean = false
)
