package com.nuvio.tv.ui.components.bish

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.nuvio.tv.ui.theme.BishPalette
import com.nuvio.tv.ui.theme.LocalNuvioColors
import com.nuvio.tv.ui.theme.LocalNuvioExtendedColors
import com.nuvio.tv.ui.theme.NuvioColorScheme
import com.nuvio.tv.ui.theme.NuvioContentPalette
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.theme.ThemeColors
import com.nuvio.tv.ui.theme.toExtendedColors

/**
 * Colour roles inside bishPLAY menus: yellow marks focus only, so main actions are teal and the
 * option in use is purple.
 */
private val MenuPalette = ThemeColors.BishPlay.copy(
    secondary = BishPalette.teal,
    secondaryVariant = BishPalette.teal,
    onSecondary = BishPalette.ink,
    onSecondaryVariant = BishPalette.ink,
    selected = BishPalette.purple,
    onSelected = BishPalette.white,
    content = NuvioContentPalette(
        primary = BishInk.lilac,
        onPrimary = BishPalette.ink,
        textSecondary = BishInk.muted,
        textTertiary = Color(0xFF978DA5),
        textDisabled = Color(0xFF6E6579),
        border = BishInk.raised,
        success = BishPalette.lime
    )
)

/** The same roles for whatever sits on a focused, yellow surface: ink on yellow. */
private val FocusedPalette = MenuPalette.copy(
    secondary = BishPalette.ink,
    secondaryVariant = BishPalette.ink,
    // Labels on a main action stay ink: its own fill has been swapped for the yellow one.
    onSecondary = BishPalette.ink,
    onSecondaryVariant = BishPalette.ink,
    selected = BishPalette.ink,
    onSelected = BishPalette.ink,
    accentGradient = listOf(BishPalette.ink),
    focusRing = BishPalette.ink,
    focusRingGradient = listOf(BishPalette.ink),
    focusBackground = BishPalette.ink.copy(alpha = 0.14f),
    background = BishPalette.ink.copy(alpha = 0.14f),
    backgroundElevated = BishPalette.ink.copy(alpha = 0.2f),
    backgroundCard = BishPalette.ink.copy(alpha = 0.14f),
    surface = BishPalette.ink.copy(alpha = 0.14f),
    surfaceVariant = BishPalette.ink.copy(alpha = 0.2f),
    field = BishPalette.ink.copy(alpha = 0.14f),
    content = NuvioContentPalette(
        primary = BishPalette.ink,
        onPrimary = BishPalette.ink,
        textPrimary = BishPalette.ink,
        textSecondary = BishPalette.ink.copy(alpha = 0.8f),
        textTertiary = BishPalette.ink.copy(alpha = 0.68f),
        textDisabled = BishPalette.ink.copy(alpha = 0.45f),
        border = BishPalette.ink.copy(alpha = 0.35f),
        error = Color(0xFF9C1C12),
        warning = Color(0xFF7A3E00),
        success = Color(0xFF2B5A12)
    )
)

/** The same roles on the purple of the option in use, where muted greys would be too faint. */
private val SelectedPalette = MenuPalette.copy(
    secondary = BishPalette.white,
    secondaryVariant = BishPalette.white,
    focusBackground = BishPalette.ink.copy(alpha = 0.32f),
    background = BishPalette.ink.copy(alpha = 0.32f),
    backgroundElevated = BishPalette.ink.copy(alpha = 0.32f),
    backgroundCard = BishPalette.ink.copy(alpha = 0.32f),
    content = NuvioContentPalette(
        primary = BishPalette.white,
        onPrimary = BishPalette.ink,
        textSecondary = BishPalette.white.copy(alpha = 0.86f),
        textTertiary = BishPalette.white.copy(alpha = 0.76f),
        border = BishPalette.white.copy(alpha = 0.3f)
    )
)

private val SelectedColors = NuvioColorScheme(SelectedPalette)
private val SelectedExtendedColors = SelectedColors.toExtendedColors()
private val FocusedColors = NuvioColorScheme(FocusedPalette)
private val FocusedExtendedColors = FocusedColors.toExtendedColors()

/** True for content drawn on a focused, yellow surface. */
val LocalBishFocused = staticCompositionLocalOf { false }

/** Gives a menu or settings screen the bishPLAY colour roles. Does nothing in other themes. */
@Composable
fun BishMenuTheme(content: @Composable () -> Unit) {
    if (!isBishTheme() || LocalBishFocused.current) {
        content()
        return
    }
    val base = NuvioTheme.colors
    val pureBlack = base.Background == Color.Black
    val pureBlackSurfaces = pureBlack && base.BackgroundCard == Color.Black
    val scheme = remember(pureBlack, pureBlackSurfaces) {
        NuvioColorScheme(MenuPalette, amoledMode = pureBlack, amoledSurfacesMode = pureBlackSurfaces)
    }
    CompositionLocalProvider(
        LocalNuvioColors provides scheme,
        LocalNuvioExtendedColors provides remember(scheme) { scheme.toExtendedColors() },
        content = content
    )
}

/** Turns theme colours dark for content on a focused, yellow surface, so existing rows stay readable. */
@Composable
internal fun BishFocusedContent(focused: Boolean, selected: Boolean = false, content: @Composable () -> Unit) {
    // One provider for both states: swapping the structure on focus would rebuild the content.
    CompositionLocalProvider(
        LocalBishFocused provides (focused || LocalBishFocused.current),
        LocalNuvioColors provides when {
            focused -> FocusedColors
            selected -> SelectedColors
            else -> NuvioTheme.colors
        },
        LocalNuvioExtendedColors provides when {
            focused -> FocusedExtendedColors
            selected -> SelectedExtendedColors
            else -> NuvioTheme.extendedColors
        },
        content = content
    )
}
