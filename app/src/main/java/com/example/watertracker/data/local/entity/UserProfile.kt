package com.example.watertracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(

    @PrimaryKey
    val id: Int = 1,

    @ColumnInfo(name = "gender")
    val gender: String = "",

    @ColumnInfo(name = "age")
    val age: Int = 0,

    @ColumnInfo(name = "weight")
    val weight: Float = 0f,

    @ColumnInfo(name = "activity_level")
    val activityLevel: String = "",

    @ColumnInfo(name = "climate")
    val climate: String = "",

    @ColumnInfo(name = "wake_up_time")
    val wakeUpTime: String = "07:00",

    @ColumnInfo(name = "bedtime")
    val bedtime: String = "22:00",

    @ColumnInfo(name = "breakfast_time")
    val breakfastTime: String = "07:30",

    @ColumnInfo(name = "lunch_time")
    val lunchTime: String = "12:00",

    @ColumnInfo(name = "dinner_time")
    val dinnerTime: String = "18:30",

    @ColumnInfo(name = "calculated_goal_ml")
    val calculatedGoalMl: Int = 2000,

    @ColumnInfo(name = "custom_goal_ml")
    val customGoalMl: Int? = null
)