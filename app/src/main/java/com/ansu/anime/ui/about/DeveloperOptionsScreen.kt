@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.about

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.foundation.clickable
import androidx.compose.runtime.setValue
import com.ansu.anime.ui.components.BouncyIconButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.withoutTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.data.prefs.BackgroundStyle
import com.ansu.anime.data.prefs.SeasonalTheme
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.theme.AnsuColors

/**
 * The hidden Developer options, reachable from the Developer category that appears in Settings under
 * About only after seven taps on "App version" in Updates. The first row is the way out: turning it
 * off hides the category again and drops any forced seasonal theme, so nothing stays stuck on a season
 * nobody can change.
 *
 * It holds the three test controls the public screens do not: the start-up animation switch, the
 * seasonal picker (Auto, Off, or one season forced on), and a full background list that includes the
 * seasonal animations the Appearance picker keeps hidden.
 */
@Composable
fun DeveloperOptionsScreen(container: AppContainer, navController: NavHostController) {
    val seasonalOverride by container.appearancePrefs.seasonalOverride.collectAsStateWithLifecycle()
    val seasonalDisabled by container.appearancePrefs.seasonalDisabled.collectAsStateWithLifecycle()
    val startupAnimation by container.appearancePrefs.startupAnimation.collectAsStateWithLifecycle()
    val christmasListCards by container.appearancePrefs.christmasListCards.collectAsStateWithLifecycle()
    val christmasFx by container.appearancePrefs.christmasFx.collectAsStateWithLifecycle()
    val backgroundStyle by container.appearancePrefs.backgroundStyle.collectAsStateWithLifecycle()

    val topBackdrop = rememberBackdropState()
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_029a96fd)) },
                navigationIcon = {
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
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = tx(R.string.ui_set_a95548df),
                style = MaterialTheme.typography.bodySmall,
                color = AnsuColors.TextSecondary,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
            )

            GlassGroupLabel(tx(R.string.ui_set_1729a56c))
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.Code,
                    title = tx(R.string.ui_set_029a96fd),
                    description = tx(R.string.ui_set_285adc79),
                    checked = true,
                    showDivider = false,
                    onCheckedChange = { on ->
                        if (!on) {
                            container.appearancePrefs.lockDeveloperOptions()
                            container.diagnostics.log(
                                LogCategory.CLICK,
                                "Developer options → turned off",
                            )
                            navController.popBackStack()
                        }
                    },
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_d77f7ba2))
            GlassGroup {
                // Counts since the app process started, retries included.
                var requests by androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(container.aniListApi.requestSummary())
                }
                GlassContentRow(title = tx(R.string.ui_set_6e51f142), description = tx(R.string.ui_set_91a363c6)) {
                    Text(
                        text = requests,
                        color = AnsuColors.Accent,
                        modifier = Modifier.clickable { requests = container.aniListApi.requestSummary() }.padding(vertical = 8.dp),
                    )
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_13e68596))
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = tx(R.string.ui_set_353f80ce),
                    description = tx(R.string.ui_set_5c2316d1),
                    checked = startupAnimation,
                    showDivider = false,
                    onCheckedChange = { on ->
                        container.appearancePrefs.setStartupAnimation(on)
                        container.diagnostics.log(
                            LogCategory.CLICK,
                            "Developer options → start-up animation ${if (on) "on" else "off"}",
                        )
                    },
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_f1300187))
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.Celebration,
                    title = tx(R.string.ui_set_ed9d7246),
                    description = tx(R.string.ui_set_59c48393),
                    checked = christmasListCards,
                    showDivider = false,
                    onCheckedChange = { on ->
                        container.appearancePrefs.setChristmasListCards(on)
                        container.diagnostics.log(
                            LogCategory.CLICK,
                            "Developer options → Christmas list cards ${if (on) "on" else "off"}",
                        )
                    },
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_7c3108cf))
            GlassGroup {
                com.ansu.anime.ui.components.ChristmasFx.all.forEachIndexed { index, (id, title, description) ->
                    GlassToggleRow(
                        icon = Icons.Filled.AcUnit,
                        title = title,
                        description = description,
                        checked = id in christmasFx,
                        showDivider = index < com.ansu.anime.ui.components.ChristmasFx.all.size - 1,
                        onCheckedChange = { on ->
                            container.appearancePrefs.setChristmasFx(id, on)
                            container.diagnostics.log(
                                LogCategory.CLICK,
                                "Developer options → Christmas animation $id ${if (on) "on" else "off"}",
                            )
                        },
                    )
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_a7648e95))
            GlassGroup {
                GlassContentRow(
                    title = tx(R.string.ui_set_d7217571),
                    description = tx(R.string.ui_set_a8e97a5c),
                    showDivider = false,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SeasonalChip(tx(R.string.ui_set_06b9281e), !seasonalDisabled && seasonalOverride == null) {
                                container.appearancePrefs.setSeasonalOverride(null)
                            }
                            SeasonalChip(tx(R.string.ui_set_d15305d7), seasonalDisabled) {
                                container.appearancePrefs.setSeasonalDisabled(true)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SeasonalTheme.entries.forEach { theme ->
                                SeasonalChip(
                                    label = theme.label,
                                    selected = !seasonalDisabled && seasonalOverride == theme,
                                ) {
                                    container.appearancePrefs.setSeasonalOverride(theme)
                                }
                            }
                        }
                    }
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_b6a6228d))
            GlassGroup {
                GlassContentRow(
                    title = tx(R.string.ui_set_cdbf9598),
                    description = tx(R.string.ui_set_318c5c2a),
                    showDivider = false,
                ) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    var icon by androidx.compose.runtime.remember {
                        androidx.compose.runtime.mutableStateOf(com.ansu.anime.ui.appearance.AppIcons.current(context))
                    }
                    val christmas = com.ansu.anime.ui.appearance.AppIcon.CHRISTMAS
                    SeasonalChip(tx(R.string.ui_set_f3ca130f), icon == christmas) {
                        // Tapping it again goes back to the Classic icon.
                        icon = if (icon == christmas) com.ansu.anime.ui.appearance.AppIcon.DEFAULT else christmas
                        com.ansu.anime.ui.appearance.AppIcons.apply(context, icon)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            GlassGroupLabel(tx(R.string.ui_set_b9f4fff0))
            GlassGroup {
                GlassContentRow(
                    title = tx(R.string.ui_set_d6b6b668),
                    description = tx(R.string.ui_set_39d6e3dc),
                    showDivider = false,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BackgroundStyle.entries.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { style ->
                                    SeasonalChip(style.label, backgroundStyle == style) {
                                        container.appearancePrefs.setBackgroundStyle(style)
                                        container.diagnostics.log(
                                            LogCategory.CLICK,
                                            "Developer options → background ${style.key}",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = tx(R.string.ui_set_ec0f20df),
                style = MaterialTheme.typography.labelSmall,
                color = AnsuColors.TextTertiary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

/** One choice in the hidden Seasonal theme and Background animation rows. */
@Composable
private fun SeasonalChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        // Chips follow Anisu's black glass, like the ones in Playback.
        colors = FilterChipDefaults.filterChipColors(
            containerColor = AnsuColors.BackgroundElevated,
            labelColor = AnsuColors.TextSecondary,
            selectedContainerColor = AnsuColors.AccentSoft,
            selectedLabelColor = AnsuColors.Accent,
        ),
    )
}
