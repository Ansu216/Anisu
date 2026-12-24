@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.about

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
import com.ansu.anime.data.prefs.PosterFrameStyle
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
    val posterFrame by container.appearancePrefs.posterFrame.collectAsStateWithLifecycle()
    val bannerFrame by container.appearancePrefs.bannerFrame.collectAsStateWithLifecycle()
    val christmasListCards by container.appearancePrefs.christmasListCards.collectAsStateWithLifecycle()
    val christmasFx by container.appearancePrefs.christmasFx.collectAsStateWithLifecycle()
    val backgroundStyle by container.appearancePrefs.backgroundStyle.collectAsStateWithLifecycle()

    val topBackdrop = rememberBackdropState()
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("Developer options") },
                navigationIcon = {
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
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "These options are hidden. The category and the seasonal logo only exist while " +
                    "Developer options are on.",
                style = MaterialTheme.typography.bodySmall,
                color = AnsuColors.TextSecondary,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
            )

            GlassGroupLabel("Visibility")
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.Code,
                    title = "Developer options",
                    description = "Show this category and the hidden themes. Turn off to hide them again.",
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

            GlassGroupLabel("AniList requests")
            GlassGroup {
                // Counts since the app process started, retries included.
                var requests by androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(container.aniListApi.requestSummary())
                }
                GlassContentRow(title = "Since the app started", description = "Tap the numbers to refresh.") {
                    Text(
                        text = requests,
                        color = AnsuColors.Accent,
                        modifier = Modifier.clickable { requests = container.aniListApi.requestSummary() }.padding(vertical = 8.dp),
                    )
                }
            }

            GlassGroupLabel("Startup")
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Start-up animation",
                    description = "Play the Anisu logo animation when the app opens.",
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

            GlassGroupLabel("Frames")
            GlassGroup {
                GlassContentRow(
                    title = "Poster frame",
                    description = "A Christmas frame round vertical posters. " +
                        "Candy cane: striped band with holly. Icy glass: thin icy-blue glass with icicles.",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PosterFrameStyle.entries.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { style ->
                                    SeasonalChip(style.label, posterFrame == style) {
                                        container.appearancePrefs.setPosterFrame(style)
                                        container.diagnostics.log(
                                            LogCategory.CLICK,
                                            "Developer options → poster frame ${style.key}",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                GlassToggleRow(
                    icon = Icons.Filled.AcUnit,
                    title = "Icy banner frame",
                    description = "Icy rim with candy-cane posts, snow, icicles, a bow and a tree on the wide banner cards " +
                        "(Your Next Watch, New Anime, New Movies).",
                    checked = bannerFrame,
                    showDivider = false,
                    onCheckedChange = { on ->
                        container.appearancePrefs.setBannerFrame(on)
                        container.diagnostics.log(
                            LogCategory.CLICK,
                            "Developer options → icy banner frame ${if (on) "on" else "off"}",
                        )
                    },
                )
            }

            GlassGroupLabel("List view")
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.Celebration,
                    title = "Christmas list cards",
                    description = "Fairy lights, falling snow, a snow drift and a little tree on list-view cards.",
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

            GlassGroupLabel("Christmas animations")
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

            GlassGroupLabel("Seasonal theme")
            GlassGroup {
                GlassContentRow(
                    title = "Theme",
                    description = "Auto follows the calendar. Off keeps every season away. A picked " +
                        "season is forced on for testing.",
                    showDivider = false,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SeasonalChip("Auto", !seasonalDisabled && seasonalOverride == null) {
                                container.appearancePrefs.setSeasonalOverride(null)
                            }
                            SeasonalChip("Off", seasonalDisabled) {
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

            GlassGroupLabel("Christmas app icon")
            GlassGroup {
                GlassContentRow(
                    title = "Home screen icon",
                    description = "Your launcher may take a few seconds to redraw.",
                    showDivider = false,
                ) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    var icon by androidx.compose.runtime.remember {
                        androidx.compose.runtime.mutableStateOf(com.ansu.anime.ui.appearance.AppIcons.current(context))
                    }
                    val christmas = com.ansu.anime.ui.appearance.AppIcon.CHRISTMAS
                    SeasonalChip("Use Christmas icon", icon == christmas) {
                        // Tapping it again goes back to the Classic icon.
                        icon = if (icon == christmas) com.ansu.anime.ui.appearance.AppIcon.DEFAULT else christmas
                        com.ansu.anime.ui.appearance.AppIcons.apply(context, icon)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            GlassGroupLabel("Background animation")
            GlassGroup {
                GlassContentRow(
                    title = "Animation",
                    description = "Every background, including the seasonal ones the Appearance picker " +
                        "keeps hidden. A pick here is saved as your own, like the normal picker.",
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
                text = "Unlocked with seven taps on App version in Updates. Turning Developer options " +
                    "off clears the season choice and hides this page's category from Settings.",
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
