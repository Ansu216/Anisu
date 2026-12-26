package com.ansu.anime.ui.player

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.ui.theme.AnsuColors

/** Text colours offered for subtitles (ARGB). */
internal val SubtitleTextColors: List<Int> = listOf(
    0xFFFFFFFF, // white
    0xFFFFE066, // soft yellow
    0xFF7DF9FF, // cyan
    0xFF8CFF98, // mint green
    0xFFFFA6C9, // pink
    0xFFFFB347, // orange
).map { it.toInt() }

/** Background colours offered behind subtitles (ARGB); the density slider decides how solid they are. */
internal val SubtitleBgColors: List<Int> = listOf(
    0xFF000000, // black
    0xFF2B2B33, // charcoal
    0xFF14213D, // navy
    0xFF3B1F5C, // purple
    0xFF5C1F2B, // maroon
    0xFFFFFFFF, // white
).map { it.toInt() }

/** [bgColor] with [opacity] percent applied to its alpha. */
internal fun subtitleBackgroundArgb(bgColor: Int, opacity: Int): Int =
    ((opacity.coerceIn(0, 100) * 255 / 100) shl 24) or (bgColor and 0x00FFFFFF)

/** A row of round colour swatches; the picked one has an accent ring and a tick. */
@Composable
internal fun ColorSwatchRow(colors: List<Int>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()).padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        colors.forEach { argb ->
            val isSelected = argb == selected
            val color = Color(argb)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) AnsuColors.Accent else Color.Gray.copy(alpha = 0.6f),
                        shape = CircleShape,
                    )
                    .clickable { onSelect(argb) },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = tx(R.string.ui_b_495),
                        tint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

/**
 * Live preview of the subtitle style on a stand-in video frame. The text is drawn a little smaller than on a
 * full-screen video because the preview box is smaller; colours, background and height follow the settings.
 */
@Composable
internal fun SubtitlePreview(
    size: Int,
    height: Int,
    textColor: Int,
    bgColor: Int,
    bgOpacity: Int,
    modifier: Modifier = Modifier,
    roundedBg: Boolean = true,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(12.dp)),
    ) {
        PreviewScene(Modifier.matchParentSize())
        Text(
            text = tx(R.string.ui_b_551),
            color = Color(textColor),
            fontSize = (size * 0.6f).sp,
            textAlign = TextAlign.Center,
            style = TextStyle(shadow = Shadow(color = Color.Black, blurRadius = 4f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = maxHeight * (height / 100f), start = 12.dp, end = 12.dp)
                .background(Color(bgColor).copy(alpha = bgOpacity / 100f), RoundedCornerShape(if (roundedBg) 6.dp else 0.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

/** A stand-in video frame for the previews: a sunset over hills, so white controls and subtitles are judged on light and dark. */
@Composable
internal fun PreviewScene(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF1B1F4B), Color(0xFF6C4A8E), Color(0xFFE8788A), Color(0xFFFFC27A))))
        val sun = androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.56f)
        drawCircle(Brush.radialGradient(listOf(Color(0x99FFE9B0), Color.Transparent), sun, h * 0.45f), h * 0.45f, sun)
        drawCircle(Color(0xFFFFE9B0), h * 0.13f, sun)
        for (i in 0 until 28) {
            drawCircle(Color.White.copy(alpha = 0.7f), h * 0.004f * (1 + i % 2), androidx.compose.ui.geometry.Offset(w * ((i * 37) % 100) / 100f, h * ((i * 53) % 34) / 100f))
        }
        fun hill(color: Color, base: Float, rise: Float, shift: Float) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * base)
                for (i in 0 until 4) {
                    val x = w * i / 4f
                    quadraticBezierTo(x + w / 8f, h * (base - rise * (if ((i + shift.toInt()) % 2 == 0) 1f else 0.35f)), x + w / 4f, h * base)
                }
                lineTo(w, h)
                close()
            }
            drawPath(path, color)
        }
        hill(Color(0xFF7D4F86), 0.70f, 0.24f, 0f)
        hill(Color(0xFF4A3266), 0.80f, 0.22f, 1f)
        hill(Color(0xFF221A3D), 0.91f, 0.16f, 0f)
    }
}
