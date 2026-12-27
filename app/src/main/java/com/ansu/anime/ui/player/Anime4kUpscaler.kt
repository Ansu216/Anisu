package com.ansu.anime.ui.player

import android.content.Context
import android.opengl.GLES20
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram

/**
 * Runs the Anime4K CNN x2 upscalers (MIT, bloc97) from their original mpv `.glsl` files in `assets/shaders/`.
 * Keep the licence header in those files.
 */
internal object Anime4k {
    private val files = mapOf(1 to "shaders/Anime4K_Upscale_CNN_x2_S.glsl", 2 to "shaders/Anime4K_Upscale_CNN_x2_M.glsl")

    class Pass(val binds: List<String>, val save: String, val body: String)

    /** The passes for [mode], or null when the file is missing or cut off. */
    fun load(context: Context, mode: Int): List<Pass>? {
        val path = files[mode] ?: return null
        val text = runCatching { context.assets.open(path).bufferedReader().use { it.readText() } }.getOrNull() ?: return null
        val passes = text.replace("\r", "").split("//!DESC").drop(1).map { block ->
            val lines = block.lines().drop(1)
            fun values(key: String) = lines.filter { it.startsWith("//!$key ") }.map { it.substringAfter(' ').trim() }
            Pass(values("BIND"), values("SAVE").firstOrNull().orEmpty(), lines.filterNot { it.startsWith("//") }.joinToString("\n"))
        }
        // A complete file ends with the pass that writes the doubled picture back to MAIN.
        return passes.takeIf { it.isNotEmpty() && it.last().save == "MAIN" }
    }
}

private fun Context.displayMode() =
    (getSystemService(Context.DISPLAY_SERVICE) as? android.hardware.display.DisplayManager)
        ?.getDisplay(android.view.Display.DEFAULT_DISPLAY)?.mode

private fun Context.panelLongSide() = displayMode()?.let { maxOf(it.physicalWidth, it.physicalHeight) } ?: 0

private fun Context.panelShortSide() = displayMode()?.let { minOf(it.physicalWidth, it.physicalHeight) } ?: 0

/**
 * Asks for a 4K video layer while upscaling is on, on a 4K screen whose menus are smaller than that.
 * Without it the upscaled frame is shrunk back to the menus' size before it reaches the screen.
 */
internal fun androidx.media3.ui.PlayerView.fitVideoBuffer() {
    val sharp = Enhancer.upscale || Enhancer.ai > 0
    val surface = videoSurfaceView as? android.view.SurfaceView ?: return
    val metrics = resources.displayMetrics
    val panel = context.panelLongSide()
    val scale = panel / maxOf(metrics.widthPixels, metrics.heightPixels).toFloat()
    if (sharp && panel >= 3840 && scale > 1.2f && surface.width > 0) {
        surface.holder.setFixedSize((surface.width * scale).toInt(), (surface.height * scale).toInt())
    } else {
        surface.holder.setSizeFromLayout()
    }
}

internal class Anime4kEffect(private val passes: List<Anime4k.Pass>) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        val screen = context.resources.displayMetrics
        // A 4K TV draws its menus at 1080p, so ask for the panel's real size too.
        val long = maxOf(screen.widthPixels, screen.heightPixels, context.panelLongSide())
        val short = maxOf(minOf(screen.widthPixels, screen.heightPixels), context.panelShortSide())
        return Anime4kProgram(useHdr, passes, long, short)
    }
}

private const val VERTEX_300 = """#version 300 es
in vec4 aFramePosition;
out vec2 vTex;
void main() { gl_Position = aFramePosition; vTex = aFramePosition.xy * 0.5 + 0.5; }
"""

private const val COPY_VERTEX = """
attribute vec4 aFramePosition;
varying vec2 vTex;
void main() { gl_Position = aFramePosition; vTex = aFramePosition.xy * 0.5 + 0.5; }
"""

private const val COPY_FRAGMENT = """
precision mediump float;
uniform sampler2D uTex;
varying vec2 vTex;
void main() { gl_FragColor = texture2D(uTex, vTex); }
"""

