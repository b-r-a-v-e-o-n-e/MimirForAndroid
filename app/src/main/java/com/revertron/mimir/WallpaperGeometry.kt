package com.revertron.mimir

/** Same scale for X/Y; never takes the keyboard or viewport height as input. */
internal fun wallpaperScale(density: Float, bitmapWidth: Int): Float {
    require(density > 0f && density.isFinite() && bitmapWidth > 0)
    // Denser tiling than before: the motifs stay readable but no longer look oversized.
    return 224f * density / bitmapWidth
}
