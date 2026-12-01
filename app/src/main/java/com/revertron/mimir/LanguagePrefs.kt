package com.revertron.mimir

import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** Per-app locale; AppCompat stores it on API <=32 and uses LocaleManager on API >=33. */
object LanguagePrefs {


    fun showPicker(activity: AppCompatActivity) {
        val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        var selected = LanguageCatalog.selectedIndex(current)
        val labels = arrayOf(activity.getString(R.string.ygg_language_system), *LanguageCatalog.names)
        AlertDialog.Builder(activity).setTitle(R.string.ygg_language)
            .setSingleChoiceItems(labels, selected) { _, i -> selected = i }
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val next = LanguageCatalog.tags[selected]
                if (current != next) AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
            }.show()
    }
}
