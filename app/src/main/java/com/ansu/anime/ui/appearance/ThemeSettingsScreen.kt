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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Colours, AMOLED black, the background animation and fonts, with a preview that follows every change. */
@Composable
fun ThemeSettingsScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.appearancePrefs
    val amoled by prefs.amoledBlack.collectAsStateWithLifecycle()
    val backgroundStyle by prefs.backgroundStyle.collectAsStateWithLifecycle()
    val accent by prefs.accent.collectAsStateWithLifecycle()
    val appFontName by prefs.appFontName.collectAsStateWithLifecycle()
    var showBackgroundPicker by rememberSaveable { mutableStateOf(false) }
    if (showBackgroundPicker) {
        BackgroundAnimationPicker(
            selected = backgroundStyle,
            onSelect = { prefs.setBackgroundStyle(it) },
            onDismiss = { showBackgroundPicker = false },
        )
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appFontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val name = withContext(Dispatchers.IO) { prefs.importFont(uri, false) }
            if (name == null) Toast.makeText(context, "That file is not a font. Pick a .ttf or .otf file.", Toast.LENGTH_LONG).show()
        }
    }
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("Theme") },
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
                GlassContentRow(title = "Preview", description = "Shows the colour, background and animation as you change them", showDivider = false) {
                    ThemePreview(amoled = amoled, backgroundStyle = backgroundStyle)
                }
            }

            GlassGroupLabel("UI colour")
            GlassGroup {
                GlassContentRow(
                    title = "Solid",
                    description = "One colour for buttons, chips, switches and the progress bar. White is default",
                    showDivider = false,
                ) {
                    ColourSwatches(AccentPalette.entries.filter { !it.isMulti }, accent) { prefs.setAccent(it) }
                }
                GlassContentRow(
                    title = "Multi-colour",
                    description = "Two colours blended. Progress bars, the player seek bar and selected pills fade from one to the other",
                ) {
                    ColourSwatches(AccentPalette.entries.filter { it.isMulti }, accent) { prefs.setAccent(it) }
                }
            }

            GlassGroupLabel("Background")
            GlassGroup {
                GlassToggleRow(
                    title = "AMOLED black",
                    description = "Pure black background instead of the default near-black",
                    checked = amoled,
                    onCheckedChange = { prefs.setAmoledBlack(it) },
                    showDivider = false,
                )
                GlassRow(
                    title = "Background animation",
                    description = "Shapes that float behind the screens. Posters and cards stay solid",
                    trailing = { GlassRowValue(backgroundStyle.label) },
                    onClick = { showBackgroundPicker = true },
                )
            }

            GlassGroupLabel("Font")
            GlassGroup {
                GlassContentRow(
                    title = "App font",
                    description = "Use your own font for all text in the app",
                    showDivider = false,
                ) {
                    val name = appFontName
                    if (name == null) {
                        FontDropBox(label = "Add your font", hint = ".ttf or .otf", onClick = { appFontPicker.launch(arrayOf("*/*")) })
                    } else {
                        FontCard(name = name, onDelete = { prefs.clearFont(forSubtitles = false) })
                    }
                }
            }
        }
    }
}

/**
 * A small stand-in for the app: a top bar, a hero card, two tiles and a play button, on the real background
 * colour (pure black when AMOLED is on) with the chosen animation running behind it.
 */
@Composable
private fun ThemePreview(amoled: Boolean, backgroundStyle: BackgroundStyle) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(shape)
            .background(if (amoled) Color.Black else Color(0xFF07080B))
            .border(1.dp, AnsuColors.StrokeGlass, shape),
    ) {
        if (backgroundStyle != BackgroundStyle.NONE) {
            com.ansu.anime.ui.components.BackgroundAnimation(style = backgroundStyle, modifier = Modifier.fillMaxSize())
        }
        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(AnsuColors.SurfaceGlassBase))
                Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(AnsuColors.AccentBrush))
            }
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.weight(1.6f).fillMaxHeight().clip(RoundedCornerShape(14.dp)).background(AnsuColors.AccentSoft),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp).clip(RoundedCornerShape(16.dp)).background(AnsuColors.AccentBrush).padding(horizontal = 14.dp, vertical = 6.dp),
                    ) { Text("Play Ep. 1", color = AnsuColors.OnAccent, style = MaterialTheme.typography.labelLarge) }
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(AnsuColors.SurfaceGlassBase))
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(AnsuColors.SurfaceGlassBase))
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(AnsuColors.AccentSoft)) {
                Box(modifier = Modifier.fillMaxWidth(0.6f).fillMaxHeight().background(AnsuColors.AccentBrush))
            }
        }
    }
}

/** A scrolling row of colour dots. A multi-colour palette is drawn as its two colours blended diagonally. */
@Composable
private fun ColourSwatches(palettes: List<AccentPalette>, selected: AccentPalette, onSelect: (AccentPalette) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        palettes.forEach { palette ->
            val isSelected = palette == selected
            val fill = palette.end?.let { Brush.linearGradient(listOf(palette.color, it)) } ?: androidx.compose.ui.graphics.SolidColor(palette.color)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(fill)
                    .border(if (isSelected) 3.dp else 1.dp, if (isSelected) AnsuColors.TextPrimary else AnsuColors.StrokeGlass, CircleShape)
                    .clickable { onSelect(palette) },
            )
        }
    }
}
