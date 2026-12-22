package com.nuvio.tv.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrimTransparentTransformationTest {

    @Test
    fun `finds the visible part`() {
        val pixels = IntArray(6 * 5)
        pixels[1 * 6 + 2] = 0xFFFFFFFF.toInt()
        pixels[3 * 6 + 4] = 0x80FF0000.toInt()
        pixels[4 * 6 + 5] = 0x05FFFFFF

        assertEquals(
            TrimTransparentTransformation.Bounds(left = 2, top = 1, width = 3, height = 3),
            TrimTransparentTransformation.opaqueBounds(pixels, 6, 5)
        )
    }

    @Test
    fun `reports a blank image`() {
        assertNull(TrimTransparentTransformation.opaqueBounds(IntArray(12), 4, 3))
    }
}
