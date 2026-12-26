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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.TitleLanguage
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassRowValue
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.ansu.anime.data.prefs.LanguagePrefs

/** App language (opens the full list) and the language titles are shown in. */
@Composable
fun LanguageHubScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.appearancePrefs
    val titleLanguage by prefs.titleLanguage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appLanguageTag = LanguagePrefs.saved(context)
    val appLanguageName = LanguagePrefs.languages.firstOrNull { it.tag == appLanguageTag }?.nativeName?.ifEmpty { tx(R.string.ui_set_c08969ef) } ?: tx(R.string.ui_set_c08969ef)
    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_4994a8ff)) },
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
            GlassGroupLabel(tx(R.string.ui_set_ac863f34))
            GlassGroup {
                GlassRow(
                    title = tx(R.string.ui_set_57eeaf8f),
                    description = tx(R.string.ui_set_a83562b6),
                    trailing = {
                        GlassRowValue(appLanguageName)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AnsuColors.TextTertiary)
                    },
                    showDivider = false,
                    onClick = { navController.navigate(Dest.LANGUAGE) },
                )
            }

            GlassGroupLabel(tx(R.string.ui_set_86125790))
            GlassGroup {
                GlassContentRow(
                    title = tx(R.string.ui_set_6a2e3d37),
                    description = tx(R.string.ui_set_1f67de2d),
                    showDivider = false,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TitleLanguage.entries.forEach { language ->
                            FilterChip(
                                selected = titleLanguage == language,
                                onClick = { prefs.setTitleLanguage(language) },
                                label = { Text(language.label) },
                            )
                        }
                    }
                }
            }
        }
    }
}
