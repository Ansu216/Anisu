@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.ui.graphics.vector.ImageVector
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

/**
 * Appearance is only a menu now: every tile opens its own screen. Each screen owns its settings and,
 * where a change is visual, a live preview at the top.
 */
@Composable
fun AppearanceScreen(container: AppContainer, navController: NavHostController) {
    val context = LocalContext.current
    val topBackdrop = rememberBackdropState()
    val paneBack = com.ansu.anime.ui.components.LocalPaneBack.current
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("Appearance") },
                navigationIcon = { if (!com.ansu.anime.ui.components.LocalHideBack.current)
                    BouncyIconButton(onClick = paneBack ?: { navController.popBackStack(); Unit }) {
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
            GlassGroupLabel("Look")
            GlassGroup {
                AppearanceTile(Icons.Filled.Palette, "Theme", "Colours, AMOLED black, background animation and fonts", showDivider = false) { navController.navigate(Dest.APPEARANCE_THEME) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.LinearScale, "Navigation bar", "Roundness, opacity and blur of the bottom bar") { navController.navigate(Dest.APPEARANCE_NAV_BAR) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.BlurOn, "Frosted blur", "Fine tune the glass used across the app") { navController.navigate(Dest.APPEARANCE_FROSTED) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.Dashboard, "Layout", "Tablet mode and the details page") { navController.navigate(Dest.APPEARANCE_LAYOUT) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.Apps, "App icon", "Pick the icon on your home screen") { navController.navigate(Dest.APPEARANCE_ICON) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
            }

            GlassGroupLabel("Watching")
            GlassGroup {
                AppearanceTile(Icons.Filled.Subtitles, "Subtitles", "Font, colours, size and position", showDivider = false) { navController.navigate(Dest.APPEARANCE_SUBTITLES) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.PlayCircle, "Player", "Seek bar, controls and how the player opens") { navController.navigate(Dest.APPEARANCE_PLAYER) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
            }

            GlassGroupLabel("Text")
            GlassGroup {
                AppearanceTile(Icons.Filled.Language, "Language", "App language and title language", showDivider = false) { navController.navigate(Dest.APPEARANCE_LANGUAGE) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
            }

            GlassGroupLabel("Reset")
            GlassGroup {
                GlassRow(
                    title = "Reset appearance",
                    description = "Theme, navigation bar, frosted blur and subtitle look back to default",
                    showDivider = false,
                    onClick = {
                        val a = container.appearancePrefs
                        a.setNavBarRoundness(AppearancePrefs.DEFAULT_NAV_ROUNDNESS)
                        a.setNavBarFrostiness(AppearancePrefs.DEFAULT_NAV_FROSTINESS)
                        a.setNavBarBackdropBlur(AppearancePrefs.DEFAULT_NAV_BACKDROP_BLUR)
                        a.setAmoledBlack(AppearancePrefs.DEFAULT_AMOLED)
                        a.clearThemeChoice()
                        container.playerPrefs.resetSubtitleStyle()
                        com.ansu.anime.ui.components.GlassTuning.resetToPixelOsDefaults(context)
                    },
                )
            }
        }
    }
}

/** One tappable tile of the Appearance menu. */
@Composable
private fun AppearanceTile(icon: ImageVector, title: String, subtitle: String, showDivider: Boolean = true, onClick: () -> Unit) {
    GlassRow(
        icon = icon,
        title = title,
        description = subtitle,
        showDivider = showDivider,
        trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AnsuColors.TextTertiary) },
        onClick = onClick,
    )
}

/** The empty state: a dashed box to tap, with a plus and what to add. */
@Composable
internal fun FontDropBox(label: String, hint: String, onClick: () -> Unit) {
    val stroke = AnsuColors.TextTertiary
    val corner = 16.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(corner))
            .clickable(onClick = onClick)
            .drawBehind {
                drawRoundRect(
                    color = stroke,
                    cornerRadius = CornerRadius(corner.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx())),
                    ),
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, tint = AnsuColors.TextSecondary)
        Text(label, style = MaterialTheme.typography.titleSmall, color = AnsuColors.TextPrimary)
        Text(hint, style = MaterialTheme.typography.labelMedium, color = AnsuColors.TextSecondary)
    }
}

/** A font that was added: its name, and a bin to remove it (which brings the box above back). */
@Composable
internal fun FontCard(name: String, onDelete: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AnsuColors.SurfaceGlassBase.copy(alpha = 0.5f))
            .border(1.dp, AnsuColors.StrokeGlass, shape)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Shown in the font itself, once it has been applied.
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = AnsuColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        BouncyIconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Remove font", tint = AnsuColors.Error)
        }
    }
}
