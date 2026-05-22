package com.example.watertracker.util

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Handles per-app language switching via ContextWrapper (works on all API 24+).
 *
 * Usage:
 *  • Call [persist] to save the chosen language code.
 *  • Call [wrap] inside every Activity/Application's attachBaseContext.
 *  • Call Activity.recreate() after [persist] to apply immediately.
 */
object LocaleHelper {

    private const val PREFS_NAME   = "locale_prefs"
    private const val KEY_LANGUAGE = "pref_language"

    /** Sentinel code meaning "follow the device system locale". */
    const val LANG_SYSTEM = "system"

    /** Read saved language code, defaults to system locale language. */
    fun getLanguage(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
            ?: Locale.getDefault().language.ifEmpty { "en" }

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
     */
    fun wrap(context: Context): Context {
        val locale = buildLocale(getLanguage(context))
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    /**
     * Apply locale immediately to a running Activity's resources.
     * Used in the onboarding flow so subsequent screens reflect the chosen language
     * without needing to recreate the Activity.
     *
     * Note: updateConfiguration is deprecated but remains the only way to update
     * a running Activity's resources in-place on API 24+.
     */
    @Suppress("DEPRECATION")
    fun applyImmediate(activity: Activity, language: String) {
        val locale = buildLocale(language)
        Locale.setDefault(locale)
        val config = Configuration(activity.resources.configuration)
        config.setLocale(locale)
        activity.resources.updateConfiguration(config, activity.resources.displayMetrics)
    }

    /**
     * Resolves a language code to a [Locale].
     * [LANG_SYSTEM] and empty string both fall back to the device's default locale.
     */
    private fun buildLocale(language: String): Locale {
        val lang = if (language == LANG_SYSTEM || language.isEmpty())
            Locale.getDefault().language.ifEmpty { "en" }
        else language
        return Locale(lang)
    }
}
