@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.DetailsLayout
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop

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
                title = { Text(tx(R.string.ui_set_ebd9bec4)) },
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
            if (tabletUnlocked && !com.ansu.anime.ui.tv.rememberIsTv()) {
            if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                GlassGroupLabel(tx(R.string.ui_set_36384a9e))
                GlassGroup {
                    if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                        GlassToggleRow(
                            title = tx(R.string.ui_set_ca7ca93c),
                            description = tx(R.string.ui_set_63c522b0),
                            checked = tabletMode,
                            onCheckedChange = { prefs.setTabletMode(it) },
                            showDivider = false,
                        )
                    }
                    GlassToggleRow(
                        title = tx(R.string.ui_set_a78aee90),
                        description = tx(R.string.ui_set_15d476c8),
                        checked = railRight,
                        onCheckedChange = { prefs.setTabletRailRight(it) },
                        enabled = tabletMode,
                        showDivider = !com.ansu.anime.ui.tv.rememberIsTv(),
                    )
                }
            }
}

            GlassGroupLabel(tx(R.string.ui_set_578f2be9))
            GlassGroup {
                GlassContentRow(
                    title = tx(R.string.ui_set_111cffc7),
                    description = tx(R.string.ui_set_0aa6c8df),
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
                    if (!com.ansu.anime.ui.tv.rememberIsTv()) GlassToggleRow(
                        title = tx(R.string.ui_set_a3812dd0),
                        description = tx(R.string.ui_set_53703261),
                        checked = verticalHero,
                        onCheckedChange = { prefs.setVerticalHero(it) },
                    )
                    if (!com.ansu.anime.ui.tv.rememberIsTv()) GlassToggleRow(
                        title = tx(R.string.ui_set_7a3f0b3b),
                        description = tx(R.string.ui_set_6066d387),
                        checked = portraitComments,
                        onCheckedChange = { prefs.setPortraitComments(it) },
                    )
                }
            }
        }
    }
}
