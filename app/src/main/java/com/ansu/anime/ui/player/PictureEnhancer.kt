@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.ansu.anime.ui.player

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import android.content.Context
import android.opengl.GLES20
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ansu.anime.ui.theme.AnsuColors
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import androidx.media3.exoplayer.ExoPlayer
import java.util.WeakHashMap

private val NEUTRAL = listOf(0f, 0f, 1f, 1f)
private val RANGES = listOf(0f..1f, 0f..1f, 0.5f..1.8f, 0.5f..1.8f)
private val LABELS = listOf("Sharpen", "Clarity", "Color", "Contrast")
private val PRESETS = listOf(
    tx(R.string.ui_b_438) to NEUTRAL,
    tx(R.string.ui_b_470) to listOf(0.6f, 0.25f, 1.05f, 1.08f),
    "Vivid" to listOf(0.25f, 0.3f, 1.3f, 1.12f),
    tx(R.string.ui_b_471) to listOf(0.2f, 0.2f, 1.1f, 1.28f),
)

/** Shared by the panel and the shader (which reads it on the GL thread). */
object Enhancer {
    var values by mutableStateOf(NEUTRAL)
    var comparing by mutableStateOf(false)
    var upscale by mutableStateOf(false)
    /** AI upscaling: 0 off, 1 fast (S), 2 quality (M). */
    var ai by mutableStateOf(0)
    private val applied = WeakHashMap<ExoPlayer, Pair<Boolean, Int>>()

    fun load(context: Context) {
        val p = context.getSharedPreferences("anisu_enhancer", Context.MODE_PRIVATE)
        values = NEUTRAL.mapIndexed { i, d -> p.getFloat("v$i", d) }
        upscale = p.getBoolean("upscale4k", false)
        ai = p.getInt("ai", 0)
    }

    fun save(context: Context) {
        val e = context.getSharedPreferences("anisu_enhancer", Context.MODE_PRIVATE).edit()
        values.forEachIndexed { i, v -> e.putFloat("v$i", v) }
        e.putBoolean("upscale4k", upscale)
        e.putInt("ai", ai)
        e.apply()
    }

    /** Adds the effect only once it is wanted, so "Off" from the start costs nothing. */
    fun attach(player: ExoPlayer, context: Context) {
        val had = applied[player]
        val wanted = upscale to ai
        if (had == wanted || (had == null && !upscale && ai == 0 && values == NEUTRAL)) return
        val running = player.playbackState != androidx.media3.common.Player.STATE_IDLE
        if (running) player.stop()
        val passes = Anime4k.load(context, ai)
        // The AI pass replaces the bicubic resize; the sliders still apply after it.
        player.setVideoEffects(
            listOfNotNull(passes?.let { Anime4kEffect(it) }, EnhanceEffect(upscale && passes == null)),
        )
        if (running) player.prepare()
        applied[player] = wanted
    }
}

private class EnhanceEffect(private val upscale: Boolean) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram = EnhanceProgram(useHdr, upscale)
}

private const val VERTEX = """
attribute vec4 aFramePosition;
varying vec2 vTex;
void main() { gl_Position = aFramePosition; vTex = aFramePosition.xy * 0.5 + 0.5; }
"""

private const val FRAGMENT = """
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif
uniform sampler2D uTex;
uniform float uUpscale;
uniform vec2 uStep;
uniform float uSharpen, uClarity, uColor, uContrast;
varying vec2 vTex;
vec3 around(float r) {
  vec2 s = uStep * r;
  return (texture2D(uTex, vTex + vec2(s.x, 0.0)).rgb + texture2D(uTex, vTex - vec2(s.x, 0.0)).rgb
        + texture2D(uTex, vTex + vec2(0.0, s.y)).rgb + texture2D(uTex, vTex - vec2(0.0, s.y)).rgb) * 0.25;
}
// Catmull-Rom resampling in 9 taps, clamped to the four nearest pixels so lines get no halos.
vec3 bicubic(vec2 uv) {
  vec2 p = uv / uStep;
  vec2 c = floor(p - 0.5) + 0.5;
  vec2 f = p - c;
  vec2 w0 = f * (-0.5 + f * (1.0 - 0.5 * f));
  vec2 w1 = 1.0 + f * f * (-2.5 + 1.5 * f);
  vec2 w2 = f * (0.5 + f * (2.0 - 1.5 * f));
  vec2 w3 = f * f * (-0.5 + 0.5 * f);
  vec2 w12 = w1 + w2;
  vec2 a = (c - 1.0) * uStep;
  vec2 m = (c + w2 / w12) * uStep;
  vec2 b = (c + 2.0) * uStep;
  vec3 sum =
      (texture2D(uTex, vec2(a.x, a.y)).rgb * w0.x + texture2D(uTex, vec2(m.x, a.y)).rgb * w12.x + texture2D(uTex, vec2(b.x, a.y)).rgb * w3.x) * w0.y
    + (texture2D(uTex, vec2(a.x, m.y)).rgb * w0.x + texture2D(uTex, vec2(m.x, m.y)).rgb * w12.x + texture2D(uTex, vec2(b.x, m.y)).rgb * w3.x) * w12.y
    + (texture2D(uTex, vec2(a.x, b.y)).rgb * w0.x + texture2D(uTex, vec2(m.x, b.y)).rgb * w12.x + texture2D(uTex, vec2(b.x, b.y)).rgb * w3.x) * w3.y;
  vec3 p00 = texture2D(uTex, c * uStep).rgb;
  vec3 p10 = texture2D(uTex, (c + vec2(1.0, 0.0)) * uStep).rgb;
  vec3 p01 = texture2D(uTex, (c + vec2(0.0, 1.0)) * uStep).rgb;
  vec3 p11 = texture2D(uTex, (c + vec2(1.0, 1.0)) * uStep).rgb;
  return clamp(sum, min(min(p00, p10), min(p01, p11)), max(max(p00, p10), max(p01, p11)));
}
void main() {
  vec3 base = uUpscale > 0.5 ? bicubic(vTex) : texture2D(uTex, vTex).rgb;
  vec3 c = base + (base - around(1.0)) * uSharpen * 1.5 + (base - around(6.0)) * uClarity * 0.6;
  float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));
  c = mix(vec3(luma), c, uColor);
  c = (c - 0.5) * uContrast + 0.5;
  gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
"""

