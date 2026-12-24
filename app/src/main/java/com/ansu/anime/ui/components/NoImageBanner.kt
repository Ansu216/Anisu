package com.ansu.anime.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.R

private val NoImageColors = listOf(Color(0xFF534AB7), Color(0xFF0F6E56), Color(0xFF993C1D))

/**
 * The picture for a title that has no artwork: a flat colour with a soft circle and "No image found". It fills
 * whatever size it is given.
 *
 * [seed] (the title) picks the colour, so a show keeps the same one everywhere; [textBias] moves the text up (-1)
 * or down (1) from the middle; [scale] sizes the text.
 */
@Composable
fun NoImageBanner(modifier: Modifier = Modifier, textBias: Float = 0f, scale: Float = 1f, seed: String? = null) {
    val color = NoImageColors[Math.floorMod(seed?.hashCode() ?: 0, NoImageColors.size)]
    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .drawBehind {
                drawRect(color)
                drawCircle(
                    color = Color.White.copy(alpha = 0.3f),
                    radius = minOf(size.width * 0.61f, size.height * 0.6f) / 2f,
                    center = Offset(size.width / 2f, size.height * 0.37f),
                )
            },
        contentAlignment = BiasAlignment(0f, textBias),
    ) {
        Text(
            text = stringResource(R.string.no_image_found),
            color = Color.White,
            fontSize = 14.sp * scale,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}
