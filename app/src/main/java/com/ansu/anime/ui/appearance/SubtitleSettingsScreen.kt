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
import androidx.compose.runtime.saveable.rememberSaveable
import com.ansu.anime.ui.player.ColorSwatchRow
import com.ansu.anime.ui.player.SubtitleBgColors
import com.ansu.anime.ui.player.SubtitlePreview
import com.ansu.anime.ui.player.SubtitleTextColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Everything about how subtitles look, under a preview that follows each change. */
@Composable
fun SubtitleSettingsScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.playerPrefs
    val appearance = container.appearancePrefs
    val subSize by prefs.subtitleSize.collectAsStateWithLifecycle()
    val subHeight by prefs.subtitleHeight.collectAsStateWithLifecycle()
    val subColor by prefs.subtitleColor.collectAsStateWithLifecycle()
    val subBgColor by prefs.subtitleBgColor.collectAsStateWithLifecycle()
    val subBgOpacity by prefs.subtitleBgOpacity.collectAsStateWithLifecycle()
    val subRoundedBg by prefs.subtitleRoundedBg.collectAsStateWithLifecycle()
    val subtitleFontName by appearance.subtitleFontName.collectAsStateWithLifecycle()
    val subtitleFontSeparate by appearance.subtitleFontSeparate.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val subtitleFontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val name = withContext(Dispatchers.IO) { appearance.importFont(uri, true) }
            if (name == null) Toast.makeText(context, "That file is not a font. Pick a .ttf or .otf file.", Toast.LENGTH_LONG).show()
        }
    }
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("Subtitles") },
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
            GlassGroupLabel("Live preview")
            GlassGroup {
                GlassContentRow(title = "Preview", description = "A sample that follows your changes", showDivider = false) {
                    SubtitlePreview(size = subSize, height = subHeight, textColor = subColor, bgColor = subBgColor, bgOpacity = subBgOpacity, roundedBg = subRoundedBg)
                }
            }

            GlassGroupLabel("Text")
            GlassGroup {
                GlassContentRow(title = "Text colour", description = "Colour of the subtitle text", showDivider = false) {
                    ColorSwatchRow(SubtitleTextColors, subColor, prefs::setSubtitleColor)
                }
                GlassSliderRow(
                    title = "Text size",
                    description = "Subtitle text size",
                    valueText = "$subSize sp",
                    value = subSize.toFloat(),
                    valueRange = PlayerPrefs.SUBTITLE_SIZE_RANGE.first.toFloat()..PlayerPrefs.SUBTITLE_SIZE_RANGE.last.toFloat(),
                    onValueChange = { prefs.setSubtitleSize(it.roundToInt()) },
                )
                GlassSliderRow(
                    title = "Vertical position",
                    description = "Distance from the bottom of the video",
                    valueText = "$subHeight %",
                    value = subHeight.toFloat(),
                    valueRange = PlayerPrefs.SUBTITLE_HEIGHT_RANGE.first.toFloat()..PlayerPrefs.SUBTITLE_HEIGHT_RANGE.last.toFloat(),
                    onValueChange = { prefs.setSubtitleHeight(it.roundToInt()) },
                )
            }

            GlassGroupLabel("Background")
            GlassGroup {
                GlassContentRow(title = "Background colour", description = "Box behind the text", showDivider = false) {
                    ColorSwatchRow(SubtitleBgColors, subBgColor, prefs::setSubtitleBgColor)
                }
                GlassSliderRow(
                    title = "Background opacity",
                    description = "0% is clear, 100% is solid",
                    valueText = "$subBgOpacity %",
                    value = subBgOpacity.toFloat(),
                    valueRange = 0f..100f,
                    onValueChange = { prefs.setSubtitleBgOpacity(it.roundToInt()) },
                )
                GlassToggleRow(
                    title = "Rounded background",
                    description = "Soft bars behind each line. Off gives a plain box",
                    checked = subRoundedBg,
                    onCheckedChange = prefs::setSubtitleRoundedBg,
                )
            }

            GlassGroupLabel("Font")
            GlassGroup {
                GlassToggleRow(
                    title = "Use a different font for subtitles",
                    description = "Subtitles get their own font instead of following the app font",
                    checked = subtitleFontSeparate,
                    onCheckedChange = { appearance.setSubtitleFontSeparate(it) },
                    showDivider = false,
                )
                if (subtitleFontSeparate) {
                    GlassContentRow(title = "Subtitle font", description = "Used for subtitles only") {
                        val name = subtitleFontName
                        if (name == null) {
                            FontDropBox(label = "Add your subtitle font", hint = ".ttf or .otf", onClick = { subtitleFontPicker.launch(arrayOf("*/*")) })
                        } else {
                            FontCard(name = name, onDelete = { appearance.clearFont(forSubtitles = true) })
                        }
                    }
                }
            }

            GlassGroupLabel("Reset")
            GlassGroup {
                GlassRow(
                    title = "Reset subtitle style",
                    description = "Back to the default look",
                    showDivider = false,
                    onClick = prefs::resetSubtitleStyle,
                )
            }
        }
    }
}
