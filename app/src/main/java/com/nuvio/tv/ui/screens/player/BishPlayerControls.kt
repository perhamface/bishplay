package com.nuvio.tv.ui.screens.player

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Toc
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Forward30
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.nuvio.tv.R
import com.nuvio.tv.data.local.InternalPlayerEngine
import com.nuvio.tv.domain.model.StreamBadge
import com.nuvio.tv.ui.components.bish.BishInk
import com.nuvio.tv.ui.components.bish.BishStripe
import com.nuvio.tv.ui.components.bish.BishTag
import com.nuvio.tv.ui.components.bish.bishFocus
import com.nuvio.tv.ui.components.bish.bishText
import com.nuvio.tv.ui.screens.stream.bishResolutionLabel
import com.nuvio.tv.ui.theme.BishPalette
import com.nuvio.tv.ui.util.localizeEpisodeTitle
import com.nuvio.tv.ui.util.rememberRawSvgPainter
import java.util.Locale

/** Space the bishPLAY control band takes at the bottom; buttons above it sit clear of this. */
internal val BishPlayerBandClearance: Dp = 146.dp

/** The same for the slimmer band shown while skipping with the controls hidden. */
internal fun bishSeekBandClearance(hasChapterLine: Boolean): Dp = if (hasChapterLine) 106.dp else 84.dp

private val BandColor = BishPalette.ink.copy(alpha = 0.9f)
private val SideMargin = 40.dp
private const val FORWARD_MS = 30_000L
private const val BACK_MS = -10_000L

/** Everything the control row can do; the same actions Nuvio's own row offers. */
internal class BishPlayerActions(
    val onPlayPause: () -> Unit,
    val onPlayNextEpisode: () -> Unit,
    val onShowChapters: () -> Unit,
    val onShowEpisodes: () -> Unit,
    val onShowSources: () -> Unit,
    val onShowParty: (() -> Unit)?,
    val onShowAudio: () -> Unit,
    val onShowSubtitles: () -> Unit,
    val onToggleSubtitles: () -> Unit,
    val onShowSpeed: () -> Unit,
    val onShowDiscTitles: () -> Unit,
    val onToggleAspectRatio: () -> Unit,
    val onSwitchEngine: () -> Unit,
    val onReportIssue: () -> Unit,
    val onToggleMore: () -> Unit,
    val onOpenExternal: (() -> Unit)?,
    val onShowStreamInfo: () -> Unit,
    val onResetHideTimer: () -> Unit,
    val onHideControls: () -> Unit
)

@Composable
internal fun BishPlayerControls(
    uiState: PlayerUiState,
    playerBadges: List<StreamBadge>,
    viewModel: PlayerViewModel,
    actions: BishPlayerActions,
    playPauseFocusRequester: FocusRequester,
    progressBarFocusRequester: FocusRequester,
    streamInfoFocusRequester: FocusRequester,
    progressBarUpFocusRequester: FocusRequester?,
    partyActive: Boolean,
    reportCodeVisible: Boolean,
    onBandClearanceChanged: (Float) -> Unit
) {
    val gapPx = with(LocalDensity.current) { 12.dp.toPx() }
    val isLive = uiState.isLive
    val progressUpTarget = if (isLive) {
        progressBarUpFocusRequester ?: playPauseFocusRequester
    } else {
        progressBarFocusRequester
    }

    DisposableEffect(Unit) { onDispose { onBandClearanceChanged(0f) } }

    Box(modifier = Modifier.fillMaxSize()) {
        // Keeps the title and clock readable over a bright picture.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    remember {
                        Brush.verticalGradient(
                            listOf(BishPalette.ink.copy(alpha = 0.88f), BishPalette.ink.copy(alpha = 0.6f), Color.Transparent)
                        )
                    }
                )
        )
        BishStripe()

        BishPlayerTitle(
            uiState = uiState,
            badges = playerBadges,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = SideMargin, top = 26.dp)
                .widthIn(max = 640.dp)
        )

        BishPauseDisc(
            visible = !uiState.isPlaying && !uiState.isExoBufferingWithPlayIntent && !uiState.isBuffering &&
                !uiState.showLoadingOverlay && uiState.error == null
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .onGloballyPositioned { coordinates ->
                    val rootHeight = coordinates.findRootCoordinates().size.height
                    if (rootHeight > 0) {
                        onBandClearanceChanged(
                            (rootHeight - coordinates.boundsInRoot().top + gapPx).coerceAtLeast(0f)
                        )
                    }
                }
                .background(BandColor)
                .padding(start = SideMargin, end = SideMargin, top = 18.dp, bottom = 26.dp)
        ) {
            // The picture's timeline runs left to right in every language.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                if (isLive) {
                    BishTimeText(viewModel = viewModel, remaining = false)
                } else {
                    if (uiState.showChapterTitle && uiState.chapters.isNotEmpty()) {
                        BishChapterLine(viewModel = viewModel, chapters = uiState.chapters)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        BishTimeText(viewModel = viewModel, remaining = false)
                        Box(modifier = Modifier.weight(1f)) {
                            PlayerControlsProgressBarHost(
                                viewModel = viewModel,
                                chapters = uiState.chapters,
                                showChapterTitle = false,
                                focusRequester = progressBarFocusRequester,
                                upFocusRequester = progressBarUpFocusRequester,
                                downFocusRequester = playPauseFocusRequester,
                                onUpKey = actions.onHideControls,
                                onFocused = actions.onResetHideTimer,
                                onClick = actions.onPlayPause
                            )
                        }
                        BishTimeText(viewModel = viewModel, remaining = true)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                BishControlRow(
                    uiState = uiState,
                    viewModel = viewModel,
                    actions = actions,
                    playPauseFocusRequester = playPauseFocusRequester,
                    streamInfoFocusRequester = streamInfoFocusRequester,
                    upTarget = progressUpTarget,
                    partyActive = partyActive,
                    reportCodeVisible = reportCodeVisible
                )
            }
        }
    }
}

