package com.ansu.anime.ui.components

import kotlinx.coroutines.launch
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import kotlin.random.Random

/** Newly typed letters rise into place from small and faint. */
@Composable
fun rememberRisingLetters(value: String, color: Color): VisualTransformation {
    var previous by remember { mutableStateOf(value) }
    val letters = remember { mutableListOf<RisingLetter>() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    // Worked out while composing, so a new letter is never drawn full size for one frame first.
    if (value != previous) {
        val start = previous.commonPrefixWith(value).length
        letters.removeAll { it.index >= start || it.progress.value >= 1f }
        for (i in start until start + (value.length - previous.length).coerceAtLeast(0)) letters += RisingLetter(i)
        previous = value
    }
    LaunchedEffect(value) {
        letters.filter { !it.started }.forEach { letter ->
            letter.started = true
            scope.launch { letter.progress.animateTo(1f, tween(230, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) }
        }
    }
    val moving = letters.map { it.index to it.progress.value }.filter { it.second < 1f }
    return VisualTransformation { text ->
        val styled = AnnotatedString.Builder(text)
        moving.forEach { (i, p) ->
            if (i < text.length) {
                styled.addStyle(
                    SpanStyle(
                        color = color.copy(alpha = 0.2f + 0.8f * p),
                        fontSize = (0.55f + 0.45f * p).em,
                        baselineShift = BaselineShift(-0.55f * (1f - p)),
                    ),
                    i,
                    i + 1,
                )
            }
        }
        TransformedText(styled.toAnnotatedString(), OffsetMapping.Identity)
    }
}

private class RisingLetter(val index: Int) {
    val progress = Animatable(0f)
    var started = false
}

private class TypeDust(val x: Float, val y: Float, val dx: Float, val dy: Float, val r: Float)

/**
 * Deleted letters crumble into dust that drifts off to the right. [cursorX] is where the text ends now, in pixels.
 */
@Composable
fun DeleteDust(value: String, cursorX: Float, color: Color, modifier: Modifier = Modifier) {
    val last = remember { arrayOf<Any>(value, cursorX) }
    var dust by remember { mutableStateOf(emptyList<TypeDust>()) }
    val progress = remember { Animatable(1f) }
    val latestX by rememberUpdatedState(cursorX)
    LaunchedEffect(value) {
        // One frame on, the field has laid the new text out and the cursor position is the new one.
        androidx.compose.runtime.withFrameNanos { }
        val oldText = last[0] as String
        val oldX = last[1] as Float
        last[0] = value
        last[1] = if (value.isEmpty()) 0f else latestX
        if (value.length < oldText.length) {
            val from = if (value.isEmpty()) 0f else latestX
            val to = maxOf(oldX, from + 12f)
            val count = ((oldText.length - value.length) * 14).coerceAtMost(90)
            dust = List(count) {
                TypeDust(
                    x = from + Random.nextFloat() * (to - from),
                    y = Random.nextFloat() - 0.5f,
                    dx = 10f + Random.nextFloat() * 34f,
                    dy = -Random.nextFloat() * 12f + 3f,
                    r = 0.6f + Random.nextFloat() * 1.3f,
                )
            }
            progress.snapTo(0f)
        }
        if (progress.value < 1f) progress.animateTo(1f, tween(((1f - progress.value) * 520).toInt(), easing = LinearEasing))
    }
    LaunchedEffect(cursorX) {
        androidx.compose.runtime.withFrameNanos { }
        androidx.compose.runtime.withFrameNanos { }
        last[1] = latestX
    }
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val d = 1.dp.toPx()
        dust.forEach {
            drawCircle(
                color = color.copy(alpha = 1f - p),
                radius = it.r * d * (1f - 0.5f * p),
                center = Offset(it.x + it.dx * d * p, size.height / 2f + it.y * 12f * d + it.dy * d * p),
            )
        }
    }
}

private const val GLYPHS = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789#%*+=<>$^"

/** When [target] changes, it decodes from scrambled characters, left to right. */
@Composable
fun decodingText(target: String): String {
    var shown by remember { mutableStateOf(target) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(target) {
        if (first || target.endsWith("…")) {
            first = false
            shown = target
            return@LaunchedEffect
        }
        val steps = 18
        for (step in 0..steps) {
            val done = target.length * step / steps
            shown = target.take(done) + target.drop(done).map {
                if (it == ' ' || it == '·') it else GLYPHS.random()
            }.joinToString("")
            kotlinx.coroutines.delay(38)
        }
        shown = target
    }
    return shown
}
