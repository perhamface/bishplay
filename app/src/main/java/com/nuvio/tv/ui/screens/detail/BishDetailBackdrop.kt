package com.nuvio.tv.ui.screens.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nuvio.tv.ui.theme.BishPalette
import kotlin.math.roundToInt

/** Where the slanted bar sits on the bishPLAY details page. */
internal object BishDetailGeometry {
    /** Room kept under the hero for the season tabs and episode strip, so both fit on one screen. */
    val episodeBandHeight = 188.dp

    /** Left edge of the bar at the top of the page, as a fraction of the width. */
    private const val BAR_TOP = 0.6146f

    /** How far the bar leans left for every pixel down. */
    private const val SLANT = 0.2593f

    private const val BAR_WIDTH = 0.0365f

    fun barEdge(width: Float, y: Float): Float = width * BAR_TOP - y * SLANT

    fun barWidth(width: Float): Float = width * BAR_WIDTH
}

/**
 * Lays the artwork out in the window right of the bar, so it is scaled and centred to what can be
 * seen, and moves it up with the page as the hero scrolls away.
 */
internal fun Modifier.bishDetailWindow(heroHeight: Dp, scrollPx: () -> Float): Modifier = this
    .layout { measurable, constraints ->
        val width = constraints.maxWidth
        val height = heroHeight.roundToPx().coerceAtMost(constraints.maxHeight)
        val left = BishDetailGeometry.barEdge(width.toFloat(), height.toFloat()).roundToInt().coerceIn(0, width)
        val placeable = measurable.measure(Constraints.fixed(width - left, height))
        layout(width, constraints.maxHeight) { placeable.placeRelative(left, 0) }
    }
    .graphicsLayer {
        translationY = -scrollPx()
        shape = BishDetailWindowShape
        clip = true
    }

private object BishDetailWindowShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        // The window starts at the bar's edge at the bottom of the hero; its top corner is further in.
        val inset = BishDetailGeometry.barEdge(0f, 0f) - BishDetailGeometry.barEdge(0f, size.height)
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
 * Ink panel, shards and yellow bar over the artwork (or trailer), with solid ink under the hero.
 * It scrolls with the page, so the rows further down sit on plain ink.
 */
@Composable
internal fun BishDetailShards(
    heroHeight: Dp,
    hasEpisodeBand: Boolean,
    ink: Color,
    scrollPx: () -> Float,
    alpha: () -> Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha() }
            .drawBehind {
                val w = size.width
                val heroH = heroHeight.toPx().coerceAtMost(size.height)
                val scroll = scrollPx()
                val rtl = layoutDirection == LayoutDirection.Rtl
                val bar = BishDetailGeometry.barWidth(w)
                fun edge(y: Float) = BishDetailGeometry.barEdge(w, y)
                fun shape(points: List<Offset>) = Path().apply {
                    points.forEachIndexed { index, p ->
                        val x = if (rtl) w - p.x else p.x
                        if (index == 0) moveTo(x, p.y) else lineTo(x, p.y)
                    }
                    close()
                }

                if (scroll < heroH) {
                    translate(top = -scroll) {
                        drawPath(
                            shape(listOf(Offset(0f, 0f), Offset(edge(0f) + 1f, 0f), Offset(edge(heroH) + 1f, heroH), Offset(0f, heroH))),
                            ink
                        )
                        val pinkTip = (w * 0.225f).coerceAtMost(heroH * 0.62f)
                        drawPath(
                            shape(listOf(Offset(edge(0f) - w * 0.0885f, 0f), Offset(edge(0f) + 1f, 0f), Offset(edge(pinkTip) + 1f, pinkTip))),
                            BishPalette.pink
                        )
                        if (!hasEpisodeBand) {
                            drawPath(
                                shape(listOf(
                                    Offset(edge(heroH) - w * 0.073f, heroH),
                                    Offset(edge(heroH) + 1f, heroH),
                                    Offset(edge(heroH * 0.75f) + 1f, heroH * 0.75f)
                                )),
                                BishPalette.teal
                            )
                        }
                        drawPath(
                            shape(listOf(
                                Offset(edge(0f), 0f),
                                Offset(edge(0f) + bar, 0f),
                                Offset(edge(heroH) + bar, heroH),
                                Offset(edge(heroH), heroH)
                            )),
                            BishPalette.yellow
                        )
                    }
                }
                val below = (heroH - scroll).coerceAtLeast(0f)
                if (below < size.height) {
                    drawRect(color = ink, topLeft = Offset(0f, below), size = Size(w, size.height - below))
                }
            }
    )
}
