package com.example.watertracker.ui.reminder

import org.json.JSONArray
import org.json.JSONObject

data class StandardTime(
    val id: String,
    val label: String,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true
) {
    /** "07:00 AM" */
    fun toDisplayString(): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val h = when {
            hour == 0  -> 12
            hour > 12  -> hour - 12
            else       -> hour
        }
        return "%02d:%02d %s".format(h, minute, amPm)
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("label", label)
        put("hour", hour)
        put("minute", minute)
        put("isEnabled", isEnabled)
    }

    companion object {
        fun fromJson(o: JSONObject) = StandardTime(
            id        = o.getString("id"),
            label     = o.getString("label"),
            hour      = o.getInt("hour"),
            minute    = o.getInt("minute"),
            isEnabled = o.optBoolean("isEnabled", true)
        )

        fun listToJson(times: List<StandardTime>): String =
            JSONArray().also { arr -> times.forEach { arr.put(it.toJson()) } }.toString()

        fun listFromJson(json: String): List<StandardTime> {
            if (json == "[]" || json.isBlank()) return DEFAULTS
            return try {
                val arr = JSONArray(json)
                (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
            } catch (e: Exception) {
                DEFAULTS
            }
        }

        val DEFAULTS = listOf(
            StandardTime("after_wake_up",    "After Wake-up",      7,  0),
            StandardTime("before_breakfast", "Before Breakfast",   8,  0),
            StandardTime("after_breakfast",  "After Breakfast",    8, 30),
            StandardTime("before_lunch",     "Before Lunch",      11,  0),
            StandardTime("after_lunch",      "After Lunch",       13,  0),
            StandardTime("before_dinner",    "Before Dinner",     18,  0),
            StandardTime("after_dinner",     "After Dinner",      20,  0),
            StandardTime("before_sleep",     "Before Sleep",      23, 40),
        )
    }
}

enum class ReminderMode(val key: String, val displayName: String, val description: String) {
    STANDARD("standard", "Standard", "Remind at meal & activity times"),
    INTERVAL("interval", "Interval", "Remind at a fixed interval"),
    CUSTOM  ("custom",   "Custom",   "Set your own reminder times");

    companion object {
        fun from(key: String) = entries.firstOrNull { it.key == key } ?: STANDARD
    }
}
