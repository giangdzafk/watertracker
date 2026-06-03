package com.example.watertracker.ui.reminder

import android.content.Context
import androidx.annotation.StringRes
import com.example.watertracker.R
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

    /**
     * Returns the time's display label in the current app locale.
     * Standard times (identified by their stable [id]) are looked up via string
     * resources so they translate when the user changes language.
     * Custom times have an empty label; fall back to the stored [label] field.
     */
    fun localizedLabel(context: Context): String = when (id) {
        "after_wake_up"    -> context.getString(R.string.time_after_wake_up)
        "before_breakfast" -> context.getString(R.string.time_before_breakfast)
        "after_breakfast"  -> context.getString(R.string.time_after_breakfast)
        "before_lunch"     -> context.getString(R.string.time_before_lunch)
        "after_lunch"      -> context.getString(R.string.time_after_lunch)
        "before_dinner"    -> context.getString(R.string.time_before_dinner)
        "after_dinner"     -> context.getString(R.string.time_after_dinner)
        "before_sleep"     -> context.getString(R.string.time_before_sleep)
        else               -> label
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

        /**
         * 12 preset times from 06:30 → 23:00 every 90 min.
         * First and last are unselected by default (10 selected).
         */
        val CUSTOM_DEFAULTS = listOf(
            StandardTime("ct_0630", "", 6,  30, isEnabled = false),
            StandardTime("ct_0800", "", 8,   0, isEnabled = true),
            StandardTime("ct_0930", "", 9,  30, isEnabled = true),
            StandardTime("ct_1100", "", 11,  0, isEnabled = true),
            StandardTime("ct_1230", "", 12, 30, isEnabled = true),
            StandardTime("ct_1400", "", 14,  0, isEnabled = true),
            StandardTime("ct_1530", "", 15, 30, isEnabled = true),
            StandardTime("ct_1700", "", 17,  0, isEnabled = true),
            StandardTime("ct_1830", "", 18, 30, isEnabled = true),
            StandardTime("ct_2000", "", 20,  0, isEnabled = true),
            StandardTime("ct_2130", "", 21, 30, isEnabled = true),
            StandardTime("ct_2300", "", 23,  0, isEnabled = false),
        )

        /** Like [listFromJson] but falls back to [CUSTOM_DEFAULTS] for empty JSON. */
        fun listFromCustomJson(json: String): List<StandardTime> {
            if (json == "[]" || json.isBlank()) return CUSTOM_DEFAULTS
            return try {
                val arr = JSONArray(json)
                if (arr.length() == 0) CUSTOM_DEFAULTS
                else (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
            } catch (e: Exception) {
                CUSTOM_DEFAULTS
            }
        }
    }
}

enum class ReminderMode(
    val key: String,
    @StringRes val displayNameRes: Int,
    @StringRes val descriptionRes: Int
) {
    STANDARD("standard", R.string.reminder_mode_standard, R.string.reminder_mode_standard_desc),
    INTERVAL("interval", R.string.reminder_mode_interval, R.string.reminder_mode_interval_desc),
    CUSTOM  ("custom",   R.string.reminder_mode_custom,   R.string.reminder_mode_custom_desc);

    companion object {
        fun from(key: String) = entries.firstOrNull { it.key == key } ?: STANDARD
    }
}
