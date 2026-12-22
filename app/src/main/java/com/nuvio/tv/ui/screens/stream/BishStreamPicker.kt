package com.nuvio.tv.ui.screens.stream

import android.view.KeyEvent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nuvio.tv.R
import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.ui.components.StreamBadgeChips
import com.nuvio.tv.ui.components.bish.BishInk
import com.nuvio.tv.ui.components.bish.BishTag
import com.nuvio.tv.ui.components.bish.bishFocus
import com.nuvio.tv.ui.components.bish.bishText
import com.nuvio.tv.ui.theme.BishPalette
import com.nuvio.tv.ui.util.localizeEpisodeTitle
import java.util.Locale

/** Left column: what is about to play, and the quality filters. */
@Composable
internal fun BishStreamAside(
    state: StreamScreenUiState,
    filters: List<BishStreamFilter>,
    selectedFilter: BishStreamFilter,
    filterFocusRequesters: Map<BishStreamFilter, FocusRequester>,
    onFilterSelected: (BishStreamFilter) -> Unit,
    onMoveToList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val art = state.backdrop ?: state.poster
    val artRequest = remember(context, art) {
        art?.let { ImageRequest.Builder(context).data(it).crossfade(true).build() }
    }
    val episodeName = state.episodeName?.takeIf { it.isNotBlank() }?.localizeEpisodeTitle(context)
    val headline = if (state.isEpisode && episodeName != null) episodeName else state.title

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(BishInk.card)
        ) {
            AsyncImage(
                model = artRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Row(
            modifier = Modifier.padding(top = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (state.isEpisode) {
                BishTag(
                    text = "S${state.season} E${state.episode}",
                    background = BishPalette.purple,
                    color = BishPalette.white,
                    tilted = true
                )
            } else {
                state.year?.takeIf { it.isNotBlank() }?.let {
                    BishTag(text = it, background = BishPalette.lime, color = BishPalette.ink)
                }
            }
            state.runtime?.takeIf { it > 0 }?.let {
                BishTag(text = "$it MIN", background = BishInk.card, color = BishPalette.white)
            }
        }
        Text(
            text = headline,
            style = bishText(
                size = if (headline.length <= 22) 30.sp else 23.sp,
                tracking = -0.035f,
                lineHeight = if (headline.length <= 22) 31.sp else 25.sp
            ),
            color = BishPalette.white,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 9.dp)
        )
        val underline = if (state.isEpisode) state.title else state.genres.orEmpty()
        if (underline.isNotBlank() && underline != headline) {
            Text(
                text = underline,
                style = bishText(12.5.sp, FontWeight.Bold),
                color = BishInk.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (filters.size > 1) {
            Text(
                text = stringResource(R.string.bish_show_me),
                style = bishText(9.sp, FontWeight.ExtraBold, tracking = 0.2f),
                color = BishInk.muted,
                modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                filters.forEachIndexed { index, filter ->
                    BishFilterChip(
                        label = filter.label ?: stringResource(R.string.bish_filter_all),
                        selected = filter == selectedFilter,
                        focusRequester = filterFocusRequesters.getValue(filter),
                        isFirst = index == 0,
                        isLast = index == filters.lastIndex,
                        onSelected = { onFilterSelected(filter) },
                        onMoveToList = onMoveToList
                    )
                }
            }
        }
    }
}

@Composable
private fun BishFilterChip(
    label: String,
    selected: Boolean,
    focusRequester: FocusRequester,
    isFirst: Boolean,
    isLast: Boolean,
    onSelected: () -> Unit,
    onMoveToList: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .height(27.dp)
            .bishFocus(focused = focused, ringColor = BishPalette.white, ringWidth = 2.dp)
            .background(
                when {
                    focused -> BishPalette.yellow
                    selected -> BishInk.raised
                    else -> BishPalette.ink
                },
                CircleShape
            )
            .border(1.5.dp, if (focused) BishPalette.yellow else BishInk.raised, CircleShape)
            .focusRequester(focusRequester)
            .onFocusChanged {
                focused = it.isFocused
                // Moving along the chips filters straight away, no extra OK press needed.
                if (it.isFocused) onSelected()
            }
            .onPreviewKeyEvent { event ->
                val native = event.nativeKeyEvent
                if (native.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false
                when (native.keyCode) {
                    KeyEvent.KEYCODE_DPAD_DOWN -> { onMoveToList(); true }
                    KeyEvent.KEYCODE_DPAD_UP -> true
                    KeyEvent.KEYCODE_DPAD_LEFT -> isFirst
                    KeyEvent.KEYCODE_DPAD_RIGHT -> if (isLast) { onMoveToList(); true } else false
                    else -> false
                }
            }
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onMoveToList
            )
            .padding(horizontal = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = bishText(11.sp, FontWeight.Black, tracking = 0.1f),
            color = if (focused) BishPalette.ink else BishPalette.white,
            maxLines = 1
        )
    }
}

/** "PICK A SOURCE", with the resume point beside it when there is one. */
@Composable
internal fun BishSourceHeader(resumeText: String?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().height(34.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.bish_pick_a),
            style = bishText(24.sp, tracking = -0.02f),
            color = BishPalette.white
        )
        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .rotate(-2f)
                .background(BishPalette.teal, RoundedCornerShape(6.dp))
                .padding(horizontal = 9.dp, vertical = 1.dp)
        ) {
            Text(
                text = stringResource(R.string.bish_source),
                style = bishText(22.sp, tracking = -0.02f),
                color = BishPalette.ink
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        resumeText?.let {
            BishTag(
                text = it.uppercase(Locale.getDefault()),
                background = BishPalette.pink,
                color = BishPalette.ink
            )
        }
    }
}

