package com.nuvio.tv.ui.components.bish

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonBorder
import androidx.tv.material3.ButtonColors
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ButtonScale
import androidx.tv.material3.ButtonShape
import androidx.tv.material3.Card
import androidx.tv.material3.CardBorder
import androidx.tv.material3.CardColors
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.CardScale
import androidx.tv.material3.CardShape
import androidx.tv.material3.ClickableSurfaceBorder
import androidx.tv.material3.ClickableSurfaceColors
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ClickableSurfaceScale
import androidx.tv.material3.ClickableSurfaceShape
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.IconButton
import androidx.tv.material3.IconButtonDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Switch
import androidx.tv.material3.SwitchColors
import androidx.tv.material3.SwitchDefaults
import androidx.tv.material3.Text
import com.nuvio.tv.ui.theme.BishPalette

/*
 * Drop-in versions of the TV widgets Nuvio's menus are built from. In other themes they pass
 * straight through. In bishPLAY, focus is always the same: a yellow surface with ink content.
 *
 * Import them under the widget's own name, e.g. `import ...bish.BishAwareCard as Card`.
 */

private val RowCorner = 12.dp

private fun shapeFor(corner: Dp?): Shape = if (corner == null) CircleShape else RoundedCornerShape(corner)

/**
 * [bishCorner] null draws a pill or circle. [bishFill] false keeps the card's own colours on focus and
 * only rings it, for colour swatches. [bishSelected] marks the option in use in purple.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun BishAwareCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    shape: CardShape = CardDefaults.shape(),
    colors: CardColors = CardDefaults.colors(),
    scale: CardScale = CardDefaults.scale(),
    border: CardBorder = CardDefaults.border(),
    interactionSource: MutableInteractionSource? = null,
    bishCorner: Dp? = RowCorner,
    bishRing: Boolean = false,
    bishFill: Boolean = true,
    bishSelected: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!isBishTheme()) {
        Card(
            onClick = onClick,
            modifier = modifier,
            onLongClick = onLongClick,
            shape = shape,
            colors = colors,
            scale = scale,
            border = border,
            interactionSource = interactionSource,
            content = content
        )
        return
    }
    var focused by remember { mutableStateOf(false) }
    val filled = focused && bishFill
    Card(
        onClick = onClick,
        modifier = modifier
            .then(
                if (bishRing) {
                    Modifier.bishFocus(
                        focused = focused,
                        cornerRadius = bishCorner,
                        ringColor = BishPalette.white,
                        tilt = -0.4f,
                        scale = 1.01f,
                        ringWidth = 2.dp
                    )
                } else {
                    Modifier
                }
            )
            .onFocusChanged { focused = it.isFocused },
        onLongClick = onLongClick,
        shape = CardDefaults.shape(shapeFor(bishCorner)),
        colors = if (bishSelected && !filled) {
            CardDefaults.colors(containerColor = BishPalette.purple, contentColor = BishPalette.white)
        } else if (filled) {
            CardDefaults.colors(
                containerColor = BishPalette.yellow,
                contentColor = BishPalette.ink,
                focusedContainerColor = BishPalette.yellow,
                focusedContentColor = BishPalette.ink,
                pressedContainerColor = BishPalette.yellow,
                pressedContentColor = BishPalette.ink
            )
        } else {
            colors
        },
        scale = CardDefaults.scale(focusedScale = 1f, pressedScale = 1f),
        border = when {
            filled || bishSelected ->
                CardDefaults.border(border = Border.None, focusedBorder = Border.None, pressedBorder = Border.None)
            focused -> {
                val ring = Border(border = BorderStroke(3.dp, BishPalette.yellow), shape = shapeFor(bishCorner))
                CardDefaults.border(border = ring, focusedBorder = ring, pressedBorder = ring)
            }
            else -> border
        },
        interactionSource = interactionSource
    ) {
        BishFocusedContent(focused = filled, selected = bishSelected) { content() }
    }
}

@Composable
private fun focusedButtonColors(): ButtonColors = ButtonDefaults.colors(
    containerColor = BishPalette.yellow,
    contentColor = BishPalette.ink,
    focusedContainerColor = BishPalette.yellow,
    focusedContentColor = BishPalette.ink,
    pressedContainerColor = BishPalette.yellow,
    pressedContentColor = BishPalette.ink
)

@Composable
private fun plainButtonColors(): ButtonColors = ButtonDefaults.colors(
    containerColor = BishInk.raised,
    contentColor = BishPalette.white,
    disabledContainerColor = BishInk.card,
    disabledContentColor = BishInk.muted
)

@Composable
private fun Modifier.buttonFocus(focused: Boolean): Modifier = bishFocus(
    focused = focused,
    ringColor = BishPalette.white,
    scale = 1.02f,
    ringWidth = 2.dp
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun BishAwareButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    scale: ButtonScale = ButtonDefaults.scale(),
    shape: ButtonShape = ButtonDefaults.shape(),
    colors: ButtonColors? = null,
    border: ButtonBorder = ButtonDefaults.border(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    if (!isBishTheme()) {
        Button(
            onClick = onClick,
            modifier = modifier,
            onLongClick = onLongClick,
            enabled = enabled,
            scale = scale,
            shape = shape,
            colors = colors ?: ButtonDefaults.colors(),
            border = border,
            contentPadding = contentPadding,
            content = content
        )
        return
    }
    var focused by remember { mutableStateOf(false) }
    val filled = focused && enabled
    val stretch = remember { ButtonStretch() }
    Button(
        onClick = onClick,
        modifier = modifier
            .layout { measurable, constraints ->
                stretch.fixedWidth = constraints.hasFixedWidth
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
            .buttonFocus(filled)
            .onFocusChanged { focused = it.isFocused },
        onLongClick = onLongClick,
        enabled = enabled,
        scale = ButtonDefaults.scale(focusedScale = 1f, pressedScale = 0.98f),
        shape = ButtonDefaults.shape(shape = CircleShape),
        colors = if (filled) focusedButtonColors() else colors ?: plainButtonColors(),
        border = if (filled) {
            ButtonDefaults.border(border = Border.None, focusedBorder = Border.None, pressedBorder = Border.None)
        } else {
            border
        },
        contentPadding = contentPadding
    ) {
        Row(
            modifier = Modifier.layout { measurable, constraints ->
                val filling = stretch.fixedWidth && constraints.hasBoundedWidth
                val placeable = measurable.measure(
                    if (filling) constraints.copy(minWidth = constraints.maxWidth) else constraints
                )
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BishFocusedContent(filled) { content() }
        }
    }
}

/** Whether a button was given a set width. Its own surface drops that, which leaves the label at one side. */
private class ButtonStretch {
    var fixedWidth = false
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun BishAwareIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    scale: ButtonScale = IconButtonDefaults.scale(),
    shape: ButtonShape = IconButtonDefaults.shape(),
    colors: ButtonColors = IconButtonDefaults.colors(),
    border: ButtonBorder = IconButtonDefaults.border(),
    content: @Composable BoxScope.() -> Unit
) {
    if (!isBishTheme()) {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            onLongClick = onLongClick,
            enabled = enabled,
            scale = scale,
            shape = shape,
            colors = colors,
            border = border,
            content = content
        )
        return
    }
    var focused by remember { mutableStateOf(false) }
    val filled = focused && enabled
    IconButton(
        onClick = onClick,
        modifier = modifier.buttonFocus(filled).onFocusChanged { focused = it.isFocused },
        onLongClick = onLongClick,
        enabled = enabled,
        scale = IconButtonDefaults.scale(focusedScale = 1f, pressedScale = 0.98f),
        shape = IconButtonDefaults.shape(shape = CircleShape),
        colors = if (filled) focusedButtonColors() else colors,
        border = if (filled) {
            IconButtonDefaults.border(border = Border.None, focusedBorder = Border.None, pressedBorder = Border.None)
        } else {
            border
        }
    ) {
        BishFocusedContent(filled) { content() }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun BishAwareSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: ClickableSurfaceShape = ClickableSurfaceDefaults.shape(),
    colors: ClickableSurfaceColors = ClickableSurfaceDefaults.colors(),
    scale: ClickableSurfaceScale = ClickableSurfaceDefaults.scale(),
    border: ClickableSurfaceBorder = ClickableSurfaceDefaults.border(),
    bishCorner: Dp? = RowCorner,
    bishFill: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    if (!isBishTheme()) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            scale = scale,
            border = border,
            content = content
        )
        return
    }
    var focused by remember { mutableStateOf(false) }
    val filled = focused && bishFill
    Surface(
        onClick = onClick,
        modifier = modifier
            .bishFocus(
                focused = filled,
                cornerRadius = bishCorner,
                ringColor = BishPalette.white,
                tilt = 0f,
                scale = 1f,
                ringWidth = 2.dp
            )
            .onFocusChanged { focused = it.isFocused },
        shape = ClickableSurfaceDefaults.shape(shapeFor(bishCorner)),
        colors = if (filled) {
            ClickableSurfaceDefaults.colors(
                containerColor = BishPalette.yellow,
                contentColor = BishPalette.ink,
                focusedContainerColor = BishPalette.yellow,
                focusedContentColor = BishPalette.ink,
                pressedContainerColor = BishPalette.yellow,
                pressedContentColor = BishPalette.ink
            )
        } else {
            colors
        },
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f, pressedScale = 1f),
        border = if (filled) {
            ClickableSurfaceDefaults.border(border = Border.None, focusedBorder = Border.None, pressedBorder = Border.None)
        } else {
            border
        }
    ) {
        BishFocusedContent(filled) { content() }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun BishAwareSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors()
) {
    if (isBishTheme() && onCheckedChange == null) {
        BishToggle(checked = checked, enabled = enabled, modifier = modifier)
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
            colors = colors
        )
    }
}

