package com.example.watertracker.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

/**
 * Handles per-app language switching via ContextWrapper (API 24+).
 *
 * Usage:
 *  • [persist]  – save the chosen language code (synchronous commit).
 *  • [wrap]     – call from every Activity/Application's attachBaseContext.
 *  • Restart the Activity with FLAG_ACTIVITY_CLEAR_TASK after [persist]
 *    for a guaranteed full reload of all strings and resources.
 */
object LocaleHelper {

    private const val PREFS_NAME   = "locale_prefs"
    private const val KEY_LANGUAGE = "pref_language"

    /** Sentinel code meaning "follow the device system locale". */
    const val LANG_SYSTEM = "system"

    /** Read saved language code. Returns [LANG_SYSTEM] if nothing is saved. */
    fun getLanguage(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
            ?: LANG_SYSTEM

    /**
     * Persist chosen language code to SharedPreferences.
     * Passing [LANG_SYSTEM] clears any saved preference, reverting to device locale.
     * Uses commit() (synchronous) so the value is guaranteed readable before the next
     * Activity's attachBaseContext fires.
     */
    fun persist(context: Context, language: String) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (language == LANG_SYSTEM) editor.remove(KEY_LANGUAGE)
        else editor.putString(KEY_LANGUAGE, language)
        editor.commit()
    }

    /**
     * Wraps [context] with a Configuration that has the saved locale applied.
     * Call this from attachBaseContext before passing to super.
     *
     * Key design decisions:
     * - The SYSTEM locale is read from the incoming [context] configuration
     *   BEFORE we override it, so "System default" always follows the device
     *   locale even after previous language switches changed Locale.getDefault().
     * - We still call Locale.setDefault() so that date formatters, NumberFormat,
     *   etc. also use the chosen locale within this process.
     */
    fun wrap(context: Context): Context {
        // Read the real device/system locale from the base context BEFORE wrapping.
        val systemLocale: Locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }

        val locale = resolveLocale(getLanguage(context), systemLocale)

        // Update JVM default so Java APIs (SimpleDateFormat, etc.) use the same locale.
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(android.os.LocaleList(locale))
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
        }
        return context.createConfigurationContext(config)
    }

    /**
     * Apply locale immediately to a running Activity's resources.
     * Used in the onboarding flow so subsequent screens reflect the chosen language
     * without needing to restart the Activity.
     *
     * Note: updateConfiguration is deprecated on API 25+. Where a full Activity
     * restart is possible (e.g. Settings language picker), prefer persisting the
     * language and restarting with FLAG_ACTIVITY_CLEAR_TASK instead.
     */
    @Suppress("DEPRECATION")
    fun applyImmediate(activity: android.app.Activity, language: String) {
        val systemLocale: Locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            activity.resources.configuration.locales[0]
        } else {
            activity.resources.configuration.locale
        }
        val locale = resolveLocale(language, systemLocale)
        Locale.setDefault(locale)
        val config = Configuration(activity.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(android.os.LocaleList(locale))
        } else {
            config.locale = locale
        }
        activity.resources.updateConfiguration(config, activity.resources.displayMetrics)
    }

    /**
     * Resolves a language code to a [Locale].
     * [LANG_SYSTEM] and empty string fall back to [systemLocale] (the real device
     * locale read before any wrapping happened).
     */
    private fun resolveLocale(language: String, systemLocale: Locale): Locale =
        if (language == LANG_SYSTEM || language.isEmpty()) systemLocale
        else Locale(language)
}