@Composable
private fun BishPlayerTitle(
    uiState: PlayerUiState,
    badges: List<StreamBadge>,
    modifier: Modifier
) {
    val context = LocalContext.current
    val season = uiState.currentSeason
    val episode = uiState.currentEpisode
    val isEpisode = season != null && episode != null
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isEpisode) {
                BishTag(
                    text = "S$season E$episode",
                    background = BishPalette.purple,
                    color = BishPalette.white,
                    tilted = true
                )
                uiState.currentEpisodeTitle?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it.localizeEpisodeTitle(context),
                        style = bishText(14.sp, FontWeight.Bold),
                        color = BishInk.soft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                uiState.releaseYear?.takeIf { it.isNotBlank() }?.let {
                    BishTag(text = it, background = BishPalette.lime, color = BishPalette.ink)
                }
            }
        }
        Text(
            text = if (isEpisode) uiState.contentName ?: uiState.title else uiState.title,
            style = bishText(28.sp, tracking = -0.03f, lineHeight = 31.sp),
            color = BishPalette.white,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (badges.isNotEmpty()) PlayerBadges(badges = badges)
    }
}

@Composable
private fun BoxScope.BishPauseDisc(visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(120)) + scaleIn(tween(160), initialScale = 0.8f),
        exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.8f),
        modifier = Modifier.align(Alignment.Center).offset(y = (-34).dp)
    ) {
        Box(
            modifier = Modifier.rotate(-4f).size(76.dp).background(BishPalette.yellow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Pause,
                contentDescription = null,
                tint = BishPalette.ink,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

/** Elapsed time on the left of the bar, time left on the right. Only these texts redraw every tick. */
@Composable
private fun BishTimeText(viewModel: PlayerViewModel, remaining: Boolean) {
    val timeline by viewModel.playbackTimeline.collectAsState()
    BishTimeLabel(
        text = when {
            timeline.isLive -> stringResource(R.string.player_live_watched, formatTime(timeline.watchedDurationMs))
            remaining -> "−" + formatTime((timeline.duration - timeline.currentPosition).coerceAtLeast(0L))
            else -> formatTime(timeline.currentPosition)
        },
        remaining = remaining
    )
}

@Composable
private fun BishTimeLabel(text: String, remaining: Boolean) {
    Text(
        text = text,
        style = bishText(14.sp).copy(fontFeatureSettings = "tnum"),
        color = if (remaining) BishInk.soft else BishPalette.white,
        textAlign = if (remaining) TextAlign.End else TextAlign.Start,
        maxLines = 1,
        modifier = Modifier.widthIn(min = 50.dp)
    )
}

@Composable
private fun BishChapterLine(viewModel: PlayerViewModel, chapters: List<PlayerChapter>) {
    val timeline by viewModel.playbackTimeline.collectAsState()
    val index = PlayerChapters.indexAt(chapters, timeline.currentPosition)
    if (index < 0) return
    Text(
        text = chapters[index].title ?: stringResource(R.string.player_chapter_number, index + 1),
        style = bishText(11.sp, FontWeight.Bold),
        color = BishInk.muted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = 64.dp, bottom = 8.dp)
    )
}

/** The bar shown when skipping with the controls hidden: the same band, without the buttons. */
@Composable
internal fun BishSeekBand(
    currentPosition: Long,
    duration: Long,
    chapterTitle: String?,
    bar: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BandColor)
            .padding(start = SideMargin, end = SideMargin, top = 18.dp, bottom = 24.dp)
    ) {
        chapterTitle?.let {
            Text(
                text = it,
                style = bishText(11.sp, FontWeight.Bold),
                color = BishInk.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 64.dp, bottom = 8.dp)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BishTimeLabel(text = formatTime(currentPosition), remaining = false)
            Box(modifier = Modifier.weight(1f)) { bar() }
            BishTimeLabel(
                text = "−" + formatTime((duration - currentPosition).coerceAtLeast(0L)),
                remaining = true
            )
        }
    }
}

