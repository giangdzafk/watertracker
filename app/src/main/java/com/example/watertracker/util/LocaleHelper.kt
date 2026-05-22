package com.example.watertracker.util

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

    private const val PREFS_NAME  = "locale_prefs"
    private const val KEY_LANGUAGE = "pref_language"

    /** Read saved language code, defaults to system locale language. */
    fun getLanguage(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
            ?: Locale.getDefault().language.ifEmpty { "en" }

    /** Persist chosen language code to SharedPreferences. */
    fun persist(context: Context, language: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_LANGUAGE, language).apply()
    }

    /**
     * Wraps [context] with a Configuration that has the saved locale applied.
     * Call this from attachBaseContext before passing to super.
     */
    fun wrap(context: Context): Context {
        val lang   = getLanguage(context)
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }
}
