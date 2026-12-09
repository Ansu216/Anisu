package com.ansu.anime.ui.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.core.model.SEpisode
import com.ansu.anime.data.prefs.DetailsLayout
import com.ansu.anime.di.AppContainer

/**
 * The details page. Which layout draws it is a setting (Settings > Appearance > Layout > Details layout):
 * [ClassicDetailsScreen] (the original) or [StreamingDetailsScreen] (hero logo, action row and tabs).
 */
@Composable
fun DetailsScreen(
    container: AppContainer,
    navController: NavHostController,
    onEpisodeSelected: (SEpisode) -> Unit,
    /** Plays an episode in a chosen mode: true = the player picks the stream (Auto), false = the source picker opens. */
    onEpisodePlayWith: (SEpisode, Boolean) -> Unit,
) {
    val layout by container.appearancePrefs.detailsLayout.collectAsStateWithLifecycle()
    when (layout) {
        DetailsLayout.CLASSIC -> ClassicDetailsScreen(container, navController, onEpisodeSelected, onEpisodePlayWith)
        DetailsLayout.STREAMING -> StreamingDetailsScreen(container, navController, onEpisodeSelected, onEpisodePlayWith)
    }
}