/** On is lime, off is a quiet outline. Turns ink when it sits on a focused, yellow row. */
@Composable
internal fun BishToggle(checked: Boolean, enabled: Boolean = true, modifier: Modifier = Modifier) {
    val onYellow = LocalBishFocused.current
    val position by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(140),
        label = "bishToggle"
    )
    val track = when {
        checked && onYellow -> BishPalette.ink
        checked -> BishPalette.lime
        onYellow -> BishPalette.ink.copy(alpha = 0.24f)
        else -> BishInk.raised
    }
    val knob = when {
        checked && onYellow -> BishPalette.lime
        checked || onYellow -> BishPalette.ink
        else -> BishInk.muted
    }
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .size(width = 44.dp, height = 24.dp)
            .background(track, CircleShape),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = 4.dp + 20.dp * position)
                .size(16.dp)
                .background(knob, CircleShape)
        )
    }
}

/** The two-part bishPLAY title: plain [lead], then [word] on a tilted block. */
@Composable
internal fun BishMenuHeading(
    lead: String,
    word: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: TextUnit = 24.sp
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (lead.isNotBlank()) {
            Text(
                text = lead,
                style = bishText(size, tracking = -0.02f),
                color = BishPalette.white,
                maxLines = 1,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        Box(
            modifier = Modifier
                .rotate(-2f)
                .background(color, RoundedCornerShape(6.dp))
                .padding(horizontal = 9.dp, vertical = 1.dp)
        ) {
            Text(
                text = word,
                style = bishText(size * 0.92f, tracking = -0.02f),
                color = if (color == BishPalette.purple) BishPalette.white else BishPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Small spaced-out label above a group of rows. */
@Composable
internal fun BishGroupLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = bishText(10.sp, androidx.compose.ui.text.font.FontWeight.ExtraBold, tracking = 0.18f),
        color = BishInk.lilac,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
