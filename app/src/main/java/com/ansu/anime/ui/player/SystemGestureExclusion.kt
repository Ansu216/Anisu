package com.ansu.anime.ui.player

import android.os.Build
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView

/**
 * Asks the system not to claim touches that start on this element (the back swipe at the screen edge, for
 * instance). The Compose version this project uses does not ship `Modifier.systemGestureExclusion`, so this is
 * the same thing written against the View API. Android 10 and newer only; it does nothing on older versions.
 */
fun Modifier.systemGestureExclusion(): Modifier = composed {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@composed this
    val view = LocalView.current
    var rect by remember { mutableStateOf<android.graphics.Rect?>(null) }
    DisposableEffect(view, rect) {
        val current = rect
        view.systemGestureExclusionRects = if (current != null) listOf(current) else emptyList()
        onDispose { view.systemGestureExclusionRects = emptyList() }
    }
    onGloballyPositioned { coordinates ->
        val b = coordinates.boundsInWindow()
        val next = android.graphics.Rect(b.left.toInt(), b.top.toInt(), b.right.toInt(), b.bottom.toInt())
        if (next != rect) rect = next
    }
}
