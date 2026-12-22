package com.ansu.anime.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/** A heart that pops and throws a few dots when it is switched on. Opening a liked show does not replay it. */
@Composable
fun PopHeart(liked: Boolean, icon: ImageVector, description: String, tint: Color, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(1f) }
    val burst = remember { Animatable(1f) }
    var before by remember { mutableStateOf(liked) }
    LaunchedEffect(liked) {
        val turnedOn = liked && !before
        before = liked
        if (!turnedOn) {
            scale.snapTo(1f)
            burst.snapTo(1f)
            return@LaunchedEffect
        }
        burst.snapTo(0f)
        scale.snapTo(0.6f)
        scale.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
    }
    // Run beside the pop, not after it.
    LaunchedEffect(liked) { if (liked && burst.value < 1f) burst.animateTo(1f, tween(400)) }
    Box(
        Modifier.drawBehind {
            val t = burst.value
            if (t > 0f && t < 1f) {
                repeat(6) { i ->
                    val angle = Math.PI * 2 * i / 6
                    val reach = size.minDimension * (0.5f + 0.45f * t)
                    drawCircle(
                        color = Color(0xFFFF5A7A).copy(alpha = 1f - t),
                        radius = 2.dp.toPx() * (1f - t * 0.5f),
                        center = center + Offset((reach * kotlin.math.cos(angle)).toFloat(), (reach * kotlin.math.sin(angle)).toFloat()),
                    )
                }
            }
        },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        )
    }
}

/** Text whose changed characters roll up into place. */
@Composable
fun RollingText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    Row(modifier) {
        text.forEachIndexed { i, char ->
            // Keyed from the right, so digits keep their place when the text gets shorter.
            androidx.compose.runtime.key(text.length - i) {
                AnimatedContent(
                    targetState = char,
                    transitionSpec = { slideInVertically(tween(220)) { it } togetherWith slideOutVertically(tween(220)) { -it } },
                    label = "rollingChar",
                ) { shown -> androidx.compose.material3.Text(shown.toString(), style = style, maxLines = 1, softWrap = false) }
            }
        }
    }
}
