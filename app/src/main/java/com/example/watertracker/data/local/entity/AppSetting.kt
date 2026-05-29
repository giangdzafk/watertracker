package com.example.watertracker.data.local.entity

import androidx.room. *
import androidx.room.PrimaryKey

@Entity(tableName = "app_setting")
data class AppSetting(

    @PrimaryKey
    val id: Int = 1,

    @ColumnInfo(name = "volume_unit")
    val volumeUnit: String = "ml",          // "ml" hoặc "oz"

    @ColumnInfo(name = "weight_unit")
    val weightUnit: String = "kg",          // "kg" hoặc "lbs"

    @ColumnInfo(name = "language")
    val language: String = "vi",
    @ColumnInfo(name = "time_format")
    val timeFormat: String = "system",

    @ColumnInfo(name = "first_day_of_week")
    val firstDayOfWeek: Int = 2,

    @ColumnInfo(name = "day_starts_at")
    val dayStartsAt: String = "00:00",

    @ColumnInfo(name = "is_onboarding_done")
    val isOnboardingDone: Boolean = false,

    @ColumnInfo(name = "is_notification_granted")
    val isNotificationGranted: Boolean = false,

    // ── Sounds & Vibration ────────────────────────────────
    @ColumnInfo(name = "vibration_enabled")
    val vibrationEnabled: Boolean = true,

    @ColumnInfo(name = "sound_enabled")
    val soundEnabled: Boolean = true,

    @ColumnInfo(name = "sound_name")
    val soundName: String = "Water drop 2",

    @ColumnInfo(name = "sound_volume")
    val soundVolume: Int = 80
)