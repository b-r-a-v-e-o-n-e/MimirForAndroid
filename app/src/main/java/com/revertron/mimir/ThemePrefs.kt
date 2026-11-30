package com.revertron.mimir

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager

object ThemePrefs {
    private const val PREF_THEME_DARK = "custom_theme_dark"

    fun apply(context: Context) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val mode = if (!prefs.contains(PREF_THEME_DARK)) AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        else if (prefs.getBoolean(PREF_THEME_DARK, false)) AppCompatDelegate.MODE_NIGHT_YES
        else AppCompatDelegate.MODE_NIGHT_NO
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun isDark(context: Context): Boolean =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    fun toggle(context: Context) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean(PREF_THEME_DARK, !isDark(context)).apply()
        apply(context)
    }
}
