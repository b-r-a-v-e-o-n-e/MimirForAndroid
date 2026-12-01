package com.revertron.mimir

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Shader
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.ScrollView
import androidx.appcompat.app.AlertDialog
import androidx.preference.PreferenceManager

object ChatAppearance {
    private const val KEY = "yggchat.wallpaper"
    private val titles = intArrayOf(R.string.ygg_wallpaper_doodles, R.string.ygg_wallpaper_plain,
        R.string.ygg_wallpaper_grid, R.string.ygg_wallpaper_circuit, R.string.ygg_wallpaper_orbit,
        R.string.ygg_wallpaper_botanical, R.string.ygg_wallpaper_contours,
        R.string.ygg_wallpaper_freeform, R.string.ygg_wallpaper_bold, R.string.ygg_wallpaper_squiggles, R.string.ygg_wallpaper_winter, R.string.ygg_wallpaper_social, R.string.ygg_wallpaper_floral, R.string.ygg_wallpaper_rhythm, R.string.ygg_wallpaper_cosmic)
    fun selected(context: Context): Int = PreferenceManager.getDefaultSharedPreferences(context).getInt(KEY, 0).coerceIn(0, titles.lastIndex)
    fun select(context: Context, value: Int) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putInt(KEY, value.coerceIn(0, titles.lastIndex)).apply()
    }
    fun drawable(context: Context, choice: Int = selected(context)): Drawable {
        if (choice == 1) return ColorDrawable(context.getColor(R.color.surface_app_bg))
        if (choice == 2) return Grid(context)
        val dark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val id = when (choice) {
            3 -> if (dark) R.drawable.ygg_circuit_dark else R.drawable.ygg_circuit_light
            4 -> if (dark) R.drawable.ygg_orbit_dark else R.drawable.ygg_orbit_light
            5 -> if (dark) R.drawable.ygg_botanical_dark else R.drawable.ygg_botanical_light
            6 -> if (dark) R.drawable.ygg_contours_dark else R.drawable.ygg_contours_light
            7 -> if (dark) R.drawable.ygg_freeform_dark else R.drawable.ygg_freeform_light
            8 -> if (dark) R.drawable.ygg_bold_dark else R.drawable.ygg_bold_light
            9 -> if (dark) R.drawable.ygg_squiggles_dark else R.drawable.ygg_squiggles_light
            10 -> if (dark) R.drawable.ygg_winter_dark else R.drawable.ygg_winter_light
            11 -> if (dark) R.drawable.ygg_social_dark else R.drawable.ygg_social_light
            12 -> if (dark) R.drawable.ygg_floral_dark else R.drawable.ygg_floral_light
            13 -> if (dark) R.drawable.ygg_rhythm_dark else R.drawable.ygg_rhythm_light
            14 -> if (dark) R.drawable.ygg_cosmic_dark else R.drawable.ygg_cosmic_light
            else -> if (dark) R.drawable.custom_chat_wallpaper_dark else R.drawable.custom_chat_wallpaper_light
        }
        return Tile(context, id)
    }
    // All dimensions are dp-based, not viewport-based. IME resize changes the clip only.
    private class Tile(context: Context, id: Int) : Drawable() {
        private val bitmap = requireNotNull(BitmapFactory.decodeResource(context.resources, id, BitmapFactory.Options().apply { inScaled = false }))
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        init {
            val scale = wallpaperScale(context.resources.displayMetrics.density, bitmap.width)
            paint.shader = BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
                setLocalMatrix(Matrix().apply { setScale(scale, scale) })
            }
        }
        override fun draw(canvas: Canvas) {
            val save = canvas.save()
            canvas.clipRect(bounds)
            canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
            canvas.drawRect(0f, 0f, bounds.width().toFloat(), bounds.height().toFloat(), paint)
            canvas.restoreToCount(save)
        }
        override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
        override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }
        @Deprecated("Deprecated in Java") override fun getOpacity(): Int = PixelFormat.OPAQUE
    }
    private class Grid(context: Context) : Drawable() {
        private val base = context.getColor(R.color.surface_app_bg)
        private val ink = context.getColor(R.color.surface_stroke)
        private val step = (28 * context.resources.displayMetrics.density).coerceAtLeast(1f)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = context.resources.displayMetrics.density }
        override fun draw(canvas: Canvas) {
            val save = canvas.save(); canvas.clipRect(bounds); canvas.drawColor(base); paint.color = ink
            var x = bounds.left.toFloat()
            while (x < bounds.right) { canvas.drawLine(x, bounds.top.toFloat(), x, bounds.bottom.toFloat(), paint); x += step }
            var y = bounds.top.toFloat()
            while (y < bounds.bottom) { canvas.drawLine(bounds.left.toFloat(), y, bounds.right.toFloat(), y, paint); y += step }
            canvas.restoreToCount(save)
        }
        override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
        override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }
        @Deprecated("Deprecated in Java") override fun getOpacity(): Int = PixelFormat.OPAQUE
    }
    fun showPicker(activity: Activity) {
        val density = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val list = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(12)) }
        val scroll = ScrollView(activity).apply { addView(list) }
        var choice = selected(activity)
        val controls = mutableListOf<RadioButton>()
        for (index in titles.indices) {
            val row = LinearLayout(activity).apply { gravity = android.view.Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(5), 0, dp(5)) }
            val radio = RadioButton(activity).apply { setText(titles[index]); isChecked = index == choice }
            controls.add(radio)
            val sample = View(activity).apply { background = drawable(activity, index); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
            fun choose() { choice = index; controls.forEachIndexed { i, b -> b.isChecked = i == index } }
            radio.setOnClickListener { choose() }; sample.setOnClickListener { choose() }
            row.addView(radio, LinearLayout.LayoutParams(0, dp(64), 1f)); row.addView(sample, LinearLayout.LayoutParams(dp(104), dp(64)))
            list.addView(row)
        }
        AlertDialog.Builder(activity).setTitle(R.string.ygg_wallpaper).setView(scroll)
            .setNegativeButton(android.R.string.cancel, null).setPositiveButton(android.R.string.ok) { _, _ -> select(activity, choice) }.show()
    }
}