/** Draws the timeline: raised track, buffered part, pink played part, chapter gaps, yellow knob. */
internal fun Modifier.bishTrack(
    progress: () -> Float,
    bufferedProgress: () -> Float,
    focused: Boolean,
    chapterFractions: () -> List<Float>
): Modifier = drawBehind {
    val track = (if (focused) 9.dp else 7.dp).toPx()
    val top = (size.height - track) / 2f
    val radius = CornerRadius(track / 2f)
    drawRoundRect(BishInk.raised, Offset(0f, top), Size(size.width, track), radius)
    val buffered = bufferedProgress().coerceIn(0f, 1f)
    if (buffered > 0f) {
        drawRoundRect(BishInk.muted.copy(alpha = 0.45f), Offset(0f, top), Size(size.width * buffered, track), radius)
    }
    val played = size.width * progress().coerceIn(0f, 1f)
    if (played > 0f) drawRoundRect(BishPalette.pink, Offset(0f, top), Size(played, track), radius)
    val gap = 3.dp.toPx()
    chapterFractions().forEach { fraction ->
        drawRect(BishPalette.ink, Offset(size.width * fraction - gap / 2f, top), Size(gap, track))
    }
    val center = Offset(played, size.height / 2f)
    val knob = (if (focused) 11.dp else 9.dp).toPx()
    if (focused) drawCircle(BishPalette.white, knob + 6.dp.toPx(), center)
    drawCircle(BishPalette.ink, knob + 3.dp.toPx(), center)
    drawCircle(BishPalette.yellow, knob, center)
}

