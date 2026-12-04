@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.HomeLayoutPrefs
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.HeavyGlassCard
import com.ansu.anime.ui.components.SettingsTitleStyle
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.theme.AnsuColors

/**
 * Settings > Home layout: the home screen's sections in their current order, each with an
 * on/off switch and up/down arrows. Changes apply the moment the home screen is opened again.
 */
@Composable
fun HomeLayoutScreen(container: AppContainer, navController: NavHostController) {
    val order by container.homeLayoutPrefs.order.collectAsStateWithLifecycle()
    val hidden by container.homeLayoutPrefs.hidden.collectAsStateWithLifecycle()

    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("Home layout") },
                navigationIcon = {
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { container.homeLayoutPrefs.reset() }) { Text("Reset") }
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
            Text(
                text = "Choose which rows appear on Home and in what order.",
                style = MaterialTheme.typography.bodyMedium,
                color = AnsuColors.TextSecondary,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 10.dp),
            )
            HeavyGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                tintAlpha = 0.5f,
            ) {
                Column {
                    order.forEachIndexed { index, key ->
                        if (index > 0) HorizontalDivider(color = AnsuColors.StrokeGlass)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.Center) {
                                BouncyIconButton(
                                    onClick = { container.homeLayoutPrefs.move(key, -1) },
                                    enabled = index > 0,
                                ) {
                                    Icon(
                                        Icons.Filled.KeyboardArrowUp,
                                        contentDescription = "Move up",
                                        tint = if (index > 0) AnsuColors.TextSecondary else AnsuColors.TextTertiary,
                                    )
                                }
                                BouncyIconButton(
                                    onClick = { container.homeLayoutPrefs.move(key, +1) },
                                    enabled = index < order.lastIndex,
                                ) {
                                    Icon(
                                        Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "Move down",
                                        tint = if (index < order.lastIndex) AnsuColors.TextSecondary else AnsuColors.TextTertiary,
                                    )
                                }
                            }
                            Text(
                                HomeLayoutPrefs.titleFor(key),
                                style = SettingsTitleStyle,
                                color = if (key in hidden) AnsuColors.TextTertiary else AnsuColors.TextPrimary,
                                modifier = Modifier.weight(1f).padding(start = 8.dp),
                            )
                            Switch(
                                checked = key !in hidden,
                                onCheckedChange = { container.homeLayoutPrefs.setHidden(key, !it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = AnsuColors.Accent),
                            )
                        }
                    }
                }
            }
        }
    }
}
