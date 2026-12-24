package com.ansu.anime.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.IconMotion
import com.ansu.anime.ui.components.iconMotion
import com.ansu.anime.ui.components.rememberIconMotion
import kotlinx.coroutines.launch

/** Appearance > Player > Animated icons. */
val LocalAnimatedPlayerIcons = staticCompositionLocalOf { false }

/** A [BouncyIconButton] whose icon plays [motion] on each tap, when animated icons are on. */
@Composable
internal fun PlayerIconButton(
    motion: IconMotion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val animated = LocalAnimatedPlayerIcons.current
    val state = rememberIconMotion(motion)
    val scope = rememberCoroutineScope()
    BouncyIconButton(
        onClick = {
            if (animated) scope.launch { state.play() }
            onClick()
        },
        modifier = modifier,
        enabled = enabled,
    ) {
        Box(Modifier.iconMotion(state)) { content() }
    }
}

/** Plays [motion] each time [key] changes (not on first showing), for glyphs that swap, like play / pause. */
@Composable
internal fun Modifier.motionOnChange(key: Any, motion: IconMotion): Modifier {
    val animated = LocalAnimatedPlayerIcons.current
    val state = rememberIconMotion(motion)
    val last = remember { mutableStateOf(key) }
    LaunchedEffect(key) {
        if (last.value != key) {
            last.value = key
            if (animated) state.play()
        }
    }
    return iconMotion(state)
}
