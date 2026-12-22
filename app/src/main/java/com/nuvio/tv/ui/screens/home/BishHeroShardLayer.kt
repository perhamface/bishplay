package com.nuvio.tv.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.nuvio.tv.ui.theme.BishPalette
import kotlin.math.roundToInt

/** Where the bishPLAY hero bar sits, as fractions of the hero box's width. */
internal object BishHeroGeometry {
    /** Left edge of the bar at the top of the box. */
    fun barTop(fullScreen: Boolean): Float = if (fullScreen) 0.60f else 0.40f

    /** Left edge of the bar at the bottom of the box. */
    fun barBottom(fullScreen: Boolean): Float = if (fullScreen) 0.48f else 0.24f

    fun barWidth(fullScreen: Boolean): Float = if (fullScreen) 0.032f else 0.044f
}

/**
 * Limits the hero backdrop to the window right of the bishPLAY bar, so the artwork is scaled
 * and centred to what is actually visible rather than to the whole hero box.
 */
internal fun Modifier.bishHeroWindow(isFullScreen: () -> Boolean): Modifier = this
    .layout { measurable, constraints ->
        if (!constraints.hasBoundedWidth || !constraints.hasBoundedHeight) {
            val placeable = measurable.measure(constraints)
            return@layout layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
        }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val left = (width * BishHeroGeometry.barBottom(isFullScreen())).roundToInt().coerceIn(0, width)
        val placeable = measurable.measure(Constraints.fixed(width - left, height))
        layout(width, height) { placeable.placeRelative(left, 0) }
    }
    .graphicsLayer {
        val fullScreen = isFullScreen()
        val top = BishHeroGeometry.barTop(fullScreen)
        val bottom = BishHeroGeometry.barBottom(fullScreen)
        shape = BishWindowShape((top - bottom) / (1f - bottom))
        clip = true
    }

/** The window's slanted leading edge follows the bar: [topInsetFraction] of its width at the top, none at the bottom. */
private data class BishWindowShape(private val topInsetFraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val inset = size.width * topInsetFraction
        val path = Path().apply {
            if (layoutDirection == LayoutDirection.Rtl) {
                moveTo(0f, 0f)
                lineTo(size.width - inset, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
            } else {
                moveTo(inset, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
            }
            close()
        }
        return Outline.Generic(path)
    }
}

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
            val barTop = BishHeroGeometry.barTop(fullScreen)
            val barBottom = BishHeroGeometry.barBottom(fullScreen)
            val barWidth = BishHeroGeometry.barWidth(fullScreen)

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