@Composable
internal fun BishWordmark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.app_logo_wordmark),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        alignment = Alignment.CenterStart,
        modifier = modifier.height(24.dp).width(135.dp)
    )
}

private fun qualityColors(label: String?) = when (label) {
    "4K" -> BishPalette.purple to BishPalette.white
    "1440P", "1080P" -> BishPalette.teal to BishPalette.ink
    "720P" -> BishPalette.orange to BishPalette.ink
    "SD", "CAM" -> BishPalette.pink to BishPalette.ink
    else -> BishInk.raised to BishPalette.white
}

/** One source: a big quality block, what the release is, its tags and its size. */
@Composable
internal fun BishStreamRow(
    stream: Stream,
    showFileSize: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onUpKey: (() -> Unit)? = null,
    label: String? = null
) {
    val facts = remember(stream) { BishStreamFacts.of(stream) }
    val unknown = stringResource(R.string.stream_unknown)
    val name = remember(stream, unknown) { (stream.getDisplayNameOrNull() ?: unknown).lineSequence().filter { it.isNotBlank() }.joinToString("  ") }
    val details = remember(stream) {
        stream.getDisplayDescription()?.lineSequence()?.map { it.trim() }?.filter { it.isNotBlank() }?.joinToString("   ")
    }
    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val primary = if (focused) BishPalette.ink else BishPalette.white
    val secondary = if (focused) BishPalette.ink.copy(alpha = 0.78f) else BishInk.muted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .bishFocus(focused = focused, cornerRadius = 12.dp, ringColor = BishPalette.white, tilt = -0.4f, scale = 1.01f)
            .background(if (focused) BishPalette.yellow else BishInk.panel, RoundedCornerShape(12.dp))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                focused = it.isFocused
                onFocusChanged?.invoke(it.isFocused)
            }
            .then(
                if (onUpKey != null) {
                    Modifier.onKeyEvent { event ->
                        val native = event.nativeKeyEvent
                        if (native.action == KeyEvent.ACTION_DOWN && native.keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                            onUpKey()
                            true
                        } else {
                            false
                        }
                    }
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(start = 7.dp, end = 15.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        val (blockColor, blockText) = qualityColors(facts.resolutionLabel)
        Box(
            modifier = Modifier
                .width(66.dp)
                .height(44.dp)
                .background(if (focused && facts.resolutionLabel == null) BishPalette.ink else blockColor, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            val quality = facts.resolutionLabel
            if (quality == null && stream.addonLogo != null) {
                AsyncImage(
                    model = stream.addonLogo,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp).clip(RoundedCornerShape(5.dp))
                )
            } else {
                Text(
                    text = quality ?: "—",
                    style = bishText(if ((quality?.length ?: 0) > 3) 16.sp else 21.sp, tracking = -0.02f),
                    color = blockText,
                    maxLines = 1
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = facts.headline ?: name,
                    style = bishText(14.sp, FontWeight.ExtraBold),
                    color = primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = stream.addonName.uppercase(Locale.getDefault()),
                    style = bishText(9.sp, FontWeight.ExtraBold, tracking = 0.12f),
                    color = secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (stream.badges.isNotEmpty()) {
                StreamBadgeChips(badges = stream.badges, focused = focused)
            } else if (facts.tags.isNotEmpty() || facts.isCached || label != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    label?.let { BishRowTag(text = it.uppercase(Locale.getDefault()), focused = focused, strong = true) }
                    if (facts.isCached) BishRowTag(text = stringResource(R.string.bish_cached), focused = focused, strong = true)
                    facts.tags.forEach { BishRowTag(text = it, focused = focused) }
                }
            }
            details?.takeIf { it != name }?.let {
                Text(
                    text = it,
                    style = bishText(10.sp, FontWeight.Medium, lineHeight = 13.sp),
                    color = secondary,
                    maxLines = if (focused) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        facts.sizeLabel?.takeIf { showFileSize }?.let {
            Text(text = it, style = bishText(13.sp), color = primary, maxLines = 1)
        }
    }
}

@Composable
private fun BishRowTag(text: String, focused: Boolean, strong: Boolean = false) {
    val background = when {
        focused -> BishPalette.ink
        strong -> BishPalette.lime
        else -> BishInk.panel
    }
    val color = when {
        focused -> BishPalette.yellow
        strong -> BishPalette.ink
        else -> BishInk.soft
    }
    Box(
        modifier = Modifier
            .height(16.dp)
            .background(background, RoundedCornerShape(4.dp))
            .then(if (focused || strong) Modifier else Modifier.border(1.dp, BishInk.raised, RoundedCornerShape(4.dp)))
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = bishText(8.5.sp, FontWeight.ExtraBold, tracking = 0.1f), color = color, maxLines = 1)
    }
}
