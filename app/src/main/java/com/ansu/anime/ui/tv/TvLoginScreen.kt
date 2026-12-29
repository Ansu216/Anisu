package com.ansu.anime.ui.tv

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.ansu.anime.ui.theme.AnsuColors
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.Encoder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF0B0D16)
private val QrPink = Color(0xFFC14F9E)

/** The user's accent leads; the plain white default gets Anisu-night violet, pink and blue instead. */
private fun flowColors(accent: Color): List<Color> =
    if (accent.luminance() > 0.85f) listOf(Color(0xFF8B6CFF), Color(0xFFFF6FB5), Color(0xFF4FC3FF))
    else listOf(accent, Color(accent.blue, accent.red, accent.green), Color(accent.green, accent.blue, accent.red))

@Composable
fun TvLoginScreen(url: String?) {
    val colors = flowColors(AnsuColors.Accent)
    val clock = rememberInfiniteTransition(label = "tvLogin")
    val flow by clock.animateFloat(0f, 1f, infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart), label = "flow")
    val spin by clock.animateFloat(0f, 360f, infiniteRepeatable(tween(5_000, easing = LinearEasing), RepeatMode.Restart), label = "spin")

    Box(Modifier.fillMaxSize().background(Color(0xFF07080B)), contentAlignment = Alignment.Center) {
        // Slow clouds of colour drifting around each other.
        Canvas(Modifier.fillMaxSize()) {
            colors.forEachIndexed { i, color ->
                val angle = (flow + i / 3f) * 2f * PI.toFloat()
                val spot = Offset(size.width * (0.5f + 0.38f * cos(angle)), size.height * (0.5f + 0.40f * sin(angle * (if (i == 1) -1 else 1))))
                val radius = size.width * 0.42f
                drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.34f), Color.Transparent), spot, radius), radius, spot)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(48.dp)) {
            if (url != null) QrCard(url, colors, spin)
            Column(Modifier.width(380.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (url != null) "Set up with your phone" else "No network",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                val steps = if (url != null) {
                    listOf("Sign in to AniList in Anisu on your phone", "Scan the code with your camera, on the same Wi-Fi", "Tap Open Anisu and confirm")
                } else {
                    listOf("Connect this TV to Wi-Fi or Ethernet", "Press Back and open this screen again")
                }
                steps.forEachIndexed { i, step -> Step(i + 1, step, colors) }
                // Shown so it can be typed into the phone's browser to test the connection.
                url?.let { Text("Address: ${it.substringBefore("/#")}", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp) }
            }
        }
    }
}

@Composable
private fun Step(number: Int, text: String, colors: List<Color>) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.width(380.dp).clip(shape).background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), shape).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(Brush.linearGradient(colors)), contentAlignment = Alignment.Center) {
            Text("$number", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Text(text, color = Color.White, fontSize = 16.sp)
    }
}

/** White card inside a turning ring of colour: connected rounded modules, rounded corner eyes and the app icon in the middle. */
@Composable
private fun QrCard(url: String, colors: List<Color>, spin: Float) {
    val context = LocalContext.current
    // The highest error correction keeps the code readable with the icon covering its centre.
    val matrix = remember(url) { Encoder.encode(url, ErrorCorrectionLevel.H).matrix }
    val icon = remember { context.packageManager.getApplicationIcon(context.applicationInfo).toBitmap(144, 144).asImageBitmap() }
    Box(Modifier.size(300.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val ring = colors + colors.first()
            // The glow and the ring share one turning gradient.
            listOf(18.dp to 0.18f, 10.dp to 0.35f, 4.dp to 1f).forEach { (width, alpha) ->
                val inset = 12.dp.toPx()
                val phase = spin / 360f
                val brush = Brush.linearGradient(
                    ring,
                    start = Offset(size.width * (0.5f + 0.5f * cos(phase * 2f * PI.toFloat())), size.height * (0.5f + 0.5f * sin(phase * 2f * PI.toFloat()))),
                    end = Offset(size.width * (0.5f - 0.5f * cos(phase * 2f * PI.toFloat())), size.height * (0.5f - 0.5f * sin(phase * 2f * PI.toFloat()))),
                )
                drawRoundRect(
                    brush,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - 2 * inset, size.height - 2 * inset),
                    cornerRadius = CornerRadius(32.dp.toPx()),
                    style = Stroke(width.toPx()),
                    alpha = alpha,
                )
            }
            // A sparkle twinkling near two of the corners.
            listOf(Offset(size.width - 8.dp.toPx(), 14.dp.toPx()), Offset(10.dp.toPx(), size.height - 12.dp.toPx())).forEachIndexed { i, at ->
                val pulse = 0.6f + 0.4f * sin((spin + i * 180f) * PI.toFloat() / 180f)
                val long = 14.dp.toPx() * pulse
                rotate(45f * i, at) {
                    drawLine(Color.White, at.copy(x = at.x - long), at.copy(x = at.x + long), 2.dp.toPx())
                    drawLine(Color.White, at.copy(y = at.y - long), at.copy(y = at.y + long), 2.dp.toPx())
                }
            }
        }
        Box(Modifier.size(260.dp).clip(RoundedCornerShape(26.dp)).background(Color.White).padding(18.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val count = matrix.width
                val cell = size.width / count
                fun isEye(x: Int, y: Int) = (x < 7 && y < 7) || (x >= count - 7 && y < 7) || (x < 7 && y >= count - 7)
                fun on(x: Int, y: Int) = x < count && y < count && matrix.get(x, y).toInt() == 1 && !isEye(x, y)
                // Neighbouring modules flow into one another, with rounded ends and corners.
                val half = cell / 2f
                for (x in 0 until count) for (y in 0 until count) {
                    if (!on(x, y)) continue
                    val centre = Offset((x + 0.5f) * cell, (y + 0.5f) * cell)
                    drawCircle(QrPink, half, centre)
                    if (on(x + 1, y)) drawRect(QrPink, Offset(centre.x, centre.y - half), Size(cell, cell))
                    if (on(x, y + 1)) drawRect(QrPink, Offset(centre.x - half, centre.y), Size(cell, cell))
                }
                listOf(0 to 0, count - 7 to 0, 0 to count - 7).forEach { (x, y) ->
                    fun square(inset: Float, side: Float, color: Color, corner: Float) = drawRoundRect(
                        color,
                        topLeft = Offset((x + inset) * cell, (y + inset) * cell),
                        size = Size(side * cell, side * cell),
                        cornerRadius = CornerRadius(corner * cell),
                    )
                    square(0f, 7f, QrPink, 2.4f)
                    square(1f, 5f, Color.White, 1.6f)
                    square(2f, 3f, QrPink, 1.1f)
                }
            }
            // The app icon in a round badge, with a white gap around it.
            Box(Modifier.size(52.dp).clip(CircleShape).background(Color.White).padding(4.dp)) {
                Image(icon, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape))
            }
        }
    }
}
