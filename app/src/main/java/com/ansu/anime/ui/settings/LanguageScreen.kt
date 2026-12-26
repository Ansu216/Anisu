@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import com.ansu.anime.ui.components.CookieShape
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansu.anime.R
import com.ansu.anime.data.prefs.LanguagePrefs
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.theme.AnsuColors

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Badge letters and English name for each entry of [LanguagePrefs.languages]. */
private val LanguageLooks = mapOf(
    "" to ("A" to null),
    "en" to ("En" to "English"),
    "es" to ("Es" to "Spanish"),
    "pt-BR" to ("Pt" to "Portuguese (Brazil)"),
    "fr" to ("Fr" to "French"),
    "de" to ("De" to "German"),
    "it" to ("It" to "Italian"),
    "ru" to ("Ру" to "Russian"),
    "tr" to ("Tr" to "Turkish"),
    "ar" to ("ع" to "Arabic"),
    "hi" to ("हि" to "Hindi"),
    "bn" to ("বা" to "Bengali"),
    "id" to ("Id" to "Indonesian"),
    "ja" to ("あ" to "Japanese"),
    "ko" to ("한" to "Korean"),
    "zh-CN" to ("中" to "Chinese (Simplified)"),
)

/** The app-language list. Every name is written in its own language so it can be found even when the app is in a language you cannot read. */
@Composable
fun LanguageScreen(navController: NavHostController) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(LanguagePrefs.saved(context)) }
    val topBackdrop = rememberBackdropState()
    Scaffold(
        containerColor = AnsuColors.Background,
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(stringResource(R.string.language)) },
                navigationIcon = {
                    if (!com.ansu.anime.ui.components.LocalHideBack.current) {
                        BouncyIconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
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
                .padding(top = padding.calculateTopPadding() + 12.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            GlassGroup {
                LanguagePrefs.languages.forEach { language ->
                    val isSelected = selected == language.tag
                    val (badge, english) = LanguageLooks[language.tag] ?: (language.tag to null)
                    GlassRow(
                        title = language.nativeName.ifEmpty { stringResource(R.string.language_system) },
                        description = english,
                        leading = {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CookieShape)
                                    .background(if (isSelected) AnsuColors.Accent else AnsuColors.AccentSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(badge, color = if (isSelected) AnsuColors.Background else AnsuColors.Accent)
                            }
                        },
                        trailing = if (isSelected) {
                            { Icon(Icons.Filled.Check, contentDescription = null, tint = AnsuColors.Accent) }
                        } else {
                            null
                        },
                        onClick = {
                            if (!isSelected) {
                                selected = language.tag
                                LanguagePrefs.save(context, language.tag)
                                // The new language is applied when the screens are rebuilt.
                                context.findActivity()?.recreate()
                            }
                        },
                    )
                }
            }
        }
    }
}
