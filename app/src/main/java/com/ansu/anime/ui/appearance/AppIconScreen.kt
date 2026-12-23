@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.appearance

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.theme.AnsuColors

/** Settings > Appearance > App icon: pick the icon shown on the home screen. */
@Composable
fun AppIconScreen(container: AppContainer, navController: NavHostController) {
    val iconContext = androidx.compose.ui.platform.LocalContext.current
    val context = LocalContext.current
    var selected by remember { mutableStateOf(AppIcons.current(context)) }
    var previewing by remember { mutableStateOf(false) }
    val topBackdrop = rememberBackdropState()
    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("App icon") },
                navigationIcon = { if (!com.ansu.anime.ui.components.LocalHideBack.current)
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding.withoutTop())
                .backdropSource(topBackdrop)
                .verticalScroll(rememberScrollState())
                .padding(top = padding.calculateTopPadding())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            GlassGroupLabel("Choose an icon")
            GlassGroup {
                GlassContentRow(
                    title = "Home screen icon",
                    description = "Changes the icon on your launcher. Your launcher may take a few seconds to redraw, or close the app once",
                    showDivider = false,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                        // The Christmas icon is picked in Developer options; it only shows here while it is the one in use.
                        AppIcon.entries.filter {
                            selected == it || (it != AppIcon.CHRISTMAS && (it != AppIcon.GOLD || com.ansu.anime.ui.components.EasterEggs.hasBadge(iconContext)))
                        }.chunked(3).forEach { rowIcons ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                rowIcons.forEach { icon ->
                                    IconChoice(
                                        icon = icon,
                                        selected = icon == selected,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        if (icon != selected) {
                                            AppIcons.apply(context, icon)
                                            selected = icon
                                            Toast.makeText(context, "${icon.label} icon on. It may take a moment to show", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                                // Keep the last row's tiles the same width as the others.
                                repeat(3 - rowIcons.size) { Box(modifier = Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }

            GlassGroupLabel("Opening animation")
            GlassGroup {
                GlassRow(
                    title = "Preview opening animation",
                    description = "Each icon opens the app on its own background. This plays the one you picked",
                    showDivider = false,
                    onClick = { previewing = true },
                )
            }
        }
    }
    if (previewing) {
        com.ansu.anime.ui.components.StartupAnimation(onFinished = { previewing = false }, icon = selected)
    }
    }
}

/** One icon tile. The art is the full launcher layer, so zooming in on the middle shows what the launcher shows. */
@Composable
private fun IconChoice(icon: AppIcon, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.clip(shape).clickable(onClick = onClick).padding(4.dp)) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(shape)
                .border(if (selected) 3.dp else 1.dp, if (selected) AnsuColors.TextPrimary else AnsuColors.StrokeGlass, shape),
        ) {
            Image(
                painter = painterResource(icon.art),
                contentDescription = icon.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.5f; scaleY = 1.5f },
            )
        }
        Text(
            icon.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) AnsuColors.TextPrimary else AnsuColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}
