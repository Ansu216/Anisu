package com.ansu.anime.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle

/** An icon that pops when [liked] turns on. It stays still on first show and on unlike. */
@Composable
fun PopHeart(
    liked: Boolean,
    icon: ImageVector,
    description: String?,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(1f) }
    val wasLiked = remember { mutableStateOf(liked) }
    LaunchedEffect(liked) {
        val turnedOn = liked && !wasLiked.value
        wasLiked.value = liked
        if (turnedOn) {
            scale.animateTo(1.35f, tween(120))
            scale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
        } else {
            scale.snapTo(1f)
        }
    }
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

/** A single line of text that rolls upward when it changes. */
@Composable
fun RollingText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = text,
        modifier = modifier,
        transitionSpec = {
            (slideInVertically { it } + fadeIn()) togetherWith
                (slideOutVertically { -it } + fadeOut()) using SizeTransform(clip = true)
        },
        label = "rollingText",
    ) { value ->
        Text(text = value, style = style, maxLines = 1)
    }
}
