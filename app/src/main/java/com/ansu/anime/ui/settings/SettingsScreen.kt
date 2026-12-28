@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.settings

import com.ansu.anime.ui.tv.isTv
import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.ui.components.pressBounce
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.CookieShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.withoutTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.HeavyGlassCard
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors

/**
 * Settings is organized as a stack of category cards, the same shape used by the rest of the app:
 * a small section label over a frosted-glass group whose rows drill into a single sub-screen. The
 * groups read top to bottom as the things a user actually looks for — their account, how the app
 * looks, where content comes from, the app itself, and finally the credits.
 */
@Composable
fun SettingsScreen(container: AppContainer, navController: NavHostController) {
    // Two panes: back leaves Settings altogether, not just the category open on the right.
    val twoPane = com.ansu.anime.ui.components.LocalTabletMode.current && !com.ansu.anime.ui.components.isTabletPortrait()
    var confirmLogout by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    if (confirmLogout) {
        com.ansu.anime.ui.components.GlassAlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(tx(R.string.ui_set_d2ed03f3)) },
            text = { Text(tx(R.string.ui_set_e4f75e58)) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    confirmLogout = false
                    container.aniListRepository.logout()
                }) { Text(tx(R.string.ui_set_4394c8d8)) }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { confirmLogout = false }) { Text(tx(R.string.ui_set_ea478870)) } },
        )
    }
    val leave: () -> Unit = {
        if (!(twoPane && navController.popBackStack(Dest.SETTINGS, true))) navController.popBackStack()
    }
    androidx.activity.compose.BackHandler(enabled = twoPane) { leave() }
    // Opening from the list replaces the page beside it, so Back always returns to Settings itself.
    // Beside a detail pane (landscape tablet) the row whose page is open is highlighted.
    val split = com.ansu.anime.ui.components.LocalTabletMode.current && !com.ansu.anime.ui.components.isTabletPortrait()
    val entry by navController.currentBackStackEntryFlow.collectAsStateWithLifecycle(navController.currentBackStackEntry)
    val route = entry?.destination?.route
    val openRoute = when {
        !split || route == null -> null
        route == Dest.SETTINGS || route.startsWith(Dest.APPEARANCE) -> Dest.APPEARANCE
        else -> route
    }
    fun open(route: String) {
        navController.navigate(route) { popUpTo(Dest.SETTINGS) }
    }
    val viewer by container.aniListRepository.viewer.collectAsStateWithLifecycle()
    val isLoggedIn by container.aniListRepository.isLoggedIn.collectAsStateWithLifecycle()
    val developerUnlocked by container.appearancePrefs.developerUnlocked.collectAsStateWithLifecycle()

    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(stringResource(com.ansu.anime.R.string.settings)) },
                navigationIcon = {
                    BouncyIconButton(onClick = leave) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(com.ansu.anime.R.string.back))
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
            val incognito by container.playerPrefs.incognito.collectAsStateWithLifecycle()
            val animationsOff by container.appearancePrefs.animationsOff.collectAsStateWithLifecycle()
            SettingsGroup(title = "Quick settings") {
                com.ansu.anime.ui.components.GlassToggleRow(
                    title = "Incognito mode",
                    description = "Watch without saving history or progress.",
                    checked = incognito,
                    onCheckedChange = container.playerPrefs::setIncognito,
                )
                com.ansu.anime.ui.components.GlassToggleRow(
                    title = "Turn off animations",
                    description = "For older or slower devices.",
                    checked = animationsOff,
                    onCheckedChange = container.appearancePrefs::setAnimationsOff,
                    showDivider = false,
                )
            }

            SettingsGroup(title = stringResource(com.ansu.anime.R.string.group_account)) {
                AccountRow(
                    name = viewer?.name,
                    avatarUrl = viewer?.avatarUrl,
                    isLoggedIn = isLoggedIn,
                    onConnect = { navController.navigate(Dest.ANILIST_LOGIN) },
                    onLogout = { confirmLogout = true },
                )
            }

            SettingsGroup(title = stringResource(com.ansu.anime.R.string.group_personalization)) {
                SettingsRow(
                    icon = Icons.Filled.Palette,
                    title = stringResource(com.ansu.anime.R.string.appearance),
                    subtitle = stringResource(com.ansu.anime.R.string.appearance_sub),
                    onClick = { open(Dest.APPEARANCE) },
                    selected = openRoute == Dest.APPEARANCE,
                )
                SettingsRow(
                    icon = Icons.Filled.Home,
                    title = stringResource(com.ansu.anime.R.string.home_layout),
                    subtitle = stringResource(com.ansu.anime.R.string.home_layout_sub),
                    showDivider = false,
                    onClick = { open(Dest.HOME_LAYOUT) },
                    selected = openRoute == Dest.HOME_LAYOUT,
                )
            }

            SettingsGroup(title = stringResource(com.ansu.anime.R.string.group_player)) {
                SettingsRow(
                    icon = Icons.Filled.PlayCircle,
                    title = stringResource(com.ansu.anime.R.string.playback),
                    subtitle = stringResource(com.ansu.anime.R.string.playback_sub),
                    showDivider = false,
                    onClick = { open(Dest.PLAYER_STREAMING) },
                    selected = openRoute == Dest.PLAYER_STREAMING,
                )
            }

            SettingsGroup(title = stringResource(com.ansu.anime.R.string.group_content)) {
                SettingsRow(
                    icon = Icons.Filled.Extension,
                    title = stringResource(com.ansu.anime.R.string.extensions),
                    subtitle = stringResource(com.ansu.anime.R.string.extensions_sub),
                    showDivider = false,
                    onClick = { open(Dest.EXTENSIONS) },
                    selected = openRoute == Dest.EXTENSIONS,
                )
            }

            SettingsGroup(title = stringResource(com.ansu.anime.R.string.group_app)) {
                SettingsRow(
                    icon = Icons.Filled.SystemUpdate,
                    title = stringResource(com.ansu.anime.R.string.updates),
                    subtitle = stringResource(com.ansu.anime.R.string.updates_sub),
                    showDivider = false,
                    onClick = { open(Dest.UPDATES) },
                    selected = openRoute == Dest.UPDATES,
                )
                SettingsRow(
                    icon = Icons.Filled.BugReport,
                    title = stringResource(com.ansu.anime.R.string.system),
                    subtitle = stringResource(com.ansu.anime.R.string.system_sub),
                    onClick = { open(Dest.SYSTEM) },
                    selected = openRoute == Dest.SYSTEM,
                )
                SettingsRow(
                    icon = Icons.Filled.Backup,
                    title = stringResource(com.ansu.anime.R.string.backup),
                    subtitle = stringResource(com.ansu.anime.R.string.backup_sub),
                    onClick = { open(Dest.BACKUP) },
                    selected = openRoute == Dest.BACKUP,
                )
                val tvContext = androidx.compose.ui.platform.LocalContext.current
                if (tvContext.isTv()) {
                    SettingsRow(
                        icon = Icons.Filled.Backup,
                        title = "Set up from phone",
                        subtitle = "Scan a code to copy your sign-in, settings and extensions",
                        onClick = {
                            tvContext.startActivity(
                                android.content.Intent(tvContext, com.ansu.anime.ui.tv.TvLoginActivity::class.java),
                            )
                        },
                        selected = false,
                    )
                }
            }

            SettingsGroup(title = stringResource(com.ansu.anime.R.string.group_info)) {
                SettingsRow(
                    icon = Icons.Filled.Description,
                    title = stringResource(com.ansu.anime.R.string.license),
                    subtitle = stringResource(com.ansu.anime.R.string.license_sub),
                    onClick = { open(Dest.LICENSES) },
                    selected = openRoute == Dest.LICENSES,
                )
                SettingsRow(
                    icon = Icons.Filled.Info,
                    title = stringResource(com.ansu.anime.R.string.about),
                    subtitle = stringResource(com.ansu.anime.R.string.about_sub),
                    showDivider = false,
                    onClick = { open(Dest.ABOUT) },
                    selected = openRoute == Dest.ABOUT,
                )
            }

            // Hidden category: it only exists once the seven taps in Updates have unlocked it.
            if (developerUnlocked) {
                SettingsGroup(title = stringResource(com.ansu.anime.R.string.group_developer)) {
                    SettingsRow(
                        icon = Icons.Filled.Code,
                        title = stringResource(com.ansu.anime.R.string.developer_options),
                        subtitle = stringResource(com.ansu.anime.R.string.developer_options_sub),
                        showDivider = false,
                        onClick = { open(Dest.DEVELOPER_OPTIONS) },
                        selected = openRoute == Dest.DEVELOPER_OPTIONS,
                    )
                }
            }
        }
    }
}

