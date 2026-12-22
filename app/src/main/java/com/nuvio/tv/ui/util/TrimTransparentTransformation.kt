package com.nuvio.tv.ui.util

import android.graphics.Bitmap
import coil3.size.Size
import coil3.transform.Transformation

/**
 * Cuts the fully transparent margin off a title logo. Many logos carry uneven blank space, which
 * makes them look indented or adrift when lined up with text.
 */
object TrimTransparentTransformation : Transformation() {

    override val cacheKey: String = "trim_transparent_v1"

    /** Alpha at or below this counts as blank, so faint shadows don't hold the margin open. */
    private const val MAX_BLANK_ALPHA = 12

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        if (!input.hasAlpha()) return input
        val w = input.width
        val h = input.height
        val pixels = IntArray(w * h)
        input.getPixels(pixels, 0, w, 0, 0, w, h)
        val bounds = opaqueBounds(pixels, w, h) ?: return input
        if (bounds.left == 0 && bounds.top == 0 && bounds.width == w && bounds.height == h) return input
        return Bitmap.createBitmap(input, bounds.left, bounds.top, bounds.width, bounds.height)
    }

    internal data class Bounds(val left: Int, val top: Int, val width: Int, val height: Int)

    /** The smallest rectangle holding every visible pixel, or null when nothing is visible. */
    internal fun opaqueBounds(pixels: IntArray, width: Int, height: Int): Bounds? {
        var left = width
        var top = height
        var right = -1
        var bottom = -1
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                if ((pixels[row + x] ushr 24) > MAX_BLANK_ALPHA) {
                    if (x < left) left = x
                    if (x > right) right = x
                    if (y < top) top = y
                    bottom = y
                }
            }
        }
        return if (right < 0) null else Bounds(left, top, right - left + 1, bottom - top + 1)
    }
}
