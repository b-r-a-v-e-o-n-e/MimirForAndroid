package com.revertron.mimir

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import androidx.preference.PreferenceManager

object ChatAppearance {
    private const val KEY = "yggchat.wallpaper"
    fun selected(context: Context): Int = PreferenceManager.getDefaultSharedPreferences(context).getInt(KEY, 0).coerceIn(0, 2)
    fun select(context: Context, value: Int) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putInt(KEY, value.coerceIn(0, 2)).apply()
    }
    fun drawable(context: Context): Drawable = when (selected(context)) {
        1 -> android.graphics.drawable.ColorDrawable(context.getColor(R.color.surface_app_bg))
        2 -> Grid(context)
        else -> requireNotNull(androidx.appcompat.content.res.AppCompatResources.getDrawable(context, R.drawable.custom_chat_background))
    }
    private class Grid(context: Context) : Drawable() {
        private val base = context.getColor(R.color.surface_app_bg)
        private val ink = context.getColor(R.color.surface_stroke)
        private val step = (28 * context.resources.displayMetrics.density).coerceAtLeast(1f)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = context.resources.displayMetrics.density }
        override fun draw(canvas: Canvas) {
            canvas.save()
            canvas.clipRect(bounds)
            canvas.drawColor(base)
            paint.color = ink
            var x = bounds.left.toFloat()
            while (x < bounds.right) { canvas.drawLine(x, bounds.top.toFloat(), x, bounds.bottom.toFloat(), paint); x += step }
            var y = bounds.top.toFloat()
            while (y < bounds.bottom) { canvas.drawLine(bounds.left.toFloat(), y, bounds.right.toFloat(), y, paint); y += step }
            canvas.restore()
        }
        override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
        override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }
        @Deprecated("Deprecated in Java") override fun getOpacity(): Int = PixelFormat.OPAQUE
    }
}
