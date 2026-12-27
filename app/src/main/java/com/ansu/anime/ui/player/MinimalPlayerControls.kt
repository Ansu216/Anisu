package com.ansu.anime.ui.player

import com.ansu.anime.core.util.tx
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.ansu.anime.core.model.SEpisode
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.R
import com.ansu.anime.core.util.formatDuration
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.theme.AnsuColors

private val Glass = Color.Black.copy(alpha = 0.4f)

/**
 * The Episodes pill's picture: the real thumbnails of this episode and the next two, stacked like a pile of cards
 * with the one playing now in front. An episode with no thumbnail of its own shows the show's banner (or poster), as
 * the episode list does, and a plain card only when the show has neither.
 */
@Composable
private fun EpisodeStack(episodes: List<SEpisode>, current: SEpisode?, fallbackUrl: String?) {
    val ordered = remember(episodes) { episodes.sortedBy { it.episodeNumber } }
    val index = ordered.indexOfFirst { current != null && it.id == current.id && it.episodeNumber == current.episodeNumber }
    // Front card first: this episode, then the ones after it (the ones before it when it is near the end).
    val pile = remember(ordered, index, current) {
        val after = if (index >= 0) ordered.drop(index + 1).take(2) else ordered.take(2)
        val before = if (index > 0 && after.size < 2) ordered.take(index).takeLast(2 - after.size).reversed() else emptyList()
        listOfNotNull(current ?: ordered.firstOrNull()) + after + before
    }.take(3)
    val fallback = fallbackUrl?.takeIf { it.isNotBlank() }
    val cardW = 34.dp
    val cardH = 20.dp
    Box(modifier = Modifier.size(width = cardW + 12.dp, height = cardH + 6.dp)) {
        // Draw the back card first so the playing episode ends up on top.
        for (k in pile.indices.reversed()) {
            val episode = pile[k]
            val shape = RoundedCornerShape(4.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 6.dp * k, y = (-3).dp * k)
                    .size(cardW - 3.dp * k, cardH - 2.dp * k)
                    .graphicsLayer { alpha = 1f - 0.22f * k }
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = if (k == 0) 0.9f else 0.55f), shape),
            ) {
                val url = episode.thumbnailUrl?.takeIf { it.isNotBlank() } ?: fallback
                if (url != null) {
                    AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

/** The Minimal landscape player: title block, three round transport buttons, two small pills and a slim seek bar. */
@Composable
internal fun MinimalControlsOverlay(
    state: PlayerUiState,
    actions: PlayerActions,
    fitLabel: String,
    speedLabel: String,
    hasPrev: Boolean,
    hasNext: Boolean,
    showSkipOutro: Boolean,
    skipLabel: String,
    skipProgress: Float,
    panelProgress: () -> Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(ScrimBrush)) {
        Row(modifier = Modifier.align(Alignment.TopStart).fillMaxWidth().padding(horizontal = 32.dp, vertical = 14.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                TitleLine(state.anime?.title.orEmpty(), 20, FontWeight.Bold, 1f)
                TitleLine(episodeLine(state.episode), 14, FontWeight.Medium, 0.9f)
                state.selectedSource?.let { source ->
                    val extension = source.extensionName?.takeUnless { source.label.contains(it, ignoreCase = true) }
                    TitleLine(listOfNotNull(extension, source.label).joinToString(" \u2022 "), 12, FontWeight.Medium, 0.65f)
                }
            }
            Box(modifier = Modifier.height(48.dp), contentAlignment = Alignment.Center) {
                AutoplayToggle(actions.autoplayNext, actions.onAutoplayNext, Modifier.padding(horizontal = 8.dp))
            }
            PillIcon(Icons.Rounded.Lock, tx(R.string.ui_b_462), actions.onLock)
            PillIcon(Icons.AutoMirrored.Rounded.ArrowBack, tx(R.string.ui_b_35), actions.onBack)
        }

        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MinimalTransport(state.isPlaying, state.isBuffering, actions, hasPrev, hasNext, 1f)
        }

        Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 32.dp, end = 32.dp, bottom = 12.dp)) {
            if (showSkipOutro) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.End) {
                    SkipOutroButton(label = skipLabel, progress = skipProgress, onClick = actions.onSkipOutro)
                }
            }
            // Drops away while a side panel is open, so only the seek bar stays.
            Box(modifier = Modifier.fillMaxWidth().clipToBounds().dropAway(panelProgress).padding(bottom = 4.dp)) {
                OptionsPill(fitLabel, speedLabel, actions, Modifier.align(Alignment.CenterStart))
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.clip(CircleShape).background(Glass).clickable(onClick = actions.onEpisodes)
                            .height(44.dp).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EpisodeStack(
                            episodes = state.episodes,
                            current = state.episode,
                            // The same fallback the episode list uses: the show's banner, else its poster.
                            fallbackUrl = state.anime?.bannerUrl ?: state.anime?.posterUrl,
                        )
                        Text(stringResource(R.string.player_episodes), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                        Box(modifier = Modifier.clip(CircleShape).background(Glass)) {
                            PillIcon(Icons.Rounded.ScreenRotation, tx(R.string.ui_b_463), actions.onRotate)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Time(state.positionMs)
                PlayerSeekBar(
                    positionMs = state.positionMs,
                    durationMs = state.durationMs,
                    onSeek = actions.onSeekTo,
                    markers = remember(state.skipSegments, state.durationMs) { state.skipSegments.toSeekMarkers(state.durationMs) },
                    minimal = true,
                    modifier = Modifier.weight(1f),
                )
                Time(state.durationMs)
            }
        }
    }
}

