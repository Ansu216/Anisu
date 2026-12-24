package com.ansu.anime.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * [target] with its digits decoding left to right, the first time it shows and when it changes. Letters are left
 * alone so text stays readable, and a number that keeps changing (a download's percentage) is shown as it is.
 */
@Composable
fun decodingNumbers(target: String): String {
    var played by rememberSaveable { mutableStateOf("") }
    var shown by remember { mutableStateOf(target) }
    var running by remember { mutableStateOf(false) }
    val lastChange = remember { longArrayOf(0L) }
    LaunchedEffect(target) {
        val now = android.os.SystemClock.uptimeMillis()
        val rapid = lastChange[0] != 0L && now - lastChange[0] < 1_000L
        lastChange[0] = now
        if (played != target && !rapid && target.any { it.isDigit() }) {
            running = true
            val steps = 12
            for (step in 0..steps) {
                val done = target.length * step / steps
                shown = target.take(done) + target.drop(done).map {
                    if (it.isDigit()) ('0'..'9').random() else it
                }.joinToString("")
                kotlinx.coroutines.delay(40)
            }
        }
        played = target
        running = false
    }
    return if (running) shown else target
}
