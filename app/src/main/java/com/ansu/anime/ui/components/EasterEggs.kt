package com.ansu.anime.ui.components

import android.content.Context
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow

enum class Egg { OWL, NANI, CONFETTI, SAKURA, FIREWORKS, BADGE, OP, BIRTHDAY, SPEED, CAT, BREAD, TOAST, ROLL, MORNING, MEOW, LOVE, SENPAI, POKE, TAB, DIZZY, BINGE }

object EasterEggs {
    val events = MutableSharedFlow<Egg>(extraBufferCapacity = 4)

    private var lastEpisode: String? = null
    private var lastStart = 0L
    private var inARow = 0

    private fun prefs(context: Context) = context.getSharedPreferences("easter_eggs", Context.MODE_PRIVATE)

    fun onSearch(text: String) {
        when (text.trim().lowercase()) {
            "nani" -> events.tryEmit(Egg.NANI)
            "bread" -> events.tryEmit(Egg.BREAD)
            "toast" -> events.tryEmit(Egg.TOAST)
            "meow" -> events.tryEmit(Egg.MEOW)
            "love" -> events.tryEmit(Egg.LOVE)
            "senpai" -> events.tryEmit(Egg.SENPAI)
            "ansu" -> events.tryEmit(Egg.CONFETTI)
        }
    }

    private var taps = 0
    private var lastTap = 0L

    private val runs = mutableMapOf<String, Pair<Int, Long>>()

    /** Fires [egg] when [key] is tapped [need] times with under 1.5 seconds between taps. */
    fun onRepeatTap(key: String, need: Int, egg: Egg) {
        val now = SystemClock.elapsedRealtime()
        val (count, last) = runs[key] ?: (0 to 0L)
        val next = if (now - last < 1_500L) count + 1 else 1
        runs[key] = next % need to now
        if (next == need) events.tryEmit(egg)
    }

    fun onAvatarTap() {
        val now = SystemClock.elapsedRealtime()
        taps = if (now - lastTap < 1_000L) taps + 1 else 1
        lastTap = now
        if (taps == 5) events.tryEmit(Egg.ROLL)
    }

    /** Once a day, when the app is opened between 6 and 9 AM. */
    fun onAppOpen(context: Context) {
        val today = java.time.LocalDate.now().toString()
        val now = java.time.LocalDateTime.now()
        if (now.dayOfWeek == java.time.DayOfWeek.FRIDAY && now.hour >= 18) {
            if (prefs(context).getString("binge", null) != today) {
                prefs(context).edit().putString("binge", today).apply()
                events.tryEmit(Egg.BINGE)
            }
            return
        }
        if (java.time.LocalTime.now().hour !in 6..8 || prefs(context).getString("morning", null) == today) return
        prefs(context).edit().putString("morning", today).apply()
        events.tryEmit(Egg.MORNING)
    }

    fun onRefresh() {
        if (Random.nextInt(50) == 0) events.tryEmit(Egg.SAKURA)
    }

    /** A new episode began. The owl visits on the 4th in a row, between 2 and 5 AM. */
    fun onEpisodeStart(key: String) {
        if (key == lastEpisode) return
        val now = SystemClock.elapsedRealtime()
        inARow = if (now - lastStart < 60 * 60_000L) inARow + 1 else 1
        lastEpisode = key
        lastStart = now
        if (inARow == 4 && java.time.LocalTime.now().hour in 2..4) events.tryEmit(Egg.OWL)
    }

    /** An episode was watched (90% reached). Each one counts once. */
    fun onEpisodeWatched(context: Context, show: String, episode: String) {
        val p = prefs(context)
        val seen = p.getStringSet("show:$show", emptySet()).orEmpty()
        if (episode in seen) return
        val next = seen + episode
        p.edit().putStringSet("show:$show", next).putInt("total", p.getInt("total", 0) + 1).apply()
        val day = "day:${java.time.LocalDate.now()}:$show"
        val today = p.getInt(day, 0) + 1
        p.edit().putInt(day, today).apply()
        if (today == 12) events.tryEmit(Egg.SPEED)
        if (next.size >= 100 && !p.getBoolean("badge", false)) {
            p.edit().putBoolean("badge", true).apply()
            events.tryEmit(Egg.BADGE)
        }
    }

