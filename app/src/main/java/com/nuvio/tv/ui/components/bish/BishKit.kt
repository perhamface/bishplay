package com.nuvio.tv.ui.components.bish

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.tv.material3.Text
import com.nuvio.tv.domain.model.AppTheme
import com.nuvio.tv.ui.theme.BishPalette
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.theme.OutfitFamily

/** Surfaces and text shades used by the bishPLAY screens, on top of [BishPalette]. */
object BishInk {
    val panel = Color(0xFF211A2B)
    val card = Color(0xFF2E2638)
    val raised = Color(0xFF3A3244)
    val soft = Color(0xFFDCD6E4)
    val muted = Color(0xFFB7AFC3)

    /** Brand purple lifted enough to read as small text on ink. */
    val lilac = Color(0xFFB88FD9)
}

/** True while the bishPLAY theme is on; other themes keep Nuvio's own layouts. */
@Composable
@ReadOnlyComposable
fun isBishTheme(): Boolean = NuvioTheme.currentTheme == AppTheme.BISHPLAY

/** Outfit at the given size and weight, with tracking in em. */
fun bishText(
    size: TextUnit,
    weight: FontWeight = FontWeight.Black,
    tracking: Float = 0f,
    lineHeight: TextUnit = TextUnit.Unspecified
): TextStyle = TextStyle(
    fontFamily = OutfitFamily,
    fontSize = size,
    fontWeight = weight,
    letterSpacing = tracking.em,
    lineHeight = lineHeight
)

/**
 * The bishPLAY focus look: a slight tilt and lift, with an ink gap and a bright ring outside the
 * element. [cornerRadius] null means a pill or circle.
 */
@Composable
fun Modifier.bishFocus(
    focused: Boolean,
    cornerRadius: Dp? = null,
    ringColor: Color = BishPalette.yellow,
    gapColor: Color = BishPalette.ink,
    tilt: Float = -1f,
    scale: Float = 1.04f,
    ringWidth: Dp = 3.dp
): Modifier {
    val amount by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "bishFocus"
    )
    return this
        .zIndex(if (focused) 1f else 0f)
        .graphicsLayer {
            rotationZ = tilt * amount
            val s = 1f + (scale - 1f) * amount
            scaleX = s
            scaleY = s
        }
        .drawBehind {
            if (amount <= 0f) return@drawBehind
            val ring = ringWidth.toPx()
            val radius = cornerRadius?.toPx() ?: (minOf(size.width, size.height) / 2f)
            fun ringRect(color: Color, grow: Float) = drawRoundRect(
                color = color,
                topLeft = Offset(-grow, -grow),
                size = Size(size.width + grow * 2f, size.height + grow * 2f),
                cornerRadius = CornerRadius(radius + grow),
                alpha = amount
            )
            ringRect(ringColor, ring * 2f)
            ringRect(gapColor, ring)
        }
}

/** Small capsule label. [tilted] ones are the square-cornered, slightly rotated kind. */
@Composable
fun BishTag(
    text: String,
    background: Color,
    color: Color,
    modifier: Modifier = Modifier,
    tilted: Boolean = false,
    height: Dp = 20.dp,
    fontSize: TextUnit = 10.sp
) {
    Box(
        modifier = modifier
            .then(if (tilted) Modifier.rotate(-2f) else Modifier)
            .height(height)
            .background(background, if (tilted) RoundedCornerShape(5.dp) else CircleShape)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = bishText(fontSize, FontWeight.ExtraBold, tracking = 0.1f),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** The six-colour strip along the top edge of every bishPLAY screen. */
@Composable
fun BishStripe(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(StripeHeight)
            .drawBehind { drawBishStripe(size.height) }
    )
}

/**
 * [BishStripe] painted on a container's own top edge, for screens and panels with inner padding.
 * Drawn last, so scrolling content passes underneath it.
 */
internal fun Modifier.bishTopStripe(enabled: Boolean = true, height: Dp = StripeHeight): Modifier =
    if (enabled) {
        drawWithContent {
            drawContent()
            drawBishStripe(height.toPx())
        }
    } else {
        this
    }

/** Carries the stripe's first colour across the closed sidebar, so it runs the full width in Settings. */
internal fun Modifier.bishSettingsStripeStart(enabled: Boolean): Modifier =
    if (enabled) {
        drawBehind { drawRect(BishPalette.stripe.first(), size = Size(size.width, StripeHeight.toPx())) }
    } else {
        this
    }

private val StripeHeight = 7.dp

private fun DrawScope.drawBishStripe(height: Float) {
    val colors = BishPalette.stripe
    val segment = size.width / colors.size
    val slant = height * 2.1f
    clipRect(bottom = height) {
        colors.forEachIndexed { index, color ->
            val left = segment * index
            val right = if (index == colors.lastIndex) size.width + slant else segment * (index + 1)
            drawPath(
                path = Path().apply {
                    moveTo(left, 0f)
                    lineTo(right, 0f)
                    lineTo(right - slant, height)
                    lineTo(if (index == 0) 0f else left - slant, height)
                    close()
                },
                color = color
            )
        }
    }
}
