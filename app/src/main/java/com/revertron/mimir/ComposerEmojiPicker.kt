package com.revertron.mimir

import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatEditText
import androidx.preference.PreferenceManager

fun BaseChatActivity.showComposerEmojiPicker(edit: AppCompatEditText) {
    val prefs = PreferenceManager.getDefaultSharedPreferences(this)
    val recent = prefs.getString("custom_composer_recent", "").orEmpty().split('|').filter { it.isNotEmpty() }
    val groups = listOf(recent) + ComposerEmoji.categories
    val labels = arrayOf(R.string.custom_emoji_recent, R.string.custom_emoji_faces, R.string.custom_emoji_gestures,
        R.string.custom_emoji_symbols, R.string.custom_emoji_nature)
    val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val scroll = ScrollView(this).apply { addView(content) }
    val dialog = AlertDialog.Builder(this).setTitle(R.string.custom_emoji).setView(scroll)
        .setNegativeButton(android.R.string.cancel, null).create()
    for ((index, group) in groups.withIndex()) {
        if (group.isEmpty()) continue
        content.addView(TextView(this).apply { setText(labels[index]); setPadding(12, 12, 12, 4) })
        for (chunk in group.chunked(6)) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (emoji in chunk) {
                row.addView(TextView(this).apply {
                    text = emoji; textSize = 26f; gravity = Gravity.CENTER
                    minHeight = (48 * resources.displayMetrics.density).toInt()
                    isClickable = true; isFocusable = true; contentDescription = emoji
                    setOnClickListener {
                        val value = edit.text ?: return@setOnClickListener
                        val a = edit.selectionStart.takeIf { it >= 0 } ?: value.length
                        val b = edit.selectionEnd.takeIf { it >= 0 } ?: a
                        val start = minOf(a, b); val end = maxOf(a, b)
                        if (!ComposerEmoji.fits(value.toString(), start, end, emoji, resources.getInteger(R.integer.maxMessageLength))) {
                            showSnackbar(R.string.custom_emoji_limit); return@setOnClickListener
                        }
                        value.replace(start, end, emoji)
                        edit.setSelection(start + emoji.length)
                        prefs.edit().putString("custom_composer_recent", ComposerEmoji.recent(recent, emoji).joinToString("|")).apply()
                        dialog.dismiss()
                    }
                }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }
            repeat(6 - chunk.size) { row.addView(android.view.View(this), LinearLayout.LayoutParams(0, 1, 1f)) }
            content.addView(row)
        }
    }
    dialog.show()
}