private class EnhanceProgram(useHdr: Boolean, private val upscale: Boolean) : BaseGlShaderProgram(useHdr, 1) {
    private val program = GlProgram(VERTEX, FRAGMENT).apply {
        setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
    }
    private var step = floatArrayOf(0f, 0f)

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        step = floatArrayOf(1f / inputWidth, 1f / inputHeight)
        if (!upscale) return Size(inputWidth, inputHeight)
        // Fit inside 4K (either way up), keeping the shape; a video that is already that big is left alone.
        val long = maxOf(inputWidth, inputHeight)
        val short = minOf(inputWidth, inputHeight)
        val scale = minOf(3840f / long, 2160f / short).coerceAtLeast(1f)
        return Size((inputWidth * scale).toInt(), (inputHeight * scale).toInt())
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            val v = if (Enhancer.comparing) NEUTRAL else Enhancer.values
            program.use()
            program.setSamplerTexIdUniform("uTex", inputTexId, 0)
            program.setFloatsUniform("uStep", step)
            program.setFloatUniform("uUpscale", if (upscale && !Enhancer.comparing) 1f else 0f)
            listOf("uSharpen", "uClarity", "uColor", "uContrast").forEachIndexed { i, n -> program.setFloatUniform(n, v[i]) }
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e, presentationTimeUs)
        }
    }

    override fun release() {
        super.release()
        try {
            program.delete()
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e)
        }
    }
}

/** Keeps the saved look applied to the player; the controls live in [EnhancePanel]. */
@Composable
fun PictureEnhancer(player: ExoPlayer, open: Boolean) {
    val context = LocalContext.current
    remember { Enhancer.load(context) }
    LaunchedEffect(player, Enhancer.values, Enhancer.upscale, Enhancer.ai) { Enhancer.attach(player, context) }
    DisposableEffect(Unit) { onDispose { Enhancer.comparing = false } }
    // A paused player draws no new frames, so re-seek to the same spot to run the shader again.
    LaunchedEffect(player, Enhancer.values, Enhancer.comparing) {
        if (!open) return@LaunchedEffect
        kotlinx.coroutines.delay(150)
        if (!player.playWhenReady && player.playbackState == androidx.media3.common.Player.STATE_READY) {
            player.seekTo(player.currentPosition)
        }
    }
}

/** The same side panel (landscape) / bottom sheet (portrait) as Sources, Subtitles and Audio. */
@Composable
internal fun EnhancePanel(
    progress: () -> Float,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    sheet: Boolean = false,
) {
    val context = LocalContext.current
    val values = Enhancer.values
    PlayerSidePanelFrame(title = tx(R.string.ui_b_465), progress = progress, onClose = onClose, modifier = modifier, sheet = sheet) {
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PRESETS.forEach { (name, preset) ->
                    PanelChip(text = name, selected = values == preset, onClick = { Enhancer.values = preset; Enhancer.save(context) })
                }
            }
            val models = remember { listOf(1 to tx(R.string.ui_b_472), 2 to tx(R.string.ui_b_473)).filter { Anime4k.load(context, it.first) != null } }
            if (models.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf(0 to tx(R.string.ui_b_474)) + models).forEach { (mode, name) ->
                        PanelChip(text = name, selected = Enhancer.ai == mode, onClick = { Enhancer.ai = mode; Enhancer.save(context) })
                    }
                }
            }
            PanelChip(
                text = if (Enhancer.upscale) tx(R.string.ui_b_475) else tx(R.string.ui_b_476),
                selected = Enhancer.upscale,
                onClick = { Enhancer.upscale = !Enhancer.upscale; Enhancer.save(context) },
            )
            Text(tx(R.string.ui_b_477), color = PanelMuted, fontSize = 12.sp)
            LABELS.forEachIndexed { i, label ->
                PanelCard {
                    Row {
                        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("%.2f".format(values[i]), color = PanelMuted, fontSize = 12.sp)
                    }
                    Slider(
                        value = values[i],
                        onValueChange = { v -> Enhancer.values = Enhancer.values.toMutableList().also { it[i] = v } },
                        onValueChangeFinished = { Enhancer.save(context) },
                        valueRange = RANGES[i],
                        colors = SliderDefaults.colors(thumbColor = AnsuColors.Accent, activeTrackColor = AnsuColors.Accent),
                    )
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(PanelCardShape)
                    .background(PanelCard)
                    .border(1.dp, PanelCardBorder, PanelCardShape)
                    .pointerInput(Unit) {
                        detectTapGestures(onPress = {
                            Enhancer.comparing = true
                            tryAwaitRelease()
                            Enhancer.comparing = false
                        })
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(tx(R.string.ui_b_478), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