private class Anime4kProgram(
    useHdr: Boolean,
    private val passes: List<Anime4k.Pass>,
    private val screenLong: Int,
    private val screenShort: Int,
) : BaseGlShaderProgram(useHdr, 1) {
    private val copy = quad(GlProgram(COPY_VERTEX, COPY_FRAGMENT))
    private var programs = emptyList<GlProgram>()
    private val textures = HashMap<String, Int>()
    private val buffers = HashMap<String, Int>()
    private var width = 0
    private var height = 0
    private var outWidth = 0
    private var outHeight = 0

    private fun quad(program: GlProgram) = program.apply {
        setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        freePasses()
        width = inputWidth
        height = inputHeight
        outWidth = inputWidth
        outHeight = inputHeight
        // Only when the screen is at least 1.2x the video, the same rule the shader file states.
        val fit = minOf(screenLong.toFloat() / maxOf(width, height), screenShort.toFloat() / minOf(width, height))
        if (fit > 1.2f && supported()) {
            try {
                programs = passes.map { quad(GlProgram(VERTEX_300, fragment(it))) }
                passes.dropLast(1).forEach {
                    val texture = GlUtil.createTexture(width, height, true)
                    textures[it.save] = texture
                    buffers[it.save] = GlUtil.createFboForTexture(texture)
                }
                outWidth = width * 2
                outHeight = height * 2
            } catch (e: GlUtil.GlException) {
                android.util.Log.w("Anime4k", "AI upscaling unavailable on this GPU", e)
                freePasses()
            }
        }
        return Size(outWidth, outHeight)
    }

    private fun supported(): Boolean {
        val version = GLES20.glGetString(GLES20.GL_VERSION).orEmpty()
        val extensions = GLES20.glGetString(GLES20.GL_EXTENSIONS).orEmpty()
        return version.startsWith("OpenGL ES 3") &&
            ("GL_EXT_color_buffer_half_float" in extensions || "GL_EXT_color_buffer_float" in extensions)
    }

    /** Turns one mpv pass into a GLSL ES 3.0 fragment shader. */
    private fun fragment(pass: Anime4k.Pass): String = buildString {
        append("#version 300 es\nprecision highp float;\nin vec2 vTex;\nout vec4 oColor;\n")
        val pt = "vec2(${1f / width}, ${1f / height})"
        pass.binds.forEach { name ->
            append("uniform sampler2D $name;\n")
            append("#define ${name}_pos vTex\n")
            append("#define ${name}_pt $pt\n")
            append("#define ${name}_size vec2($width.0, $height.0)\n")
            append("#define ${name}_tex(p) texture($name, p)\n")
            append("#define ${name}_texOff(o) texture($name, vTex + (o) * $pt)\n")
        }
        append(pass.body)
        append("\nvoid main() { oColor = hook(); }\n")
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            if (programs.isEmpty() || Enhancer.comparing) {
                copy.use()
                copy.setSamplerTexIdUniform("uTex", inputTexId, 0)
                draw(copy)
                return
            }
            val target = IntArray(1)
            GLES20.glGetIntegerv(GLES20.GL_FRAMEBUFFER_BINDING, target, 0)
            passes.forEachIndexed { i, pass ->
                val last = i == passes.lastIndex
                if (last) {
                    GlUtil.focusFramebufferUsingCurrentContext(target[0], outWidth, outHeight)
                } else {
                    GlUtil.focusFramebufferUsingCurrentContext(buffers.getValue(pass.save), width, height)
                }
                val program = programs[i]
                program.use()
                pass.binds.forEachIndexed { unit, name ->
                    program.setSamplerTexIdUniform(name, if (name == "MAIN") inputTexId else textures.getValue(name), unit)
                }
                draw(program)
            }
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e, presentationTimeUs)
        }
    }

    private fun draw(program: GlProgram) {
        program.bindAttributesAndUniforms()
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
    }

    private fun freePasses() {
        programs.forEach { it.delete() }
        programs = emptyList()
        buffers.values.forEach { GlUtil.deleteFbo(it) }
        buffers.clear()
        textures.values.forEach { GlUtil.deleteTexture(it) }
        textures.clear()
    }

    override fun release() {
        super.release()
        try {
            freePasses()
            copy.delete()
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e)
        }
    }
}
