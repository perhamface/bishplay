package com.nuvio.tv.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Replay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.nuvio.tv.R
import com.nuvio.tv.ui.components.FocusMarqueeText
import com.nuvio.tv.ui.components.bish.BishInk
import com.nuvio.tv.ui.components.bish.BishTag
import com.nuvio.tv.ui.components.bish.bishFocus
import com.nuvio.tv.ui.components.bish.bishText
import com.nuvio.tv.ui.theme.BishPalette
import java.util.Locale

/** Episode still with its number and title underneath, as in the bishPLAY mockups. */
@Composable
internal fun BishEpisodeCard(
    title: String,
    number: Int?,
    thumbnail: ImageRequest,
    width: Dp,
    height: Dp,
    focused: Boolean,
    marquee: Boolean,
    watched: Boolean,
    rewatched: Boolean,
    progress: Float?,
    isUpNext: Boolean,
    unavailableLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember { RoundedCornerShape(9.dp) }
    val blank = remember { ColorPainter(BishInk.card) }
    Column(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick
        )
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height)
                .bishFocus(focused = focused, cornerRadius = 9.dp)
                .clip(shape)
                .background(BishInk.card)
        ) {
            AsyncImage(
                model = thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = blank,
                error = blank,
                fallback = blank,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (watched && !focused) 0.5f else 1f)
            )
            when {
                unavailableLabel != null -> BishTag(
                    text = unavailableLabel.uppercase(Locale.getDefault()),
                    background = BishPalette.orange,
                    color = BishPalette.ink,
                    height = 17.dp,
                    fontSize = 8.5.sp,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                )
                isUpNext && !watched -> BishTag(
                    text = stringResource(R.string.bish_up_next),
                    background = BishPalette.yellow,
                    color = BishPalette.ink,
                    height = 17.dp,
                    fontSize = 8.5.sp,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                )
            }
            if (watched) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .background(BishPalette.ink, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (rewatched) Icons.Default.Replay else Icons.Default.Check,
                        contentDescription = null,
                        tint = BishPalette.lime,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            if (progress != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(BishPalette.ink.copy(alpha = 0.7f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                            .fillMaxHeight()
                            .background(BishPalette.pink, CircleShape)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(top = 9.dp).height(17.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (number != null) {
                Text(
                    text = "E$number",
                    style = bishText(11.5.sp, FontWeight.Black),
                    color = BishInk.lilac,
                    maxLines = 1
                )
            }
            FocusMarqueeText(
                text = title,
                focused = marquee,
                modifier = Modifier.weight(1f),
                style = bishText(11.5.sp, FontWeight.Bold),
                color = if (focused) BishPalette.white else BishInk.soft
            )
        }
    }
}
