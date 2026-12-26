@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.data.prefs.PosterFrameStyle
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.components.LocalBannerFrame
import com.ansu.anime.ui.components.LocalPosterFrame
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.theme.AnsuColors
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.ansu.anime.ui.components.bannerIceFrame
import com.ansu.anime.ui.components.iceFrame

/** Appearance > Frames: the frame on vertical posters and the one on the wide banner cards. */
@Composable
fun FramesScreen(container: AppContainer, navController: NavHostController) {
    // What is on screen right now, including the season's default when nothing has been picked.
    val posterFrame = LocalPosterFrame.current
    val bannerFrame = LocalBannerFrame.current
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_2b81bb9b)) },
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
            GlassGroupLabel(tx(R.string.ui_set_31fde7b0))
            FramePreview()

            GlassGroupLabel(tx(R.string.ui_set_c50cb672))
            GlassGroup {
                GlassContentRow(
                    title = tx(R.string.ui_set_77828b93),
                    description = tx(R.string.ui_set_b434c33a),
                    showDivider = false,
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PosterFrameStyle.entries.forEach { style ->
                            FilterChip(
                                selected = posterFrame == style,
                                onClick = {
                                    container.appearancePrefs.setPosterFrame(style)
                                    container.diagnostics.log(LogCategory.CLICK, "Appearance → poster frame ${style.key}")
                                },
                                label = { Text(style.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = AnsuColors.BackgroundElevated,
                                    labelColor = AnsuColors.TextSecondary,
                                    selectedContainerColor = AnsuColors.AccentSoft,
                                    selectedLabelColor = AnsuColors.Accent,
                                ),
                            )
                        }
                    }
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_d2a3c220))
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.AcUnit,
                    title = tx(R.string.ui_set_c47785ce),
                    description = tx(R.string.ui_set_40ecd639),
                    checked = bannerFrame,
                    showDivider = false,
                    onCheckedChange = { on ->
                        container.appearancePrefs.setBannerFrame(on)
                        container.diagnostics.log(LogCategory.CLICK, "Appearance → icy banner frame ${if (on) "on" else "off"}")
                    },
                )
            }
        }
    }
}

/** A sample poster and banner drawn with the same frame modifiers as the real cards, so they change with the settings. */
@Composable
private fun FramePreview() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    ) {
        Box(Modifier.size(140.dp, 210.dp).iceFrame(12.dp).clip(RoundedCornerShape(12.dp)).background(sample), Alignment.Center) {
            Text(tx(R.string.ui_set_91579944), color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.fillMaxWidth().height(176.dp).bannerIceFrame(20.dp).clip(RoundedCornerShape(20.dp)).background(sample), Alignment.Center) {
            Text(tx(R.string.ui_set_6ff29916), color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

private val sample = Brush.linearGradient(listOf(Color(0xFF5B3A8C), Color(0xFF1E2A4F)))