@Composable
private fun TitleLine(text: String, size: Int, weight: FontWeight, alpha: Float) {
    Text(text, color = Color.White.copy(alpha = alpha), fontSize = size.sp, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun Time(ms: Long) {
    Text(formatDuration(ms / 1000), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
}

/** Subtitles, sources and speed; the arrow slides out audio, picture enhancer, fit and cast. */
@Composable
private fun OptionsPill(fitLabel: String, speedLabel: String, actions: PlayerActions, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val turn by animateFloatAsState(if (expanded) 180f else 0f, label = "moreArrow")
    Row(
        modifier = modifier.clip(CircleShape).background(Glass).animateContentSize().height(44.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillIcon(Icons.Rounded.ClosedCaption, tx(R.string.ui_b_436), actions.onSubs)
        PillIcon(Icons.Rounded.Cloud, "Sources", actions.onSources)
        PillIcon(Icons.Rounded.Speed, tx(R.string.ui_b_464, speedLabel), actions.onSpeed)
        if (expanded) {
            PillIcon(Icons.Rounded.Speaker, tx(R.string.ui_b_534), actions.onAudio)
            PillIcon(Icons.Rounded.AutoAwesome, tx(R.string.ui_b_465), actions.onEnhance)
            PillIcon(Icons.Rounded.AspectRatio, fitLabel, actions.onFit)
            if (actions.showCastButton) CastIconButton(actions, 22.dp)
        }
        PlayerIconButton(com.ansu.anime.ui.components.IconMotion.Pop, onClick = { expanded = !expanded }) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.player_more),
                tint = Color.White,
                modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = turn },
            )
        }
    }
}

@Composable
private fun PillIcon(icon: ImageVector, description: String, onClick: () -> Unit) {
    PlayerIconButton(com.ansu.anime.ui.components.IconMotion.Pop, onClick = onClick, modifier = Modifier.size(44.dp)) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

/** Previous, play/pause and next in round buttons. Always all three: Minimal has no skip buttons and no hiding. */
@Composable
internal fun MinimalTransport(
    isPlaying: Boolean,
    isBuffering: Boolean,
    actions: PlayerActions,
    hasPrev: Boolean,
    hasNext: Boolean,
    scale: Float,
) {
    RoundButton(Icons.Rounded.SkipPrevious, tx(R.string.ui_b_466), hasPrev, scale, actions.onPrevEpisode)
    Box(modifier = Modifier.size((68 * scale).dp).clip(CircleShape).background(Glass), contentAlignment = Alignment.Center) {
        PlayPauseGlyph(isPlaying, isBuffering, scale * 0.7f, tint = Color.White, onClick = actions.onPlayPause)
    }
    RoundButton(Icons.Rounded.SkipNext, tx(R.string.ui_b_467), hasNext, scale, actions.onNextEpisode)
}

@Composable
private fun RoundButton(icon: ImageVector, description: String, enabled: Boolean, scale: Float, onClick: () -> Unit) {
    PlayerIconButton(com.ansu.anime.ui.components.IconMotion.Pop, onClick = onClick, enabled = enabled, modifier = Modifier.size((52 * scale).dp).clip(CircleShape).background(Glass)) {
        Icon(icon, contentDescription = description, tint = Color.White.copy(alpha = if (enabled) 1f else 0.3f), modifier = Modifier.size((28 * scale).dp))
    }
}

/** A thick rounded track split around an oval thumb, as in the sketch. */
@Composable
internal fun MinimalSeekVisual(fraction: Float, modifier: Modifier = Modifier) {
    val accent = AnsuColors.Accent
    Canvas(modifier = modifier) {
        val stroke = 8.dp.toPx()
        val cap = stroke / 2f
        val thumbWidth = 8.dp.toPx()
        val gap = thumbWidth / 2f + 5.dp.toPx()
        val y = size.height / 2f
        val x = (fraction * size.width).coerceIn(thumbWidth / 2f, (size.width - thumbWidth / 2f).coerceAtLeast(thumbWidth / 2f))
        if (x - gap > cap) drawLine(accent, Offset(cap, y), Offset((x - gap - cap).coerceAtLeast(cap), y), stroke, StrokeCap.Round)
        if (x + gap < size.width - cap) {
            drawLine(Color.White.copy(alpha = 0.3f), Offset((x + gap + cap).coerceAtMost(size.width - cap), y), Offset(size.width - cap, y), stroke, StrokeCap.Round)
        }
        drawLine(accent, Offset(x, y - 3.dp.toPx()), Offset(x, y + 3.dp.toPx()), thumbWidth, StrokeCap.Round)
    }
}
