package com.ansu.anime.ui.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Alignment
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

/** The app-language list. Every name is written in its own language so it can be found even when the app is in a language you cannot read. */
@Composable
fun LanguageScreen(navController: NavHostController) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(LanguagePrefs.saved(context)) }
    Scaffold(
        containerColor = AnsuColors.Background,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 4.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BouncyIconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = AnsuColors.TextPrimary)
                }
                Text(stringResource(R.string.language), color = AnsuColors.TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            }
        },
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            items(LanguagePrefs.languages, key = { it.tag }) { language ->
                val label = language.nativeName.ifEmpty { stringResource(R.string.language_system) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (selected != language.tag) {
                                selected = language.tag
                                LanguagePrefs.save(context, language.tag)
                                // The new language is applied when the screens are rebuilt.
                                context.findActivity()?.recreate()
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        label,
                        color = if (selected == language.tag) AnsuColors.Accent else AnsuColors.TextPrimary,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                    )
                    if (selected == language.tag) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = AnsuColors.Accent)
                    }
                }
            }
        }
    }
}