@Composable
private fun BishControlRow(
    uiState: PlayerUiState,
    viewModel: PlayerViewModel,
    actions: BishPlayerActions,
    playPauseFocusRequester: FocusRequester,
    streamInfoFocusRequester: FocusRequester,
    upTarget: FocusRequester,
    partyActive: Boolean,
    reportCodeVisible: Boolean
) {
    val more = uiState.showMoreDialog
    val isEpisode = uiState.currentSeason != null && uiState.currentEpisode != null
    val hasSubtitles = uiState.subtitleTracks.isNotEmpty() || uiState.addonSubtitles.isNotEmpty()
    val showNext = uiState.nextEpisode?.hasAired == true &&
        (uiState.postPlayMode as? PostPlayMode.AutoPlay)?.let { !it.searching && it.countdownSec == null } != false
    val quality = remember(uiState.currentStreamName, uiState.currentStreamDescription) {
        bishResolutionLabel(uiState.currentStreamName, uiState.currentStreamDescription)
    }

    // The labels fold away while "more" is open, so the extra buttons have room.
    @Composable
    fun Control(
        label: String?,
        description: String,
        icon: ImageVector? = null,
        painter: Painter? = null,
        focusRequester: FocusRequester? = null,
        enabled: Boolean = true,
        tint: Color? = null,
        onLongClick: (() -> Unit)? = null,
        onClick: () -> Unit
    ) = BishControlButton(
        label = label?.takeUnless { more },
        description = description,
        icon = icon,
        painter = painter,
        focusRequester = focusRequester,
        upTarget = upTarget,
        enabled = enabled,
        tint = tint,
        onLongClick = onLongClick,
        onFocused = actions.onResetHideTimer,
        onDownKey = actions.onHideControls,
        onClick = onClick
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val canPause = uiState.isPlaying || uiState.isExoBufferingWithPlayIntent
        if (!uiState.isLive) {
            Control(
                label = null,
                description = stringResource(R.string.bish_back_10),
                icon = Icons.Default.Replay10,
                onClick = { viewModel.onEvent(PlayerEvent.OnSeekBy(BACK_MS)) }
            )
        }
        BishControlButton(
            label = null,
            description = stringResource(if (canPause) R.string.cd_pause else R.string.cd_play),
            icon = if (canPause) Icons.Default.Pause else Icons.Default.PlayArrow,
            wide = true,
            focusRequester = playPauseFocusRequester,
            upTarget = upTarget,
            onFocused = actions.onResetHideTimer,
            onDownKey = actions.onHideControls,
            onClick = actions.onPlayPause
        )
        if (!uiState.isLive) {
            Control(
                label = null,
                description = stringResource(R.string.bish_forward_30),
                icon = Icons.Default.Forward30,
                onClick = { viewModel.onEvent(PlayerEvent.OnSeekBy(FORWARD_MS)) }
            )
        }
        if (showNext) {
            Control(
                label = null,
                description = stringResource(R.string.next_episode_label),
                icon = Icons.Default.SkipNext,
                onClick = actions.onPlayNextEpisode
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        if (hasSubtitles) {
            Control(
                label = stringResource(R.string.bish_subtitles, subtitleLabel(uiState) ?: stringResource(R.string.bish_off)),
                description = stringResource(R.string.cd_subtitles),
                painter = rememberRawSvgPainter(R.raw.ic_player_subtitles),
                onLongClick = actions.onToggleSubtitles,
                onClick = actions.onShowSubtitles
            )
        }
        if (uiState.audioTracks.isNotEmpty()) {
            Control(
                label = audioLabel(uiState)?.let { stringResource(R.string.bish_audio_with, it) }
                    ?: stringResource(R.string.bish_audio),
                description = stringResource(R.string.cd_audio_tracks),
                painter = rememberRawSvgPainter(R.raw.ic_player_audio_filled),
                onClick = actions.onShowAudio
            )
        }
        Control(
            label = quality?.let { stringResource(R.string.bish_source_with, it) }
                ?: stringResource(R.string.bish_source),
            description = stringResource(R.string.cd_sources),
            painter = rememberRawSvgPainter(R.raw.ic_player_source),
            onClick = actions.onShowSources
        )
        if (isEpisode) {
            Control(
                label = stringResource(R.string.bish_episodes),
                description = stringResource(R.string.cd_episodes),
                painter = rememberRawSvgPainter(R.raw.ic_player_episodes),
                onClick = actions.onShowEpisodes
            )
        }
        if (uiState.chapters.isNotEmpty() && !uiState.isLive) {
            Control(
                label = null,
                description = stringResource(R.string.player_chapters),
                icon = Icons.AutoMirrored.Filled.Toc,
                onClick = actions.onShowChapters
            )
        }
        if (uiState.discTitles.size > 1 && uiState.internalPlayerEngine != InternalPlayerEngine.MVP_PLAYER) {
            Control(
                label = null,
                description = stringResource(R.string.player_disc_titles),
                icon = Icons.Default.Album,
                onClick = actions.onShowDiscTitles
            )
        }
        actions.onShowParty?.let {
            Control(
                label = null,
                description = stringResource(R.string.party_title),
                icon = Icons.Rounded.Groups,
                tint = if (partyActive) BishPalette.lime else null,
                onClick = it
            )
        }
        if (more) {
            Control(
                label = null,
                description = stringResource(R.string.cd_playback_speed),
                icon = Icons.Default.Speed,
                onClick = actions.onShowSpeed
            )
            Control(
                label = null,
                description = stringResource(R.string.cd_aspect_ratio),
                painter = rememberRawSvgPainter(R.raw.ic_player_aspect_ratio),
                onClick = actions.onToggleAspectRatio
            )
            Control(
                label = null,
                description = stringResource(R.string.cd_switch_player_engine),
                icon = Icons.Default.SwapHoriz,
                onClick = actions.onSwitchEngine
            )
            actions.onOpenExternal?.let {
                Control(
                    label = null,
                    description = stringResource(R.string.cd_open_external_player),
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    onClick = it
                )
            }
            Control(
                label = null,
                description = stringResource(R.string.cd_stream_info),
                icon = Icons.Default.Info,
                focusRequester = streamInfoFocusRequester,
                onClick = actions.onShowStreamInfo
            )
            if (uiState.playbackIssueReportsEnabled) {
                Box(contentAlignment = Alignment.Center) {
                    Control(
                        label = null,
                        description = stringResource(R.string.player_report_issue),
                        icon = Icons.Default.BugReport,
                        enabled = uiState.playbackIssueReportStatus != PlaybackIssueReportStatus.Sending &&
                            uiState.playbackIssueReportStatus != PlaybackIssueReportStatus.Sent,
                        onClick = actions.onReportIssue
                    )
                    val reportId = uiState.playbackIssueReportId
                    if (reportCodeVisible && !reportId.isNullOrBlank()) {
                        BishTag(
                            text = reportId,
                            background = BishPalette.white,
                            color = BishPalette.ink,
                            modifier = Modifier.align(Alignment.TopCenter).offset(y = (-26).dp)
                        )
                    }
                }
            }
        }
        Control(
            label = null,
            description = stringResource(if (more) R.string.cd_close_more_actions else R.string.cd_more_actions),
            icon = if (more) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            onClick = actions.onToggleMore
        )
    }
}

@Composable
private fun BishControlButton(
    label: String?,
    description: String,
    icon: ImageVector? = null,
    painter: Painter? = null,
    wide: Boolean = false,
    focusRequester: FocusRequester? = null,
    upTarget: FocusRequester,
    enabled: Boolean = true,
    tint: Color? = null,
    onLongClick: (() -> Unit)? = null,
    onFocused: () -> Unit,
    onDownKey: () -> Unit,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        onLongClick = onLongClick,
        enabled = enabled,
        modifier = Modifier
            .height(36.dp)
            .then(if (label == null) Modifier.width(if (wide) 54.dp else 36.dp) else Modifier)
            .bishFocus(focused = focused, ringColor = BishPalette.white)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .focusProperties { up = upTarget }
            .onPreviewKeyEvent { event ->
                val native = event.nativeKeyEvent
                if (native.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false
                when (native.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> { runCatching { upTarget.requestFocus() }; true }
                    KeyEvent.KEYCODE_DPAD_DOWN -> { onDownKey(); true }
                    else -> false
                }
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics { contentDescription = description },
        shape = ButtonDefaults.shape(shape = CircleShape),
        scale = ButtonDefaults.scale(scale = 1f, focusedScale = 1f, pressedScale = 0.97f),
        colors = ButtonDefaults.colors(
            containerColor = BishInk.card,
            contentColor = tint ?: BishPalette.white,
            focusedContainerColor = BishPalette.yellow,
            focusedContentColor = BishPalette.ink,
            pressedContainerColor = BishPalette.yellow,
            pressedContentColor = BishPalette.ink,
            disabledContainerColor = BishInk.panel,
            disabledContentColor = BishInk.muted
        ),
        contentPadding = if (label == null) PaddingValues(0.dp) else PaddingValues(horizontal = 14.dp)
    ) {
        if (label != null) {
            Text(
                text = label,
                style = bishText(11.sp, FontWeight.ExtraBold, tracking = 0.1f),
                maxLines = 1,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val iconModifier = Modifier.size(if (wide) 22.dp else 19.dp)
                when {
                    painter != null -> Icon(painter = painter, contentDescription = null, modifier = iconModifier)
                    icon != null -> Icon(imageVector = icon, contentDescription = null, modifier = iconModifier)
                }
            }
        }
    }
}

/** "EN", "FR"... for the subtitles in use, or null when they are off. */
private fun subtitleLabel(uiState: PlayerUiState): String? {
    uiState.selectedAddonSubtitle?.let { return bishLanguageCode(it.lang) ?: "ON" }
    val track = uiState.subtitleTracks.getOrNull(uiState.selectedSubtitleTrackIndex) ?: return null
    return bishLanguageCode(track.language) ?: "ON"
}

/** "EN 5.1", "STEREO"... for the audio in use. */
private fun audioLabel(uiState: PlayerUiState): String? {
    val track = uiState.audioTracks.getOrNull(uiState.selectedAudioTrackIndex) ?: return null
    val channels = when (track.channelCount) {
        8 -> "7.1"
        7 -> "6.1"
        6 -> "5.1"
        2 -> "STEREO"
        1 -> "MONO"
        else -> null
    }
    return listOfNotNull(bishLanguageCode(track.language), channels).joinToString(" ").takeIf { it.isNotBlank() }
}

private val twoLetterCodes: Map<String, String> by lazy {
    Locale.getISOLanguages().associateBy { code ->
        runCatching { Locale(code).isO3Language }.getOrDefault(code)
    }
}

/** A short code for a track's language ("eng" and "en-GB" both give "EN"). */
internal fun bishLanguageCode(language: String?): String? {
    val base = language?.trim()?.lowercase(Locale.US)?.substringBefore('-')?.substringBefore('_')
    if (base.isNullOrEmpty() || base == "und" || base == "unknown" || base == "none") return null
    val short = if (base.length == 3) twoLetterCodes[base] ?: base else base
    return short.take(3).uppercase(Locale.US)
}
