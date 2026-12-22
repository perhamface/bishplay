package com.nuvio.tv.ui.screens.detail

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.transformations
import com.nuvio.tv.ui.util.TrimTransparentTransformation
import com.nuvio.tv.R
import com.nuvio.tv.core.tracking.TrackingRatingState
import com.nuvio.tv.domain.model.ContentType
import com.nuvio.tv.domain.model.EpisodeShuffleSettings
import com.nuvio.tv.domain.model.MDBListRatings
import com.nuvio.tv.domain.model.Meta
import com.nuvio.tv.domain.model.NextToWatch
import com.nuvio.tv.domain.model.isSeriesWithWatchableEpisodes
import com.nuvio.tv.domain.model.isWatchedAsOneItem
import com.nuvio.tv.ui.components.MDBListRatingsRow
import com.nuvio.tv.ui.components.SynopsisDescription
import com.nuvio.tv.ui.components.bish.BishInk
import com.nuvio.tv.ui.components.bish.BishTag
import com.nuvio.tv.ui.components.bish.bishFocus
import com.nuvio.tv.ui.components.bish.bishText
import com.nuvio.tv.ui.theme.BishPalette
import com.nuvio.tv.ui.theme.NuvioMotion
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.util.localizedGenreLabel
import com.nuvio.tv.ui.util.rememberLongPressKeyTracker
import com.nuvio.tv.ui.util.rememberRawSvgPainter
import java.util.Locale

private val HERO_TEXT_WIDTH = 424.dp

/** Height of the hero at rest: short enough to show the episode strip when the title has one. */
@Composable
internal fun bishDetailHeroHeight(hasEpisodeBand: Boolean) =
    (LocalConfiguration.current.screenHeightDp.dp -
        if (hasEpisodeBand) BishDetailGeometry.episodeBandHeight else 0.dp)
        // Phones are shorter than a TV: keep room for the text and let the episodes scroll in.
        .coerceAtLeast(340.dp)

