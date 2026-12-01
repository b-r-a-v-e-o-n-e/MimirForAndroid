package com.revertron.mimir

/** Same scale for X/Y; never takes the keyboard or viewport height as input. */
internal fun wallpaperScale(density: Float, bitmapWidth: Int): Float {
    require(density > 0f && density.isFinite() && bitmapWidth > 0)
    return 320f * density / bitmapWidth
}
