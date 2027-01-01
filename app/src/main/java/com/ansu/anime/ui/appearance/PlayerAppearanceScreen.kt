@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import com.ansu.anime.core.util.tx
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.compose.ui.res.stringResource
import com.ansu.anime.R
import com.ansu.anime.data.prefs.PlayerPrefs
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassRowValue
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.theme.AnsuColors
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.ansu.anime.ui.components.GlassModalBottomSheet
import com.ansu.anime.ui.player.SeekBarStyle
import com.ansu.anime.ui.playersettings.SeekBarStylePicker

private fun orientationLabel(key: String) = when (key) {
    PlayerPrefs.ORIENTATION_PORTRAIT -> tx(R.string.ui_set_1c7444be)
    PlayerPrefs.ORIENTATION_SYSTEM -> tx(R.string.ui_set_a45da96d)
    else -> tx(R.string.ui_set_815dff01)
}

/** Seek bar, controls and how the player opens, with a preview of the control bar. */
@Composable
fun PlayerAppearanceScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.playerPrefs
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = AnsuColors.BackgroundElevated,
        labelColor = AnsuColors.TextSecondary,
        selectedContainerColor = AnsuColors.AccentSoft,
        selectedLabelColor = AnsuColors.Accent,
    )
    val seekBarStyleKey by prefs.seekBarStyle.collectAsStateWithLifecycle()
    val skipSeconds by prefs.skipSeconds.collectAsStateWithLifecycle()
    val hideEpisodeButtons by prefs.hideEpisodeButtons.collectAsStateWithLifecycle()
    val castButton by prefs.castButton.collectAsStateWithLifecycle()
    val castUnlocked by prefs.castUnlocked.collectAsStateWithLifecycle()
    val orientationLock by prefs.orientationLock.collectAsStateWithLifecycle()
    val minimal by prefs.minimalPlayer.collectAsStateWithLifecycle()
    var showSeekBarPicker by rememberSaveable { mutableStateOf(false) }
    var showOrientationSheet by rememberSaveable { mutableStateOf(false) }
    val style = SeekBarStyle.fromKey(seekBarStyleKey)

    if (showSeekBarPicker) {
        SeekBarStylePicker(selected = style, onSelect = { prefs.setSeekBarStyle(it.key) }, onDismiss = { showSeekBarPicker = false })
    }
    if (showOrientationSheet) {
        GlassModalBottomSheet(onDismissRequest = { showOrientationSheet = false }) {
            Text(
                tx(R.string.ui_set_d1535d55),
                style = MaterialTheme.typography.titleLarge,
                color = AnsuColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            PlayerPrefs.ORIENTATION_OPTIONS.forEach { option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { prefs.setOrientationLock(option); showOrientationSheet = false }
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                ) {
                    Text(orientationLabel(option), style = MaterialTheme.typography.bodyLarge, color = AnsuColors.TextPrimary, modifier = Modifier.weight(1f))
                    if (option == orientationLock) Icon(Icons.Filled.Check, contentDescription = tx(R.string.ui_set_91b442d3), tint = AnsuColors.Accent)
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))
        }
    }
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_636da1d3)) },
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
            GlassGroupLabel(stringResource(R.string.player_style))
            GlassGroup {
                GlassContentRow(title = stringResource(R.string.player_style), description = stringResource(R.string.player_style_desc), showDivider = false) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(false to R.string.player_style_classic, true to R.string.player_style_minimal).forEach { (value, label) ->
                            FilterChip(
                                selected = minimal == value,
                                onClick = { prefs.setMinimalPlayer(value) },
                                colors = chipColors,
                                label = { Text(stringResource(label)) },
                            )
                        }
                    }
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_7d0b61c6))
            GlassGroup {
                GlassContentRow(title = tx(R.string.ui_set_31fde7b0), description = tx(R.string.ui_set_351b2182), showDivider = false) {
                    PlayerControlsPreview(style = style, hideEpisodeButtons = hideEpisodeButtons && !minimal, skipSeconds = skipSeconds, minimal = minimal)
                }
            }

            GlassGroupLabel(if (minimal) tx(R.string.ui_set_b6a1928d) else tx(R.string.ui_set_6407592f))
            GlassGroup {
                if (!minimal) GlassRow(
                    title = tx(R.string.ui_set_1110aafc),
                    description = tx(R.string.ui_set_fe73f707),
                    trailing = { GlassRowValue(style.label) },
                    showDivider = false,
                    onClick = { showSeekBarPicker = true },
                )
                GlassContentRow(title = tx(R.string.ui_set_ea234854), description = tx(R.string.ui_set_8d4d105e), showDivider = !minimal) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PlayerPrefs.SKIP_OPTIONS.forEach { seconds ->
                            FilterChip(
                                selected = skipSeconds == seconds,
                                onClick = { prefs.setSkipSeconds(seconds) },
                                colors = chipColors,
                                label = { Text(com.ansu.anime.ui.components.decodingNumbers("${seconds}s")) },
                            )
                        }
                    }
                }
            }

            // The snow is not drawn on TV, so the option is not offered there.
            if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                val pauseSnow by prefs.pauseSnow.collectAsStateWithLifecycle()
                GlassGroupLabel(stringResource(R.string.pause_effects))
                GlassGroup {
                    GlassToggleRow(
                        title = stringResource(R.string.pause_effect_snow),
                        description = stringResource(R.string.pause_effect_snow_desc),
                        checked = pauseSnow,
                        onCheckedChange = prefs::setPauseSnow,
                        showDivider = false,
                    )
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_24b6472f))
            GlassGroup {
                if (!minimal) GlassToggleRow(
                    title = tx(R.string.ui_set_0af39372),
                    description = tx(R.string.ui_set_9d21ae35),
                    checked = hideEpisodeButtons,
                    onCheckedChange = prefs::setHideEpisodeButtons,
                    showDivider = false,
                )
                val animatedIcons by prefs.animatedIcons.collectAsStateWithLifecycle()
                GlassToggleRow(
                    title = tx(R.string.ui_set_ac3bbb08),
                    description = tx(R.string.ui_set_12011d2f),
                    checked = animatedIcons,
                    onCheckedChange = prefs::setAnimatedIcons,
                )
                if (castUnlocked && !com.ansu.anime.ui.tv.rememberIsTv()) {
                    GlassToggleRow(
                        title = tx(R.string.ui_set_13033407),
                        description = tx(R.string.ui_set_f69eb568),
                        checked = castButton,
                        onCheckedChange = prefs::setCastButton,
                    )
                }
                if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                    GlassRow(
                        title = tx(R.string.ui_set_d1535d55),
                        description = tx(R.string.ui_set_5a059092),
                        onClick = { showOrientationSheet = true },
                        trailing = {
                            GlassRowValue(orientationLabel(orientationLock))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AnsuColors.TextTertiary)
                        },
                    )
                }
            }
        }
    }
}

/** A stand-in video frame with the real seek bar and the transport buttons, running on a loop. */
