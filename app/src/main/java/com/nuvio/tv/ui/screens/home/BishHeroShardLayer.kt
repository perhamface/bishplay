package com.nuvio.tv.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.nuvio.tv.ui.theme.BishPalette

/**
 * bishPLAY hero overlay, drawn over the backdrop in place of Nuvio's soft gradient.
 *
 * A solid panel covers the left of the backdrop and ends in a slanted coloured bar, with
 * faceted shards beside the bar. The artwork only shows to the right of the bar, as in the
 * bishPLAY mockups. The panel is ink rather than a bright colour because the title usually
 * arrives as a logo image (most are white), which needs a dark ground.
 */
@Composable
internal fun BishHeroShardLayer(
    bgColor: Color,
    isFullScreen: () -> Boolean,
    modifier: Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val fullScreen = isFullScreen()

            // Left edge of the bar at the top and bottom of the box, as a fraction of its width.
            // The full-screen backdrop spans the whole screen; the default one starts about a
            // quarter of the way in, so its bar sits further left within the box.
            val barTop = if (fullScreen) 0.60f else 0.40f
            val barBottom = if (fullScreen) 0.48f else 0.24f
            val barWidth = if (fullScreen) 0.032f else 0.044f

            fun px(f: Float): Float = if (isRtl) w - w * f else w * f
            fun shape(vararg points: Pair<Float, Float>): Path = Path().apply {
                points.forEachIndexed { index, (fx, fy) ->
                    if (index == 0) moveTo(px(fx), h * fy) else lineTo(px(fx), h * fy)
                }
                close()
            }
            // The bar's left edge at a given height (fy from 0 at the top to 1 at the bottom).
            fun edge(fy: Float): Float = barTop + (barBottom - barTop) * fy

            val panel = shape(0f to 0f, barTop to 0f, barBottom to 1f, 0f to 1f)
            val shardPink = shape(barTop - 0.15f to 0f, barTop to 0f, edge(0.42f) to 0.42f)
            val shardTeal = shape(edge(0.55f) - 0.09f to 1f, barBottom to 1f, edge(0.72f) to 0.72f)
            val bar = shape(
                barTop to 0f,
                barTop + barWidth to 0f,
                barBottom + barWidth to 1f,
                barBottom to 1f
            )

            val bottomStripStartY = h * if (fullScreen) 0.64f else 0.82f
            val bottomFade = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.40f to bgColor.copy(alpha = 0.35f),
                    0.75f to bgColor.copy(alpha = 0.75f),
                    1.0f to bgColor
                ),
                startY = bottomStripStartY,
                endY = h
            )

            onDrawBehind {
                drawPath(panel, bgColor)
                drawPath(shardPink, BishPalette.pink)
                drawPath(shardTeal, BishPalette.teal)
                drawPath(bar, BishPalette.yellow)
                drawRect(
                    brush = bottomFade,
                    topLeft = Offset(0f, bottomStripStartY),
                    size = Size(w, h - bottomStripStartY)
                )
            }
        }
    )
}