    private var introStarted: String? = null

    /** Counts an opening only when it played from its first seconds to its last. */
    fun onIntro(context: Context, show: String, episode: String, position: Long, start: Long, end: Long) {
        val key = "$show/$episode"
        if (position < start + 5_000L) introStarted = key
        if (position < end - 3_000L || introStarted != key) return
        introStarted = null
        val p = prefs(context)
        val n = p.getInt("op:$show", 0) + 1
        p.edit().putInt("op:$show", n).apply()
        if (n == 5) events.tryEmit(Egg.OP)
    }

    fun onPlanningSize(context: Context, size: Int) {
        if (size < 100 || prefs(context).getBoolean("cat", false)) return
        prefs(context).edit().putBoolean("cat", true).apply()
        events.tryEmit(Egg.CAT)
    }

    fun hasBadge(context: Context) = prefs(context).getBoolean("badge", false)

    fun powerLevel(context: Context): String {
        val total = prefs(context).getInt("total", 0)
        val rank = when {
            total >= 1000 -> "It's over 9000 (spiritually)"
            total >= 300 -> "Elite binger"
            total >= 100 -> "Seasoned weeb"
            total >= 25 -> "Rising fighter"
            else -> "Village rookie"
        }
        return "Power level ${total * 10} • $rank"
    }
}

