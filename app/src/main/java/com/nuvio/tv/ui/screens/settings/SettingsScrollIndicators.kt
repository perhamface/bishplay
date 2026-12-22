@file:OptIn(ExperimentalTvMaterial3Api::class)

package com.nuvio.tv.ui.screens.settings

import com.nuvio.tv.ui.components.bish.isBishTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.nuvio.tv.ui.theme.NuvioTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon

private const val INDICATOR_FADE_MS = 150
private val IndicatorIconSize = NuvioTheme.spacing.xxl
private val IndicatorEdgeInset = NuvioTheme.spacing.xxs

@Composable
internal fun BoxScope.SettingsVerticalScrollIndicators(
    state: ScrollableState,
    modifier: Modifier = Modifier,
    suppressBackward: Boolean = false,
    suppressForward: Boolean = false,
    forceBackward: Boolean = false,
    forceForward: Boolean = false
) {
    if (isBishTheme()) {
        // Arrows would sit on top of the row labels; a fade says the same without covering anything.
        val ground = NuvioTheme.colors.Background
        BishScrollFade(
            visible = (state.canScrollBackward || forceBackward) && !suppressBackward,
            alignment = Alignment.TopCenter,
            brush = remember(ground) { Brush.verticalGradient(listOf(ground, Color.Transparent)) },
            modifier = modifier
        )
        BishScrollFade(
            visible = (state.canScrollForward || forceForward) && !suppressForward,
            alignment = Alignment.BottomCenter,
            brush = remember(ground) { Brush.verticalGradient(listOf(Color.Transparent, ground)) },
            modifier = modifier
        )
        return
    }
    AnimatedVisibility(
        visible = (state.canScrollBackward || forceBackward) && !suppressBackward,
        modifier = modifier
            .align(Alignment.TopCenter)
            .padding(top = IndicatorEdgeInset),
        enter = fadeIn(animationSpec = tween(INDICATOR_FADE_MS)),
        exit = fadeOut(animationSpec = tween(INDICATOR_FADE_MS))
    ) {
        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = null,
            tint = NuvioTheme.colors.TextSecondary.copy(alpha = 0.55f),
            modifier = Modifier.size(IndicatorIconSize)
        )
    }
    AnimatedVisibility(
        visible = (state.canScrollForward || forceForward) && !suppressForward,
        modifier = modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = IndicatorEdgeInset),
        enter = fadeIn(animationSpec = tween(INDICATOR_FADE_MS)),
        exit = fadeOut(animationSpec = tween(INDICATOR_FADE_MS))
    ) {
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = NuvioTheme.colors.TextSecondary.copy(alpha = 0.55f),
            modifier = Modifier.size(IndicatorIconSize)
        )
    }
}

@Composable
internal fun BoxScope.SettingsHorizontalScrollIndicators(
    state: ScrollableState,
    modifier: Modifier = Modifier
) {
    if (isBishTheme()) {
        val ground = NuvioTheme.colors.Background
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        BishScrollFade(
            visible = state.canScrollBackward,
            alignment = Alignment.CenterStart,
            brush = remember(ground, rtl) {
                Brush.horizontalGradient(if (rtl) listOf(Color.Transparent, ground) else listOf(ground, Color.Transparent))
            },
            modifier = modifier
        )
        BishScrollFade(
            visible = state.canScrollForward,
            alignment = Alignment.CenterEnd,
            brush = remember(ground, rtl) {
                Brush.horizontalGradient(if (rtl) listOf(ground, Color.Transparent) else listOf(Color.Transparent, ground))
            },
            modifier = modifier
        )
        return
    }
    AnimatedVisibility(
        visible = state.canScrollBackward,
        modifier = modifier
            .align(Alignment.CenterStart)
            .padding(start = IndicatorEdgeInset),
        enter = fadeIn(animationSpec = tween(INDICATOR_FADE_MS)),
        exit = fadeOut(animationSpec = tween(INDICATOR_FADE_MS))
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = NuvioTheme.colors.TextSecondary.copy(alpha = 0.55f),
            modifier = Modifier.size(IndicatorIconSize)
        )
    }
    AnimatedVisibility(
        visible = state.canScrollForward,
        modifier = modifier
            .align(Alignment.CenterEnd)
            .padding(end = IndicatorEdgeInset),
        enter = fadeIn(animationSpec = tween(INDICATOR_FADE_MS)),
        exit = fadeOut(animationSpec = tween(INDICATOR_FADE_MS))
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = NuvioTheme.colors.TextSecondary.copy(alpha = 0.55f),
            modifier = Modifier.size(IndicatorIconSize)
        )
    }
}

private val FadeDepth = 34.dp

/** One edge fade. It covers its parent exactly, so it never changes the parent's own size. */
@Composable
private fun BoxScope.BishScrollFade(
    visible: Boolean,
    alignment: Alignment,
    brush: Brush,
    modifier: Modifier
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.matchParentSize(),
        enter = fadeIn(animationSpec = tween(INDICATOR_FADE_MS)),
        exit = fadeOut(animationSpec = tween(INDICATOR_FADE_MS))
    ) {
        val vertical = alignment == Alignment.TopCenter || alignment == Alignment.BottomCenter
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(alignment)
                    .then(
                        if (vertical) {
                            Modifier.fillMaxWidth().height(FadeDepth)
                        } else {
                            Modifier.fillMaxHeight().width(FadeDepth)
                        }
                    )
                    .background(brush)
            )
        }
    }
}