@Composable
internal fun BishHeroContent(
    meta: Meta,
    nextToWatch: NextToWatch?,
    hasEpisodeBand: Boolean,
    onPlayClick: () -> Unit,
    isPlayEnabled: Boolean,
    onPlayLongPress: (() -> Unit)?,
    isInLibrary: Boolean,
    onToggleLibrary: () -> Unit,
    onLibraryLongPress: () -> Unit,
    isWatched: Boolean,
    isWatchedPending: Boolean,
    onToggleWatched: () -> Unit,
    ratingState: TrackingRatingState,
    onRateClick: () -> Unit,
    trailerAvailable: Boolean,
    onTrailerClick: () -> Unit,
    showRandomEpisodeButton: Boolean,
    episodeShuffle: EpisodeShuffleSettings,
    shuffleActionPending: Boolean,
    onRandomEpisodeClick: () -> Unit,
    randomEpisodeFocusRequester: FocusRequester?,
    hideLogoDuringTrailer: Boolean,
    mdbListRatings: MDBListRatings?,
    mdbListRatingOrder: List<String>,
    hideMetaInfoImdb: Boolean,
    tmdbRating: Float?,
    isTrailerPlaying: Boolean,
    playButtonFocusRequester: FocusRequester?,
    restorePlayFocusToken: Int,
    onHeroActionFocused: () -> Unit,
    onPlayFocusRestored: () -> Unit,
    onShowFullDescription: () -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val restHeight = bishDetailHeroHeight(hasEpisodeBand)
    val heroHeight by animateDpAsState(
        targetValue = if (isTrailerPlaying) screenHeight else restHeight,
        animationSpec = tween(600),
        label = "bishHeroHeight"
    )
    var synopsisTruncated by remember(meta.id, meta.description) { mutableStateOf(false) }
    val synopsisFocusRequester = remember { FocusRequester() }
    val upFromActions = if (synopsisTruncated) synopsisFocusRequester else FocusRequester.Cancel

    Box(modifier = Modifier.fillMaxWidth().height(heroHeight)) {
        // Full-screen trailer: just the title, small, in the corner.
        AnimatedVisibility(
            visible = isTrailerPlaying && !hideLogoDuringTrailer,
            enter = fadeIn(tween(600)),
            exit = fadeOut(tween(200)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = NuvioTheme.spacing.xxxl, bottom = NuvioTheme.spacing.xl)
        ) {
            Column {
                BishTitle(meta = meta, modifier = Modifier.width(220.dp).height(56.dp))
                Text(
                    text = stringResource(R.string.hero_press_back_trailer),
                    style = bishText(12.sp, FontWeight.SemiBold),
                    color = BishInk.muted,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = !isTrailerPlaying,
            enter = EnterTransition.None,
            exit = ExitTransition.None
        ) {
            val contentAlpha by transition.animateFloat(
                transitionSpec = { tween(NuvioMotion.tokens.durations.overlay) },
                label = "bishHeroAlpha"
            ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
            Column(
                modifier = Modifier
                    .height(restHeight)
                    .padding(start = NuvioTheme.spacing.xxxl, top = 22.dp, bottom = 16.dp)
                    .graphicsLayer {
                        alpha = contentAlpha
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo_wordmark),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterStart,
                    modifier = Modifier.height(24.dp).width(135.dp)
                )
                Spacer(modifier = Modifier.height(if (hasEpisodeBand) 18.dp else 64.dp))
                BishFacts(
                    meta = meta,
                    imdbRating = meta.imdbRating.takeUnless { hideMetaInfoImdb },
                    tmdbRating = tmdbRating,
                    modifier = Modifier.width(HERO_TEXT_WIDTH)
                )
                Spacer(modifier = Modifier.height(12.dp))
                BishTitle(
                    meta = meta,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = if (hasEpisodeBand) 92.dp else 128.dp)
                        .width(360.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                meta.description?.takeIf { it.isNotBlank() }?.let { description ->
                    SynopsisDescription(
                        description = description,
                        onShowFullDescription = onShowFullDescription,
                        modifier = Modifier.width(HERO_TEXT_WIDTH),
                        maxLines = if (hasEpisodeBand) 3 else 5,
                        focusRequester = synopsisFocusRequester,
                        upFocusRequester = FocusRequester.Cancel,
                        downFocusRequester = playButtonFocusRequester,
                        onFocused = onHeroActionFocused,
                        onTruncationChanged = { synopsisTruncated = it },
                        textStyle = bishText(12.5.sp, FontWeight.Medium, lineHeight = 17.5.sp),
                        textColor = BishInk.soft,
                        showReadMore = false
                    )
                }
                if (mdbListRatings?.isEmpty() == false) {
                    Spacer(modifier = Modifier.height(6.dp))
                    MDBListRatingsRow(ratings = mdbListRatings, order = mdbListRatingOrder, iconSize = 18.dp)
                } else {
                    BishCredits(meta = meta, modifier = Modifier.width(HERO_TEXT_WIDTH).padding(top = 6.dp))
                }
                Spacer(modifier = Modifier.height(if (hasEpisodeBand) 19.dp else 24.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Extra buttons need the room, so the labelled pills shrink to icons.
                    val compact = ratingState.isAvailable || showRandomEpisodeButton
                    BishHeroButton(
                        text = if (isPlayEnabled) {
                            nextToWatch?.displayText ?: stringResource(R.string.hero_play)
                        } else {
                            stringResource(R.string.playback_unavailable)
                        },
                        painter = rememberRawSvgPainter(rawIconRes = R.raw.ic_player_play),
                        contentDescription = stringResource(R.string.hero_play),
                        onClick = onPlayClick,
                        onLongPress = onPlayLongPress,
                        enabled = isPlayEnabled,
                        focusRequester = playButtonFocusRequester,
                        restoreFocusToken = restorePlayFocusToken,
                        upFocusRequester = upFromActions,
                        onFocused = {
                            onHeroActionFocused()
                            onPlayFocusRestored()
                        }
                    )
                    val libraryLabel = stringResource(
                        if (isInLibrary) R.string.hero_remove_from_library else R.string.hero_add_to_library
                    )
                    BishHeroButton(
                        text = if (compact) null else stringResource(R.string.bish_library),
                        icon = if (isInLibrary) Icons.Default.Check else null,
                        painter = if (isInLibrary) null else rememberRawSvgPainter(rawIconRes = R.raw.library_add_plus),
                        contentDescription = libraryLabel,
                        onClick = onToggleLibrary,
                        onLongPress = onLibraryLongPress,
                        upFocusRequester = upFromActions,
                        iconTint = if (isInLibrary) BishPalette.lime else null,
                        onFocused = onHeroActionFocused
                    )
                    if (trailerAvailable) {
                        BishHeroButton(
                            text = if (compact) null else stringResource(R.string.bish_trailer),
                            painter = if (compact) rememberRawSvgPainter(rawIconRes = R.raw.trailer_play_button) else null,
                            contentDescription = stringResource(R.string.hero_play_trailer),
                            onClick = onTrailerClick,
                            upFocusRequester = upFromActions,
                            onFocused = onHeroActionFocused
                        )
                    }
                    if (meta.isWatchedAsOneItem() || meta.isSeriesWithWatchableEpisodes()) {
                        BishHeroButton(
                            icon = if (isWatched) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = stringResource(
                                if (isWatched) R.string.hero_mark_unwatched else R.string.hero_mark_watched
                            ),
                            onClick = onToggleWatched,
                            enabled = !isWatchedPending,
                            upFocusRequester = upFromActions,
                            iconTint = if (isWatched) BishPalette.lime else null,
                            onFocused = onHeroActionFocused
                        )
                    }
                    if (ratingState.isAvailable) {
                        RatingActionButton(
                            rating = ratingState.rating,
                            onClick = onRateClick,
                            onFocused = onHeroActionFocused
                        )
                    }
                    if (showRandomEpisodeButton) {
                        BishHeroButton(
                            icon = if (episodeShuffle.enabled) Icons.Default.Stop else Icons.Default.Shuffle,
                            contentDescription = stringResource(
                                if (episodeShuffle.enabled) R.string.shuffle_stop else R.string.random_episode_title
                            ),
                            onClick = { if (!shuffleActionPending) onRandomEpisodeClick() },
                            focusRequester = randomEpisodeFocusRequester,
                            upFocusRequester = upFromActions,
                            onFocused = onHeroActionFocused
                        )
                    }
                }
            }
        }
    }
}

/** The title's logo art, or its name in big type when there is none. */
@Composable
private fun BishTitle(meta: Meta, modifier: Modifier) {
    val context = LocalContext.current
    var logoFailed by remember(meta.logo) { mutableStateOf(false) }
    val logoRequest = remember(context, meta.logo) {
        meta.logo?.takeIf { it.isNotBlank() }?.let {
            ImageRequest.Builder(context)
                .data(it)
                .transformations(TrimTransparentTransformation)
                .crossfade(true)
                .build()
        }
    }
    Box(modifier = modifier, contentAlignment = Alignment.BottomStart) {
        if (logoRequest != null && !logoFailed) {
            AsyncImage(
                model = logoRequest,
                contentDescription = meta.name,
                onError = { logoFailed = true },
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomStart
            )
        } else {
            val size = when {
                meta.name.length <= 14 -> 48.sp
                meta.name.length <= 26 -> 38.sp
                else -> 30.sp
            }
            Text(
                text = meta.name,
                style = bishText(size, FontWeight.Black, tracking = -0.045f, lineHeight = size * 0.95f),
                color = BishPalette.white,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BishFacts(meta: Meta, imdbRating: Float?, tmdbRating: Float?, modifier: Modifier) {
    val context = LocalContext.current
    val isSeries = meta.type == ContentType.SERIES || meta.type == ContentType.TV
    val typeLabel = stringResource(if (isSeries) R.string.bish_series else R.string.bish_film)
    val runtime = remember(meta.runtime) { meta.runtime?.let { formatRuntime(it) } }
    val genres = remember(meta.genres) {
        meta.genres.take(2).map { localizedGenreLabel(context, it).uppercase(Locale.getDefault()) }
    }
    val rating = when {
        imdbRating != null -> String.format(Locale.US, "%.1f", imdbRating)
        tmdbRating != null -> String.format(Locale.US, "%.1f", tmdbRating)
        else -> null
    }
    val facts = buildList {
        add(typeLabel)
        meta.releaseInfo?.trim()?.takeIf { it.isNotBlank() }?.let { add(it) }
        meta.ageRating?.trim()?.takeIf { it.isNotBlank() }?.let { add(it) }
        runtime?.takeIf { it.isNotBlank() }?.let { add(it.uppercase(Locale.getDefault())) }
        rating?.let { add("★ $it") }
        addAll(genres)
    }.take(6)
    val swatches = listOf(
        BishInk.card to BishPalette.white,
        BishPalette.lime to BishPalette.ink,
        BishPalette.orange to BishPalette.ink,
        BishPalette.yellow to BishPalette.ink,
        BishPalette.teal to BishPalette.ink,
        BishPalette.pink to BishPalette.ink
    )
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        facts.forEachIndexed { index, fact ->
            val (background, color) = swatches[index % swatches.size]
            BishTag(text = fact, background = background, color = color)
        }
    }
}

@Composable
private fun BishCredits(meta: Meta, modifier: Modifier) {
    val cast = remember(meta.castMembers, meta.cast) {
        (meta.castMembers.map { it.name }.ifEmpty { meta.cast }).filter { it.isNotBlank() }.take(3)
    }
    val line = when {
        cast.isNotEmpty() -> stringResource(R.string.bish_starring, cast.joinToString(", "))
        meta.director.isNotEmpty() -> stringResource(R.string.hero_director, meta.director.take(2).joinToString(", "))
        else -> return
    }
    Text(
        text = line.uppercase(Locale.getDefault()),
        style = bishText(10.sp, FontWeight.Bold, tracking = 0.04f),
        color = BishInk.muted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/** Pill (with [text]) or round icon button that turns yellow, tilts and gains a ring on focus. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun BishHeroButton(
    contentDescription: String,
    onClick: () -> Unit,
    text: String? = null,
    icon: ImageVector? = null,
    painter: Painter? = null,
    onLongPress: (() -> Unit)? = null,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    restoreFocusToken: Int = 0,
    upFocusRequester: FocusRequester = FocusRequester.Cancel,
    iconTint: Color? = null,
    onFocused: () -> Unit = {}
) {
    var focused by remember { mutableStateOf(false) }
    var longPressTriggered by remember { mutableStateOf(false) }
    val longPressKeyTracker = rememberLongPressKeyTracker()

    LaunchedEffect(restoreFocusToken) {
        if (restoreFocusToken > 0 && focusRequester != null) {
            focusRequester.requestFocusAfterFrames()
        }
    }

    Button(
        onClick = {
            if (longPressTriggered) longPressTriggered = false else onClick()
        },
        enabled = enabled,
        modifier = Modifier
            .height(38.dp)
            .then(if (text == null) Modifier.width(38.dp) else Modifier)
            .bishFocus(focused = focused, ringColor = BishPalette.white)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .onPreviewKeyEvent { event ->
                val native = event.nativeKeyEvent
                val isSelect = native.keyCode == AndroidKeyEvent.KEYCODE_DPAD_CENTER ||
                    native.keyCode == AndroidKeyEvent.KEYCODE_ENTER ||
                    native.keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER
                if (native.action == AndroidKeyEvent.ACTION_DOWN && native.repeatCount == 0 && isSelect) {
                    longPressTriggered = false
                }
                if (!enabled || onLongPress == null) return@onPreviewKeyEvent false
                if (native.keyCode == AndroidKeyEvent.KEYCODE_MENU) {
                    if (native.action == AndroidKeyEvent.ACTION_DOWN && native.repeatCount == 0) onLongPress()
                    return@onPreviewKeyEvent true
                }
                val handled = longPressKeyTracker.handle(
                    native,
                    { code ->
                        code == AndroidKeyEvent.KEYCODE_DPAD_CENTER ||
                            code == AndroidKeyEvent.KEYCODE_ENTER ||
                            code == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER
                    }
                ) {
                    longPressTriggered = true
                    onLongPress()
                }
                if (handled && native.action == AndroidKeyEvent.ACTION_UP) longPressTriggered = false
                handled
            }
            .focusProperties { up = upFocusRequester }
            .semantics { if (text == null) this.contentDescription = contentDescription },
        shape = ButtonDefaults.shape(shape = CircleShape),
        scale = ButtonDefaults.scale(scale = 1f, focusedScale = 1f, pressedScale = 0.97f),
        colors = ButtonDefaults.colors(
            containerColor = BishInk.card,
            contentColor = BishPalette.white,
            focusedContainerColor = BishPalette.yellow,
            focusedContentColor = BishPalette.ink,
            pressedContainerColor = BishPalette.yellow,
            pressedContentColor = BishPalette.ink,
            disabledContainerColor = BishInk.panel,
            disabledContentColor = BishInk.muted
        ),
        contentPadding = if (text == null) PaddingValues(0.dp) else PaddingValues(horizontal = 16.dp)
    ) {
        Row(
            modifier = if (text == null) Modifier.fillMaxSize() else Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)
        ) {
            val tint = if (iconTint != null && !focused) iconTint else null
            val iconModifier = Modifier.size(if (text == null) 18.dp else 14.dp)
            when {
                painter != null && tint != null -> Icon(painter, null, iconModifier, tint)
                painter != null -> Icon(painter, null, iconModifier)
                icon != null && tint != null -> Icon(icon, null, iconModifier, tint)
                icon != null -> Icon(icon, null, iconModifier)
            }
            if (text != null) {
                Text(
                    text = text.uppercase(Locale.getDefault()),
                    style = bishText(13.sp, FontWeight.Black, tracking = 0.06f),
                    maxLines = 1
                )
            }
        }
    }
}
