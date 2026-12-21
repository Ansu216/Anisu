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
import androidx.compose.ui.res.stringResource
import com.ansu.anime.R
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
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.ansu.anime.ui.components.GlassModalBottomSheet
import com.ansu.anime.ui.player.PlayerSeekBar
import com.ansu.anime.ui.player.SeekBarStyle
import com.ansu.anime.ui.player.SeekMarker
import com.ansu.anime.ui.playersettings.SeekBarStylePicker

private fun orientationLabel(key: String) = when (key) {
    PlayerPrefs.ORIENTATION_PORTRAIT -> "Portrait"
    PlayerPrefs.ORIENTATION_SYSTEM -> "System"
    else -> "Landscape"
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
                "Orientation lock",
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
                    if (option == orientationLock) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = AnsuColors.Accent)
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
                title = { Text("Player") },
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

            GlassGroupLabel("Live preview")
            GlassGroup {
                GlassContentRow(title = "Preview", description = "The control bar with your seek bar style and buttons", showDivider = false) {
                    PlayerControlsPreview(style = style, hideEpisodeButtons = hideEpisodeButtons && !minimal, skipSeconds = skipSeconds, minimal = minimal)
                }
            }

            GlassGroupLabel(if (minimal) "Skipping" else "Seek bar")
            GlassGroup {
                if (!minimal) GlassRow(
                    title = "Seek bar style",
                    description = "How the progress bar looks in the player",
                    trailing = { GlassRowValue(style.label) },
                    showDivider = false,
                    onClick = { showSeekBarPicker = true },
                )
                GlassContentRow(title = "Skip duration", description = "Jump length for double tap and skip buttons", showDivider = !minimal) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PlayerPrefs.SKIP_OPTIONS.forEach { seconds ->
                            FilterChip(
                                selected = skipSeconds == seconds,
                                onClick = { prefs.setSkipSeconds(seconds) },
                                colors = chipColors,
                                label = { Text("${seconds}s") },
                            )
                        }
                    }
                }
            }

            GlassGroupLabel("Controls")
            GlassGroup {
                if (!minimal) GlassToggleRow(
                    title = "Hide next and previous",
                    description = "Remove the previous and next episode buttons from the player controls",
                    checked = hideEpisodeButtons,
                    onCheckedChange = prefs::setHideEpisodeButtons,
                    showDivider = false,
                )
                if (castUnlocked) {
                    GlassToggleRow(
                        title = "Cast button",
                        description = "Show a Chromecast button in the player's top bar, between the autoplay switch and the lock",
                        checked = castButton,
                        onCheckedChange = prefs::setCastButton,
                    )
                }
                GlassRow(
                    title = "Orientation lock",
                    description = "Which way the player opens",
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

/** A stand-in video frame with the real seek bar and the transport buttons, running on a loop. */
@Composable
private fun PlayerControlsPreview(style: SeekBarStyle, hideEpisodeButtons: Boolean, skipSeconds: Int, minimal: Boolean) {
    val progress by androidx.compose.animation.core.rememberInfiniteTransition(label = "playerPreview").animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(4000, easing = androidx.compose.animation.core.LinearEasing),
            androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "playerPreviewProgress",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF3F5A8C), Color(0xFF1B2236)))),
    ) {
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (!hideEpisodeButtons) Icon(Icons.Filled.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            if (!hideEpisodeButtons) Icon(Icons.Filled.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Text(
            "${skipSeconds}s",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
        )
        PlayerSeekBar(
            positionMs = (progress * 100_000f).toLong(),
            durationMs = 100_000L,
            onSeek = {},
            trackHeight = 8.dp,
            thumbWidth = 4.dp,
            thumbHeight = 16.dp,
            showEndDot = false,
            style = style,
            bufferedMs = ((progress + 0.15f).coerceAtMost(1f) * 100_000f).toLong(),
            markers = emptyList<SeekMarker>(),
            interactive = false,
            minimal = minimal,
            compact = true,
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}
