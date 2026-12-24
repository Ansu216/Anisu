package com.ansu.anime.ui.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The scalloped nine-sided "cookie" of Material 3 shapes, used behind settings icons. */
object CookieShape : Shape {
    private const val LOBES = 9
    private const val DEPTH = 0.07f
    private const val STEPS = 180

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = min(size.width, size.height) / 2f / (1f + DEPTH)
        val path = Path()
        for (i in 0 until STEPS) {
            val angle = i * 2.0 * PI / STEPS
            // A quarter turn back puts one bump at the top.
            val r = radius * (1f + DEPTH * cos(LOBES * (angle + PI / 2)).toFloat())
            val x = size.width / 2f + r * cos(angle).toFloat()
            val y = size.height / 2f + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
