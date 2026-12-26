package com.ansu.anime.ui.appearance

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.ui.player.PlayerSeekBar
import com.ansu.anime.ui.player.PreviewScene
import com.ansu.anime.ui.player.SeekBarStyle
import com.ansu.anime.ui.player.SeekMarker

private val Glass = Color.Black.copy(alpha = 0.45f)

@Composable
private fun Glyph(icon: ImageVector, size: Int = 26, modifier: Modifier = Modifier) {
    Icon(icon, contentDescription = null, tint = Color.White, modifier = modifier.size(size.dp))
}

@Composable
private fun Label(text: String, size: Int = 14) {
    Text(text, color = Color.White, fontSize = size.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
}

/** Every button of the chosen player, laid out on a full-size 720 x 405 screen and scaled down to fit. */
@Composable
internal fun PlayerControlsPreview(style: SeekBarStyle, hideEpisodeButtons: Boolean, skipSeconds: Int, minimal: Boolean) {
    val progress by androidx.compose.animation.core.rememberInfiniteTransition(label = "playerPreview").animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(8000, easing = androidx.compose.animation.core.LinearEasing),
            androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "playerPreviewProgress",
    )
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp))) {
        val real = LocalDensity.current
        val fit = constraints.maxWidth / 720f
        CompositionLocalProvider(LocalDensity provides Density(fit, 1f)) {
            Box(Modifier.fillMaxSize()) {
                PreviewScene(Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.3f)))
                Row(Modifier.align(Alignment.TopStart).fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label("Sunset Hills", 18)
                        Label("Episode 7 \u00b7 The long way home", 13)
                    }
                    if (!minimal) Glyph(Icons.Rounded.AutoAwesome)
                    Glyph(Icons.Rounded.Lock)
                    Glyph(Icons.AutoMirrored.Rounded.ArrowBack, 28)
                }
                Row(Modifier.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy(36.dp), verticalAlignment = Alignment.CenterVertically) {
                    val round = if (minimal) Modifier.clip(CircleShape).background(Glass).padding(12.dp) else Modifier
                    if (!hideEpisodeButtons) Glyph(Icons.Rounded.SkipPrevious, if (minimal) 28 else 40, round)
                    if (!minimal) Seek(skipSeconds, forward = false)
                    Glyph(Icons.Rounded.PlayArrow, if (minimal) 48 else 64, round)
                    if (!minimal) Seek(skipSeconds, forward = true)
                    if (!hideEpisodeButtons) Glyph(Icons.Rounded.SkipNext, if (minimal) 28 else 40, round)
                }
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp)) {
                    val bar: @Composable (Modifier) -> Unit = { barModifier ->
                        PlayerSeekBar(
                            positionMs = (progress * 1_440_000f).toLong(),
                            durationMs = 1_440_000L,
                            onSeek = {},
                            trackHeight = 8.dp,
                            thumbWidth = 4.dp,
                            thumbHeight = 16.dp,
                            showEndDot = false,
                            style = style,
                            bufferedMs = ((progress + 0.15f).coerceAtMost(1f) * 1_440_000f).toLong(),
                            markers = emptyList<SeekMarker>(),
                            interactive = false,
                            minimal = minimal,
                            compact = true,
                            modifier = barModifier,
                        )
                    }
                    val seconds = (progress * 1440).toInt()
                    val now = "%d:%02d".format(seconds / 60, seconds % 60)
                    if (minimal) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Pill { Glyph(Icons.Rounded.ClosedCaption, 22); Glyph(Icons.Rounded.Cloud, 22); Glyph(Icons.Rounded.Speed, 22); Glyph(Icons.AutoMirrored.Rounded.KeyboardArrowRight, 22) }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Pill { Glyph(Icons.Rounded.VideoLibrary, 20); Label(tx(R.string.ui_set_1036de8f), 13) }
                                Glyph(Icons.Rounded.ScreenRotation, 24)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Label(now, 13)
                            bar(Modifier.weight(1f))
                            Label("24:00", 13)
                        }
                    } else {
                        Glyph(Icons.Rounded.FullscreenExit, 22, Modifier.align(Alignment.End))
                        bar(Modifier.fillMaxWidth())
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Label(now)
                            Pill {
                                listOf(
                                    Icons.Rounded.AspectRatio to tx(R.string.ui_set_01e49ee7), Icons.Rounded.Speed to "1x", Icons.Rounded.ClosedCaption to tx(R.string.ui_set_86895ab6),
                                    Icons.Rounded.Speaker to tx(R.string.ui_set_b22f0418), Icons.Rounded.Cloud to tx(R.string.ui_set_fb61758d), Icons.Rounded.VideoLibrary to tx(R.string.ui_set_1036de8f),
                                ).forEach { (icon, text) -> Glyph(icon, 18); Label(text, 13) }
                            }
                            Label("24:00")
                            Glyph(Icons.Rounded.ScreenRotation, 24)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Seek(seconds: Int, forward: Boolean) {
    Box(contentAlignment = Alignment.Center) {
        Glyph(Icons.Rounded.Replay, 46, Modifier.graphicsLayer { scaleX = if (forward) -1f else 1f })
        Label("$seconds", 12)
    }
}

@Composable
private fun Pill(content: @Composable () -> Unit) {
    Row(
        Modifier.clip(CircleShape).background(Glass).padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}
