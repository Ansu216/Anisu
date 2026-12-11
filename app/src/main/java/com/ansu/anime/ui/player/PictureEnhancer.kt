@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.ansu.anime.ui.player

import android.content.Context
import android.opengl.GLES20
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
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
    "Off" to NEUTRAL,
    "Crisp Lines" to listOf(0.6f, 0.25f, 1.05f, 1.08f),
    "Vivid" to listOf(0.25f, 0.3f, 1.3f, 1.12f),
    "Deep Black" to listOf(0.2f, 0.2f, 1.1f, 1.28f),
)

/** Shared by the player button, the panel and the shader (which reads it on the GL thread). */
object Enhancer {
    var open by mutableStateOf(false)
    var values by mutableStateOf(NEUTRAL)
    var comparing by mutableStateOf(false)
    private val applied = WeakHashMap<ExoPlayer, Boolean>()

    fun load(context: Context) {
        val p = context.getSharedPreferences("anisu_enhancer", Context.MODE_PRIVATE)
        values = NEUTRAL.mapIndexed { i, d -> p.getFloat("v$i", d) }
    }

    fun save(context: Context) {
        val e = context.getSharedPreferences("anisu_enhancer", Context.MODE_PRIVATE).edit()
        values.forEachIndexed { i, v -> e.putFloat("v$i", v) }
        e.apply()
    }

    /** Adds the effect only once it is wanted, so "Off" from the start costs nothing. */
    fun attach(player: ExoPlayer) {
        if (values == NEUTRAL || applied[player] == true) return
        val running = player.playbackState != androidx.media3.common.Player.STATE_IDLE
        if (running) player.stop()
        player.setVideoEffects(listOf(EnhanceEffect))
        if (running) player.prepare()
        applied[player] = true
    }
}

private object EnhanceEffect : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram = EnhanceProgram(useHdr)
}

private const val VERTEX = """
attribute vec4 aFramePosition;
varying vec2 vTex;
void main() { gl_Position = aFramePosition; vTex = aFramePosition.xy * 0.5 + 0.5; }
"""

private const val FRAGMENT = """
precision mediump float;
uniform sampler2D uTex;
uniform vec2 uStep;
uniform float uSharpen, uClarity, uColor, uContrast;
varying vec2 vTex;
vec3 around(float r) {
  vec2 s = uStep * r;
  return (texture2D(uTex, vTex + vec2(s.x, 0.0)).rgb + texture2D(uTex, vTex - vec2(s.x, 0.0)).rgb
        + texture2D(uTex, vTex + vec2(0.0, s.y)).rgb + texture2D(uTex, vTex - vec2(0.0, s.y)).rgb) * 0.25;
}
void main() {
  vec3 base = texture2D(uTex, vTex).rgb;
  vec3 c = base + (base - around(1.0)) * uSharpen * 1.5 + (base - around(6.0)) * uClarity * 0.6;
  float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));
  c = mix(vec3(luma), c, uColor);
  c = (c - 0.5) * uContrast + 0.5;
  gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
"""

private class EnhanceProgram(useHdr: Boolean) : BaseGlShaderProgram(useHdr, 1) {
    private val program = GlProgram(VERTEX, FRAGMENT).apply {
        setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
    }
    private var step = floatArrayOf(0f, 0f)

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        step = floatArrayOf(1f / inputWidth, 1f / inputHeight)
        return Size(inputWidth, inputHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            val v = if (Enhancer.comparing) NEUTRAL else Enhancer.values
            program.use()
            program.setSamplerTexIdUniform("uTex", inputTexId, 0)
            program.setFloatsUniform("uStep", step)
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

@Composable
fun PictureEnhancer(player: ExoPlayer, landscape: Boolean, hidden: Boolean) {
    val context = LocalContext.current
    remember { Enhancer.load(context) }
    LaunchedEffect(player, Enhancer.values) { Enhancer.attach(player) }
    DisposableEffect(Unit) { onDispose { Enhancer.open = false; Enhancer.comparing = false } }
    // A paused player draws no new frames, so re-seek to the same spot to run the shader again.
    LaunchedEffect(player, Enhancer.values, Enhancer.comparing) {
        if (!Enhancer.open) return@LaunchedEffect
        kotlinx.coroutines.delay(150)
        if (!player.playWhenReady && player.playbackState == androidx.media3.common.Player.STATE_READY) {
            player.seekTo(player.currentPosition)
        }
    }
    if (!Enhancer.open || hidden) return

    val values = Enhancer.values
    Popup(alignment = if (landscape) Alignment.CenterEnd else Alignment.BottomCenter) {
        Column(
            Modifier
                .then(if (landscape) Modifier.width(320.dp) else Modifier.fillMaxWidth())
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xE6101014))
                .padding(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enhance", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    "Compare",
                    color = Color.White,
                    modifier = Modifier.padding(8.dp).pointerInput(Unit) {
                        detectTapGestures(onPress = {
                            Enhancer.comparing = true
                            tryAwaitRelease()
                            Enhancer.comparing = false
                        })
                    },
                )
                TextButton(onClick = { Enhancer.open = false; Enhancer.save(context) }) { Text("Done") }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PRESETS.forEach { (name, preset) ->
                    FilterChip(selected = values == preset, onClick = { Enhancer.values = preset; Enhancer.save(context) }, label = { Text(name) })
                }
                FilterChip(selected = PRESETS.none { it.second == values }, onClick = {}, label = { Text("Custom") })
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                LABELS.forEachIndexed { i, label ->
                    val range = RANGES[i]
                    val span = range.endInclusive - range.start
                    fun set(y: Float, height: Int) {
                        val v = range.start + (1f - y / height).coerceIn(0f, 1f) * span
                        Enhancer.values = Enhancer.values.toMutableList().also { it[i] = v }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("%.2f".format(values[i]), color = Color.White, style = MaterialTheme.typography.labelMedium)
                        Box(
                            Modifier
                                .padding(vertical = 4.dp)
                                .size(40.dp, 130.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF26262C))
                                .pointerInput(i) { detectTapGestures { set(it.y, size.height); Enhancer.save(context) } }
                                .pointerInput(i) {
                                    detectVerticalDragGestures(onDragEnd = { Enhancer.save(context) }) { change, _ ->
                                        set(change.position.y, size.height)
                                    }
                                },
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(Modifier.fillMaxWidth().fillMaxHeight(((values[i] - range.start) / span).coerceIn(0.06f, 1f)).background(Color.White))
                        }
                        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
