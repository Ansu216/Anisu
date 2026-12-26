package com.ansu.anime.ui.components

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.delay

/** The app-wide snackbar, shown by the host in MainActivity. */
object AppSnackbar {
    val host = SnackbarHostState()

    /** Offers Undo; true when it was tapped. */
    suspend fun offerUndo(message: String): Boolean {
        host.currentSnackbarData?.dismiss()
        return host.showSnackbar(message, actionLabel = "Undo", duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed
    }
}

/** The green "watched" tick. It pops in with a spring; [delayMs] staggers several into a ripple. */
@Composable
fun WatchedTick(watched: Boolean, delayMs: Long, modifier: Modifier = Modifier) {
    // Rows that are already watched when they scroll in show the tick at once.
    val scale = remember { Animatable(if (watched) 1f else 0f) }
    LaunchedEffect(watched) {
        if (watched) {
            if (scale.value < 1f) delay(delayMs)
            scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f))
        } else {
            scale.snapTo(0f)
        }
    }
    if (watched) {
        Box(
            modifier.size(20.dp)
                .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                .background(Color(0xFF2E9E5B), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Check, contentDescription = tx(R.string.ui_b_214), tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

/** Placeholder rows while the episode list loads. */
@Composable
fun EpisodeSkeleton(rows: Int = 4) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        repeat(rows) {
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                SkeletonBlock(Modifier.width(120.dp).height(68.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(14.dp))
                    Spacer(Modifier.height(10.dp))
                    SkeletonBlock(Modifier.fillMaxWidth().height(10.dp))
                    Spacer(Modifier.height(6.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.5f).height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun SkeletonBlock(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(8.dp)).background(AnsuColors.BackgroundElevated).shimmer())
}
