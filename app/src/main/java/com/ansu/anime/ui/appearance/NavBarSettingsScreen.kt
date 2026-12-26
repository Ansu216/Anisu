@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.AppearancePrefs
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassSliderRow
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.components.NavBarSurface
import com.ansu.anime.ui.components.backdropBlurSupported
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.navBarShape
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors
import kotlin.math.roundToInt

private val presets = listOf(0f, 0.25f, 0.5f, 0.75f, 1f)

/** Vivid bands drawn behind the live preview so the bar's translucency can be seen. */
private val previewBackdropColors = listOf(
    Color(0xFFE5484D), Color(0xFFF5A524), Color(0xFF3DD68C), Color(0xFF3E8BFF), Color(0xFFA36CFF),
)

@Composable
fun NavBarSettingsScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.appearancePrefs
    val roundness by prefs.navBarRoundness.collectAsStateWithLifecycle()
    val frostiness by prefs.navBarFrostiness.collectAsStateWithLifecycle()
    val backdropBlur by prefs.navBarBackdropBlur.collectAsStateWithLifecycle()
    val previewBackdrop = rememberBackdropState()
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_3e5ee105)) },
                navigationIcon = { if (!com.ansu.anime.ui.components.LocalHideBack.current)
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx(R.string.ui_set_0557fa92))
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
            GlassGroupLabel(tx(R.string.ui_set_7d0b61c6))
            GlassGroup {
                GlassContentRow(title = tx(R.string.ui_set_31fde7b0), description = tx(R.string.ui_set_0acb2359), showDivider = false) {
                    // Colourful bands: a translucent bar over a flat colour looks the same at any opacity.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clip(MaterialTheme.shapes.large)
                            .background(AnsuColors.BackgroundElevated)
                            .border(1.dp, AnsuColors.StrokeGlass, MaterialTheme.shapes.large),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(modifier = Modifier.fillMaxSize().backdropSource(previewBackdrop)) {
                            previewBackdropColors.forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(Brush.verticalGradient(listOf(color, color.copy(alpha = 0.35f)))),
                                )
                            }
                        }
                        NavBarSurface(
                            currentRoute = Dest.HOME,
                            roundness = roundness,
                            frostiness = frostiness,
                            backdropBlur = backdropBlur,
                            backdrop = previewBackdrop,
                        )
                    }
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_880c1273))
            GlassGroup {
                GlassContentRow(title = tx(R.string.ui_set_52cb2143), description = tx(R.string.ui_set_f25f9b5f), showDivider = false) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        presets.forEach { value ->
                            val selected = (roundness * 100).roundToInt() == (value * 100).roundToInt()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .clip(navBarShape(value))
                                    .background(if (selected) AnsuColors.Accent else AnsuColors.AccentSoft)
                                    .border(1.dp, AnsuColors.StrokeGlass, navBarShape(value))
                                    .clickable { prefs.setNavBarRoundness(value) },
                            )
                        }
                    }
                }
                GlassSliderRow(
                    title = tx(R.string.ui_set_8fd4b146),
                    description = tx(R.string.ui_set_5dff70ee),
                    valueText = "${(roundness * 100).roundToInt()}%",
                    value = roundness,
                    onValueChange = { prefs.setNavBarRoundness(it) },
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_aae44179))
            GlassGroup {
                GlassSliderRow(
                    title = tx(R.string.ui_set_bad6a5dd),
                    description = tx(R.string.ui_set_x_pct),
                    valueText = "${(frostiness * 100).roundToInt()}%",
                    value = frostiness,
                    onValueChange = { prefs.setNavBarFrostiness(it) },
                    showDivider = false,
                )
                GlassToggleRow(
                    title = tx(R.string.ui_set_8b52de51),
                    description = if (backdropBlurSupported) tx(R.string.ui_set_0e1af8b8) else tx(R.string.ui_set_e1bcf2dd),
                    checked = backdropBlur,
                    onCheckedChange = { prefs.setNavBarBackdropBlur(it) },
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_526d688f))
            GlassGroup {
                val askReset = com.ansu.anime.ui.components.rememberResetConfirm(tx(R.string.ui_set_42df6e89), tx(R.string.ui_set_72a5f691)) {
                    prefs.setNavBarRoundness(AppearancePrefs.DEFAULT_NAV_ROUNDNESS)
                    prefs.setNavBarFrostiness(AppearancePrefs.DEFAULT_NAV_FROSTINESS)
                    prefs.setNavBarBackdropBlur(AppearancePrefs.DEFAULT_NAV_BACKDROP_BLUR)
                }
                GlassRow(
                    title = tx(R.string.ui_set_b6e105d4),
                    description = tx(R.string.ui_set_34460430),
                    showDivider = false,
                    onClick = askReset,
                )
            }
        }
    }
}
