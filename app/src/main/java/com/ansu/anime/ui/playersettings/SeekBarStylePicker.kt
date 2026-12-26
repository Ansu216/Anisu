package com.ansu.anime.ui.playersettings

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ansu.anime.ui.player.PlayerSeekBar
import com.ansu.anime.ui.player.SeekBarStyle
import com.ansu.anime.ui.player.SeekMarker
import com.ansu.anime.ui.theme.AnsuColors

/**
 * The seek bar style chooser, built like the background-animation chooser: a card with a two-column grid of small
 * windows, each one showing its own bar playing live, the current choice outlined in the accent. Tapping a window
 * picks it and closes the card.
 */
@Composable
fun SeekBarStylePicker(
    selected: SeekBarStyle,
    onSelect: (SeekBarStyle) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF14161C),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
            ) {
                SeekBarStyle.entries.chunked(2).forEach { rowStyles ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        rowStyles.forEach { style ->
                            SeekStyleTile(
                                style = style,
                                selected = style == selected,
                                onClick = { onSelect(style); onDismiss() },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        // An odd count leaves one empty cell so the last tile keeps the same width as the others.
                        if (rowStyles.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(tx(R.string.ui_b_5), color = AnsuColors.Accent) }
                }
            }
        }
    }
}

private val PreviewMarkers = emptyList<SeekMarker>()

@Composable
private fun SeekStyleTile(style: SeekBarStyle, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    // The bar runs back and forth so every style shows how it moves; the buffer sits a little ahead of it.
    val progress by rememberInfiniteTransition(label = "seekTilePreview").animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Reverse),
        label = "seekTileProgress",
    )
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(if (selected) Color(0xFF2A2D38) else Color(0xFF1A1C24))
            .clickable(onClick = onClick),
    ) {
        PlayerSeekBar(
            positionMs = (progress * 100_000f).toLong(),
            durationMs = 100_000L,
            onSeek = {},
            trackHeight = 8.dp,
            thumbWidth = 4.dp,
            thumbHeight = 16.dp,
            showEndDot = false,
            style = style,
            bufferedMs = ((progress + 0.15f).coerceAtMost(1f) * 100_000f).toLong(),
            markers = PreviewMarkers,
            interactive = false,
            compact = true,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 14.dp),
        )
        Text(
            text = style.label,
            color = AnsuColors.TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .border(
                    border = if (selected) BorderStroke(2.dp, AnsuColors.Accent) else BorderStroke(1.dp, AnsuColors.StrokeGlass),
                    shape = shape,
                ),
        )
    }
}