/** One category: a small label above a frosted card holding its rows. */
@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Text(
            text = title.uppercase(),
            style = com.ansu.anime.ui.components.SettingsLabelStyle,
            color = AnsuColors.TextSecondary,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 10.dp),
        )
        HeavyGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            tintAlpha = 0.5f,
        ) {
            Column { content() }
        }
    }
}

/** The AniList account block, kept at the top of Settings because it is the one live-status row. */
@Composable
private fun AccountRow(
    name: String?,
    avatarUrl: String?,
    isLoggedIn: Boolean,
    onConnect: () -> Unit,
    onLogout: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (avatarUrl != null) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                modifier = Modifier.size(44.dp).clip(CircleShape),
            )
        } else {
            Box(
                modifier = Modifier.size(44.dp).clip(CookieShape).background(AnsuColors.AccentSoft),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name ?: stringResource(com.ansu.anime.R.string.not_connected), style = MaterialTheme.typography.titleSmall)
            Text(
                if (isLoggedIn) stringResource(com.ansu.anime.R.string.anilist_connected) else stringResource(com.ansu.anime.R.string.connect_to_sync),
                style = MaterialTheme.typography.bodyMedium,
                color = AnsuColors.TextSecondary,
            )
        }
        if (isLoggedIn) {
            TextButton(onClick = onLogout) { Text(stringResource(com.ansu.anime.R.string.log_out)) }
        } else {
            Button(onClick = onConnect) { Text(stringResource(com.ansu.anime.R.string.connect)) }
        }
    }
}

/** A single tappable row inside a group. [showDivider] is kept so existing callers compile; no divider line is drawn any more. */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showDivider: Boolean = true,
    selected: Boolean = false,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp).pressBounce(0.97f).clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .background(androidx.compose.animation.animateColorAsState(if (selected) AnsuColors.AccentSoft else androidx.compose.ui.graphics.Color.Transparent, label = "settingsSelected").value)
                .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = com.ansu.anime.ui.components.SettingsRowVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CookieShape).background(AnsuColors.AccentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = AnsuColors.Accent, modifier = Modifier.size(20.dp))
            }
            Column(
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(title, style = com.ansu.anime.ui.components.SettingsTitleStyle, color = AnsuColors.TextPrimary)
                Text(subtitle, style = com.ansu.anime.ui.components.SettingsDescriptionStyle, color = AnsuColors.TextSecondary)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AnsuColors.TextTertiary)
        }
    }
}