/** Drawn over the whole app. It takes no touches. [onShake] moves the app underneath for "nani". */
@Composable
fun EasterEggOverlay(onShake: (Float) -> Unit) {
    var egg by remember { mutableStateOf<Egg?>(null) }
    val t = remember { Animatable(0f) }
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        delay(3000L)
        EasterEggs.onAppOpen(context)
    }
    LaunchedEffect(Unit) {
        EasterEggs.events.collect {
            egg = it
            t.snapTo(0f)
            val ms = when (it) { Egg.NANI -> 700; Egg.OWL -> 5000; else -> 3500 }
            t.animateTo(1f, tween(ms, easing = LinearEasing)) {
                if (it == Egg.NANI) onShake(sin(value * 60f) * 30f * (1f - value))
            }
            onShake(0f)
            egg = null
        }
    }
    LaunchedEffect(Unit) {
        var year = java.time.LocalDate.now().year
        while (true) {
            delay(1000L)
            val now = java.time.LocalDate.now()
            if (now.year == year + 1 && now.dayOfYear == 1) EasterEggs.events.tryEmit(Egg.FIREWORKS)
            year = now.year
        }
    }
    val current = egg ?: return
    val colors = listOf(Color(0xFFFF5C8A), Color(0xFFFFD166), Color(0xFF5EEAD4), Color(0xFF8AB4FF))
    Canvas(Modifier.fillMaxSize()) {
        val p = t.value
        val w = size.width
        val h = size.height
        val dot = 4.dp.toPx()
        val r = Random(7)
        when (current) {
            Egg.NANI -> repeat(40) {
                val a = r.nextFloat() * 2f * PI.toFloat()
                val dir = Offset(cos(a), sin(a))
                val c = Offset(w / 2, h / 2)
                drawLine(Color.White.copy(alpha = 1f - p), c + dir * (w * (0.35f + r.nextFloat() * 0.2f)), c + dir * h, dot / 2)
            }
            Egg.CONFETTI, Egg.SAKURA, Egg.BADGE -> repeat(70) {
                val x = r.nextFloat() * w + sin(p * 9f + it) * 20.dp.toPx()
                val y = -r.nextFloat() * h * 0.6f + p * h * 1.7f
                val color = if (current == Egg.SAKURA) Color(0xFFFFB7D5) else colors[it % colors.size]
                drawOval(color, Offset(x, y), Size(dot * 2.2f, dot * 1.3f))
            }
            Egg.FIREWORKS -> repeat(6) { burst ->
                val c = Offset(w * (0.15f + r.nextFloat() * 0.7f), h * (0.15f + r.nextFloat() * 0.45f))
                val q = (p * 2.2f - burst * 0.22f).coerceIn(0f, 1f)
                if (q > 0f && q < 1f) repeat(30) {
                    val a = it / 30f * 2f * PI.toFloat()
                    drawCircle(colors[burst % 4].copy(alpha = 1f - q), dot, c + Offset(cos(a), sin(a) + q * 0.3f) * (q * w * 0.3f))
                }
            }
            Egg.BIRTHDAY -> repeat(12) {
                val x = r.nextFloat() * w
                val y = h * (1.1f + r.nextFloat() * 0.3f) - p * h * 1.6f
                drawLine(Color.White, Offset(x, y), Offset(x, y + dot * 12), dot / 4)
                drawOval(colors[it % 4], Offset(x - dot * 4, y - dot * 10), Size(dot * 8, dot * 10))
            }
            Egg.BREAD, Egg.ROLL, Egg.MORNING -> repeat(30) {
                val x = r.nextFloat() * w
                val y = -r.nextFloat() * h * 0.6f + p * h * 1.7f
                val crust = Color(0xFFB5752F)
                if (current == Egg.ROLL) {
                    drawCircle(crust, dot * 4, Offset(x, y))
                    drawCircle(Color(0xFFE8B66B), dot * 2.5f, Offset(x, y - dot))
                } else {
                    val round = androidx.compose.ui.geometry.CornerRadius(dot * 4)
                    drawRoundRect(crust, Offset(x, y), Size(dot * 11, dot * 7), round)
                    repeat(3) { cut ->
                        val cx = x + dot * (3 + cut * 2.5f)
                        drawLine(Color(0xFFF2D29B), Offset(cx, y + dot), Offset(cx - dot, y + dot * 3), dot * 0.7f)
                    }
                }
            }
            Egg.TOAST -> {
                val side = w * 0.4f
                val y = h - sin(p * PI.toFloat()) * h * 0.45f
                val round = androidx.compose.ui.geometry.CornerRadius(side * 0.2f)
                drawRoundRect(Color(0xFFA8651F), Offset((w - side) / 2, y), Size(side, side), round)
                drawRoundRect(Color(0xFFF0C27A), Offset((w - side * 0.8f) / 2, y + side * 0.1f), Size(side * 0.8f, side * 0.8f), round)
            }
            Egg.LOVE -> repeat(40) {
                val x = r.nextFloat() * w
                val y = h * (1f + r.nextFloat() * 0.6f) - p * h * 1.8f
                val pink = Color(0xFFFF5C8A)
                drawCircle(pink, dot * 2, Offset(x - dot * 1.5f, y))
                drawCircle(pink, dot * 2, Offset(x + dot * 1.5f, y))
                val tip = androidx.compose.ui.graphics.Path().apply {
                    moveTo(x - dot * 3.3f, y + dot)
                    lineTo(x + dot * 3.3f, y + dot)
                    lineTo(x, y + dot * 5)
                    close()
                }
                drawPath(tip, pink)
            }
            else -> Unit
        }
    }
    val message = when (current) {
        Egg.OWL -> "🦉 bro… sleep?"
        Egg.BADGE -> "🏅 Filler survivor unlocked"
        Egg.FIREWORKS -> "Happy New Year! 🎆"
        Egg.NANI -> "NANI?!"
        Egg.BREAD -> "Let him cook… bake 🍞"
        Egg.TOAST -> "Toast is ready! 🍞"
        Egg.ROLL -> "You're on a roll 🥐"
        Egg.MORNING -> "Fresh bread, fresh episodes. Morning! 🥖"
        Egg.MEOW -> "🐱 meow"
        Egg.LOVE -> "Love you too 💗"
        Egg.SENPAI -> "Senpai noticed you ✨"
        Egg.POKE -> "Stop poking me 😤"
        Egg.TAB -> "It's already open, bro"
        Egg.DIZZY -> "Your avatar is dizzy 😵"
        Egg.BINGE -> "Weekend binge mode 🍿"
        Egg.OP -> "Certified OP enjoyer 🎵"
        Egg.BIRTHDAY -> "Happy birthday! 🎂"
        Egg.SPEED -> "12 in one day… you okay bro?"
        Egg.CAT -> "🐱 you're never finishing these"
        else -> return
    }
    Box(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Text(
            message,
            color = Color.White,
            fontSize = 18.sp,
            modifier = Modifier.align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp),
        )
    }
}
