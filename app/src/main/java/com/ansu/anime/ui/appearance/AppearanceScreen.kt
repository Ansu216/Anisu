@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.appearance

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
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
import androidx.compose.material.icons.filled.FilterFrames
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.AppearancePrefs
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors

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
                title = { Text(tx(R.string.ui_set_a1c58e94)) },
                navigationIcon = { if (!com.ansu.anime.ui.components.LocalHideBack.current)
                    BouncyIconButton(onClick = paneBack ?: { navController.popBackStack(); Unit }) {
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
            GlassGroupLabel(tx(R.string.ui_set_4f2fac7b))
            GlassGroup {
                AppearanceTile(Icons.Filled.Palette, tx(R.string.ui_set_d7217571), tx(R.string.ui_set_262be15e), showDivider = false) { navController.navigate(Dest.APPEARANCE_THEME) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                if (!com.ansu.anime.ui.tv.rememberIsTv()) AppearanceTile(Icons.Filled.LinearScale, tx(R.string.ui_set_3e5ee105), tx(R.string.ui_set_57436c91)) { navController.navigate(Dest.APPEARANCE_NAV_BAR) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.BlurOn, tx(R.string.ui_set_499084a5), tx(R.string.ui_set_5ee762fd)) { navController.navigate(Dest.APPEARANCE_FROSTED) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.Dashboard, tx(R.string.ui_set_ebd9bec4), tx(R.string.ui_set_16a6e0e6)) { navController.navigate(Dest.APPEARANCE_LAYOUT) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                if (!com.ansu.anime.ui.tv.rememberIsTv()) AppearanceTile(Icons.Filled.Apps, tx(R.string.ui_set_effff60d), tx(R.string.ui_set_a5546b85)) { navController.navigate(Dest.APPEARANCE_ICON) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.FilterFrames, tx(R.string.ui_set_2b81bb9b), tx(R.string.ui_set_c8ebc82f)) { navController.navigate(Dest.APPEARANCE_FRAMES) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
            }

            GlassGroupLabel(tx(R.string.ui_set_3627fc6c))
            GlassGroup {
                AppearanceTile(Icons.Filled.Subtitles, tx(R.string.ui_set_6a73085e), tx(R.string.ui_set_af710bb0), showDivider = false) { navController.navigate(Dest.APPEARANCE_SUBTITLES) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
                AppearanceTile(Icons.Filled.PlayCircle, tx(R.string.ui_set_636da1d3), tx(R.string.ui_set_1e43d18f)) { navController.navigate(Dest.APPEARANCE_PLAYER) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
            }

            GlassGroupLabel(tx(R.string.ui_set_9dffbf69))
            GlassGroup {
                AppearanceTile(Icons.Filled.Language, tx(R.string.ui_set_4994a8ff), tx(R.string.ui_set_03f4637a), showDivider = false) { navController.navigate(Dest.APPEARANCE_LANGUAGE) { if (paneBack != null) { com.ansu.anime.ui.components.PaneSwitch.sideways = true; navController.currentDestination?.route?.let { popUpTo(it) { inclusive = true } } }; launchSingleTop = true } }
            }

            GlassGroupLabel(tx(R.string.ui_set_526d688f))
            GlassGroup {
                val askReset = com.ansu.anime.ui.components.rememberResetConfirm(
                    tx(R.string.ui_set_38a3fc2c),
                    tx(R.string.ui_set_5ece8c4c),
                ) {
                    val a = container.appearancePrefs
                    a.setNavBarRoundness(AppearancePrefs.DEFAULT_NAV_ROUNDNESS)
                    a.setNavBarFrostiness(AppearancePrefs.DEFAULT_NAV_FROSTINESS)
                    a.setNavBarBackdropBlur(AppearancePrefs.DEFAULT_NAV_BACKDROP_BLUR)
                    a.setAmoledBlack(AppearancePrefs.DEFAULT_AMOLED)
                    a.clearThemeChoice()
                    a.resetFrames()
                    container.playerPrefs.resetSubtitleStyle()
                    com.ansu.anime.ui.components.GlassTuning.resetToPixelOsDefaults(context)
                }
                GlassRow(
                    title = tx(R.string.ui_set_ba0d7931),
                    description = tx(R.string.ui_set_babdfede),
                    showDivider = false,
                    onClick = askReset,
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
            Icon(Icons.Filled.Delete, contentDescription = tx(R.string.ui_set_e2131ba4), tint = AnsuColors.Error)
        }
    }
}
