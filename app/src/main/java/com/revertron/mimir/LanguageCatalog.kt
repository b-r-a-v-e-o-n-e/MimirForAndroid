package com.revertron.mimir

import java.util.Locale

/** UI languages, in stable picker order. Empty tag follows the system. */
object LanguageCatalog {
    val tags = arrayOf("", "en", "ru", "de", "zh-Hans", "bg", "cs", "sk", "hu", "tr", "ar", "vi", "ro", "sr", "el", "uk", "fr", "it")
    val names = arrayOf("English", "Русский", "Deutsch", "简体中文", "Български", "Čeština", "Slovenčina", "Magyar", "Türkçe", "العربية", "Tiếng Việt", "Română", "Српски", "Ελληνικά", "Українська", "Français", "Italiano")
    fun selectedIndex(currentTags: String): Int {
        val first = currentTags.substringBefore(',').trim()
        if (first.isEmpty()) return 0
        val exact = tags.indexOf(first)
        if (exact >= 0) return exact
        val language = Locale.forLanguageTag(first).language
        return tags.indexOfFirst { it.isNotEmpty() && Locale.forLanguageTag(it).language == language }.coerceAtLeast(0)
    }
}
