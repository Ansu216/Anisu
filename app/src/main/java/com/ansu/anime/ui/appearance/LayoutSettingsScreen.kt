@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.AccentPalette
import com.ansu.anime.data.prefs.AppearancePrefs
import com.ansu.anime.data.prefs.BackgroundStyle
import com.ansu.anime.data.prefs.DetailsLayout
import com.ansu.anime.data.prefs.PlayerPrefs
import com.ansu.anime.data.prefs.TitleLanguage
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassRowValue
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

/** Tablet mode, and how the details page is laid out. */
@Composable
fun LayoutSettingsScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.appearancePrefs
    val tabletUnlocked by prefs.tabletUnlocked.collectAsStateWithLifecycle()
    val tabletMode by prefs.tabletMode.collectAsStateWithLifecycle()
    val railRight by prefs.tabletRailRight.collectAsStateWithLifecycle()
    val detailsLayout by prefs.detailsLayout.collectAsStateWithLifecycle()
    val verticalHero by prefs.verticalHero.collectAsStateWithLifecycle()
    val portraitComments by prefs.portraitComments.collectAsStateWithLifecycle()
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("Layout") },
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
            if (tabletUnlocked) {
                GlassGroupLabel("Tablet")
                GlassGroup {
                    GlassToggleRow(
                        title = "Tablet mode",
                        description = "Side navigation rail, wider banner and bigger posters, with 15 titles per row page",
                        checked = tabletMode,
                        onCheckedChange = { prefs.setTabletMode(it) },
                        showDivider = false,
                    )
                    GlassToggleRow(
                        title = "Navigation rail on the right",
                        description = "Moves the rail to the right edge and mirrors the banner to match",
                        checked = railRight,
                        onCheckedChange = { prefs.setTabletRailRight(it) },
                        enabled = tabletMode,
                    )
                }
            }

            GlassGroupLabel("Details page")
            GlassGroup {
                GlassContentRow(
                    title = "Details layout",
                    description = "Classic is the original page. Streaming has a logo hero, quick actions and tabs",
                    showDivider = false,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        DetailsLayout.entries.forEach { layout ->
                            FilterChip(
                                selected = detailsLayout == layout,
                                onClick = { prefs.setDetailsLayout(layout) },
                                label = { Text(layout.label) },
                            )
                        }
                    }
                }
                if (detailsLayout == DetailsLayout.STREAMING) {
                    GlassToggleRow(
                        title = "Vertical hero banner",
                        description = "Open the details page with the tall cover instead of the wide banner",
                        checked = verticalHero,
                        onCheckedChange = { prefs.setVerticalHero(it) },
                    )
                    GlassToggleRow(
                        title = "Comments under the player",
                        description = "Show the episode's AniList discussion below its description in portrait",
                        checked = portraitComments,
                        onCheckedChange = { prefs.setPortraitComments(it) },
                    )
                }
            }
        }
    }
}
