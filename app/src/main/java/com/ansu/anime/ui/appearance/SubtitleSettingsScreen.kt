@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.PlayerPrefs
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassSliderRow
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import kotlin.math.roundToInt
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
            if (name == null) Toast.makeText(context, tx(R.string.ui_set_d476c209), Toast.LENGTH_LONG).show()
        }
    }
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_6a73085e)) },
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
            GlassGroupLabel(tx(R.string.ui_set_7d0b61c6))
            GlassGroup {
                GlassContentRow(title = tx(R.string.ui_set_31fde7b0), description = tx(R.string.ui_set_b8588959), showDivider = false) {
                    SubtitlePreview(size = subSize, height = subHeight, textColor = subColor, bgColor = subBgColor, bgOpacity = subBgOpacity, roundedBg = subRoundedBg)
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_9dffbf69))
            GlassGroup {
                GlassContentRow(title = tx(R.string.ui_set_3749c734), description = tx(R.string.ui_set_b512c699), showDivider = false) {
                    ColorSwatchRow(SubtitleTextColors, subColor, prefs::setSubtitleColor)
                }
                GlassSliderRow(
                    title = tx(R.string.ui_set_185d2662),
                    description = tx(R.string.ui_set_90016583),
                    valueText = "$subSize sp",
                    value = subSize.toFloat(),
                    valueRange = PlayerPrefs.SUBTITLE_SIZE_RANGE.first.toFloat()..PlayerPrefs.SUBTITLE_SIZE_RANGE.last.toFloat(),
                    onValueChange = { prefs.setSubtitleSize(it.roundToInt()) },
                )
                GlassSliderRow(
                    title = tx(R.string.ui_set_76278e12),
                    description = tx(R.string.ui_set_8f30b40b),
                    valueText = "$subHeight %",
                    value = subHeight.toFloat(),
                    valueRange = PlayerPrefs.SUBTITLE_HEIGHT_RANGE.first.toFloat()..PlayerPrefs.SUBTITLE_HEIGHT_RANGE.last.toFloat(),
                    onValueChange = { prefs.setSubtitleHeight(it.roundToInt()) },
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_a9ded1e5))
            GlassGroup {
                GlassContentRow(title = tx(R.string.ui_set_172a15a2), description = tx(R.string.ui_set_40401ee1), showDivider = false) {
                    ColorSwatchRow(SubtitleBgColors, subBgColor, prefs::setSubtitleBgColor)
                }
                GlassSliderRow(
                    title = tx(R.string.ui_set_96fd2b79),
                    description = tx(R.string.ui_set_x_pct),
                    valueText = "$subBgOpacity %",
                    value = subBgOpacity.toFloat(),
                    valueRange = 0f..100f,
                    onValueChange = { prefs.setSubtitleBgOpacity(it.roundToInt()) },
                )
                GlassToggleRow(
                    title = tx(R.string.ui_set_ac24d0d7),
                    description = tx(R.string.ui_set_57dafa5f),
                    checked = subRoundedBg,
                    onCheckedChange = prefs::setSubtitleRoundedBg,
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_194f5394))
            GlassGroup {
                GlassToggleRow(
                    title = tx(R.string.ui_set_5f6cb462),
                    description = tx(R.string.ui_set_0ab2b0ee),
                    checked = subtitleFontSeparate,
                    onCheckedChange = { appearance.setSubtitleFontSeparate(it) },
                    showDivider = false,
                )
                if (subtitleFontSeparate) {
                    GlassContentRow(title = tx(R.string.ui_set_f30869a5), description = tx(R.string.ui_set_594b2959)) {
                        val name = subtitleFontName
                        if (name == null) {
                            if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                            FontDropBox(label = tx(R.string.ui_set_054eab90), hint = ".ttf or .otf", onClick = { subtitleFontPicker.launch(arrayOf("*/*")) })
                            }
                        } else {
                            FontCard(name = name, onDelete = { appearance.clearFont(forSubtitles = true) })
                        }
                    }
                }
            }

            GlassGroupLabel(tx(R.string.ui_set_526d688f))
            GlassGroup {
                val askReset = com.ansu.anime.ui.components.rememberResetConfirm(tx(R.string.ui_set_b58ec154), tx(R.string.ui_set_40f1e949)) { prefs.resetSubtitleStyle() }
                GlassRow(
                    title = tx(R.string.ui_set_65496cc4),
                    description = tx(R.string.ui_set_7e412ba8),
                    showDivider = false,
                    onClick = askReset,
                )
            }
        }
    }
}
