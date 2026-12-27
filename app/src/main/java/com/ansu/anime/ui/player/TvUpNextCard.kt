package com.ansu.anime.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ansu.anime.core.model.SEpisode

/** Corners that ease into the sides, like a squircle, at any width. */
private fun squircle(radiusFraction: Float) = GenericShape { size, _ ->
    val r = size.minDimension * radiusFraction
    val k = r * 0.08f
    moveTo(r, 0f)
    lineTo(size.width - r, 0f)
    cubicTo(size.width - k, 0f, size.width, k, size.width, r)
    lineTo(size.width, size.height - r)
    cubicTo(size.width, size.height - k, size.width - k, size.height, size.width - r, size.height)
    lineTo(r, size.height)
    cubicTo(k, size.height, 0f, size.height - k, 0f, size.height - r)
    lineTo(0f, r)
    cubicTo(0f, k, k, 0f, r, 0f)
    close()
}

// Made once: a new shape on each position tick would rebuild the outlines every time.
private val CardShape = squircle(0.36f)
private val ThumbShape = squircle(0.25f)

/**
 * The TV "next episode" box: thumbnail, title and a countdown ring in a see-through squircle at the top.
 * The remote is handled by the player behind it.
 */
@Composable
internal fun TvUpNextCard(
    episode: SEpisode,
    fallbackImage: String?,
    remainingMs: Long,
    modifier: Modifier = Modifier,
) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 300f)) }
    // The position arrives in steps; this keeps the ring draining smoothly between them.
    val left by animateFloatAsState(
        (remainingMs / 20_000f).coerceIn(0f, 1f),
        tween(500, easing = LinearEasing),
        label = "upNextRing",
    )
    Row(
        modifier
            .padding(top = 28.dp)
            .graphicsLayer {
                translationY = (enter.value - 1f) * (size.height + 28.dp.toPx())
                alpha = enter.value.coerceIn(0f, 1f)
            }
            .clip(CardShape)
            .background(Color(0x991B1D27))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CardShape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AsyncImage(
            model = episode.thumbnailUrl ?: fallbackImage,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.width(128.dp).height(72.dp).clip(ThumbShape).background(Color(0xFF0F1015)),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Playing Ep ${episode.episodeNumber.toString().removeSuffix(".0")} in", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("OK to play now, Back to cancel", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
        }
        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(3.dp)) {
                val stroke = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(Color.White.copy(alpha = 0.18f), style = stroke)
                drawArc(Color.White, startAngle = -90f, sweepAngle = 360f * left, useCenter = false, style = stroke)
            }
            Text("${(remainingMs + 999) / 1000}", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}
