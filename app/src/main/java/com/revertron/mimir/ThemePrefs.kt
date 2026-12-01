package com.revertron.mimir

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager

object ThemePrefs {
    private const val PREF_THEME_DARK = "custom_theme_dark"

    fun apply(context: Context) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDark(context)) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    fun isDark(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_THEME_DARK, true)

    fun toggle(context: Context): Boolean {
        val next = !isDark(context)
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean(PREF_THEME_DARK, next).apply()
        apply(context)
        return next
    }
}
