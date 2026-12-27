@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.about

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Box
import com.ansu.anime.ui.components.BouncyIconButton
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Update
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.BuildConfig
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.data.update.UpdateChannel
import com.ansu.anime.data.update.UpdateCheckResult
import com.ansu.anime.data.update.UpdateState
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.GlassAlertDialog
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassRowValue
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors

/**
 * Update Settings, mirroring vivi-music's `ui/screens/settings/UpdateSettings.kt`:
 *
 *  1. System update (opens the update subscreen) · App version (seven taps unlock Developer options)
 *  2. Automatic update check · Nightly Updates · Notification setting
 *  3. Clear downloaded updates
 *  4. Changelog (Version history) · Commits
 *
 * The two update subscreens vivi routes to are kept: the update screen itself ([UpdateScreen],
 * `Dest.UPDATE`) and the notification settings screen ([NotificationsScreen], new). Changelog opens
 * `Dest.CHANGELOG`; Commits opens the new [CommitsScreen], so both the changelog and the build commit
 * are visible inside the app.
 */
@Composable
fun UpdatesScreen(container: AppContainer, navController: NavHostController) {
    val state by container.updateManager.state.collectAsStateWithLifecycle()
    val channel by container.updateManager.prefs.channel.collectAsStateWithLifecycle()
    val autoCheck by container.updateManager.prefs.autoCheck.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // Read once and refreshed after a clear, so the row shows the cache the moment it is emptied.
    var apkCount by remember { mutableIntStateOf(container.updateManager.cachedApkCount()) }
    var showStorageInfo by rememberSaveable { mutableStateOf(false) }
    val notificationsOn = container.updateManager.notificationsEnabled()
    val developerUnlocked by container.appearancePrefs.developerUnlocked.collectAsStateWithLifecycle()
    // Seven quick taps on App version unlock Developer options, counted within two seconds.
    var versionTaps by remember { mutableStateOf(0) }
    var lastVersionTap by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) { container.updateManager.check() }

    if (showStorageInfo) {
        GlassAlertDialog(
            onDismissRequest = { showStorageInfo = false },
            title = { Text(tx(R.string.ui_set_223e3219)) },
            text = {
                Text(
                    text = tx(R.string.ui_set_de1868de),
                    color = AnsuColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showStorageInfo = false }) {
                    Text("OK", color = AnsuColors.Accent, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    val topBackdrop = rememberBackdropState()
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_9ac41b6a)) },
                navigationIcon = { if (!com.ansu.anime.ui.components.LocalHideBack.current)
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx(R.string.ui_set_0557fa92))
                    }
                },
                actions = {
                    BouncyIconButton(
                        onClick = {
                            container.diagnostics.log(LogCategory.CLICK, "Updates → check from the top bar")
                            container.updateManager.check()
                        },
                        enabled = !state.isChecking && !state.isDownloading,
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = tx(R.string.ui_set_7cf37d1b))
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
                .padding(bottom = 28.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            // 1 · the build
            GlassGroup {
                val press = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                val status = updateStatus(state).first
                val line = com.ansu.anime.ui.components.decodingText(
                    if (state.isChecking) status else "$status · ${BuildConfig.VERSION_NAME}",
                )
                Box(Modifier.graphicsLayer { scaleX = press.value; scaleY = press.value }) {
                    GlassRow(
                        icon = Icons.Filled.Refresh,
                        title = tx(R.string.ui_set_eb1b4bb3),
                        description = line,
                        showDivider = false,
                        onClick = {
                            scope.launch {
                                press.animateTo(0.95f, androidx.compose.animation.core.tween(90))
                                press.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.5f))
                            }
                            if (!state.isChecking && !state.isDownloading) container.updateManager.check()
                        },
                    )
                }
                GlassRow(
                    icon = Icons.Filled.SystemUpdate,
                    title = tx(R.string.ui_set_c450204b),
                    trailing = { UpdateTrailing(state) },
                    onClick = {
                        container.diagnostics.log(LogCategory.CLICK, "Updates → system update opened")
                        navController.navigate(Dest.UPDATE)
                    },
                )
                GlassRow(
                    icon = Icons.Filled.Info,
                    title = tx(R.string.ui_set_93aa6e4b),
                    trailing = { GlassRowValue(BuildConfig.VERSION_NAME) },
                    onClick = {
                        val now = android.os.SystemClock.elapsedRealtime()
                        versionTaps = if (now - lastVersionTap > 2_000L) 1 else versionTaps + 1
                        lastVersionTap = now
                        when {
                            versionTaps >= 7 -> {
                                versionTaps = 0
                                container.appearancePrefs.unlockDeveloperOptions()
                                container.diagnostics.log(LogCategory.CLICK, "Updates → developer options unlocked")
                                Toast.makeText(context, tx(R.string.ui_set_f52c494c), Toast.LENGTH_SHORT).show()
                            }
                            versionTaps >= 4 && !developerUnlocked ->
                                Toast.makeText(
                                    context,
                                    "${7 - versionTaps} more taps to unlock Developer options",
                                    Toast.LENGTH_SHORT,
                                ).show()
                        }
                    },
                )
            }

            Spacer(Modifier.height(10.dp))

            // 2 · checks and notifications
            GlassGroup {
                GlassToggleRow(
                    icon = Icons.Filled.Refresh,
                    title = tx(R.string.ui_set_6f900ce2),
                    description = tx(R.string.ui_set_4d7a18c6),
                    checked = autoCheck,
                    onCheckedChange = { container.updateManager.setAutoCheck(it) },
                    showDivider = false,
                )
                GlassToggleRow(
                    icon = Icons.Filled.Update,
                    title = tx(R.string.ui_set_b4d8061c),
                    description = tx(R.string.ui_set_4ae8fcb0),
                    checked = channel == UpdateChannel.NIGHTLY,
                    onCheckedChange = { nightly ->
                        container.diagnostics.log(
                            LogCategory.CLICK,
                            "Updates → nightly channel ${if (nightly) "on" else "off"}",
                        )
                        container.updateManager.prefs.setChannel(
                            if (nightly) UpdateChannel.NIGHTLY else UpdateChannel.RELEASES,
                        )
                    },
                )
                if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                    GlassRow(
                        icon = Icons.Filled.NotificationsActive,
                        title = tx(R.string.ui_set_f39a7354),
                        description = tx(R.string.ui_set_64f305a3),
                        trailing = { GlassRowValue(if (notificationsOn) tx(R.string.ui_set_00d23a76) else tx(R.string.ui_set_b9f5c797)) },
                        onClick = {
                            container.diagnostics.log(LogCategory.CLICK, "Updates → notification settings opened")
                            navController.navigate(Dest.UPDATE_NOTIFICATIONS)
                        },
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 3 · storage
            GlassGroup {
                GlassRow(
                    icon = Icons.Filled.Delete,
                    title = tx(R.string.ui_set_e93e18bb),
                    description = if (apkCount > 0) "$apkCount APKs found" else tx(R.string.ui_set_b8133ebd),
                    trailing = {
                        BouncyIconButton(
                            onClick = { showStorageInfo = true },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                Icons.Filled.Info,
                                contentDescription = tx(R.string.ui_set_2185e958),
                                tint = AnsuColors.TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    showDivider = false,
                    onClick = {
                        val cleared = container.updateManager.clearCachedApks()
                        apkCount = container.updateManager.cachedApkCount()
                        container.diagnostics.log(
                            LogCategory.CLICK,
                            "Updates → clear downloaded APKs (cleared=$cleared)",
                        )
                        Toast.makeText(
                            context,
                            if (cleared) tx(R.string.ui_set_55df5f27) else tx(R.string.ui_set_c93ffe6e),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                )
            }

            Spacer(Modifier.height(10.dp))

            // 4 · history
            GlassGroup {
                GlassRow(
                    icon = Icons.Filled.History,
                    title = tx(R.string.ui_set_c49182dc),
                    description = tx(R.string.ui_set_6679184f),
                    showDivider = false,
                    onClick = {
                        container.diagnostics.log(LogCategory.CLICK, "Updates → changelog opened")
                        navController.navigate(Dest.CHANGELOG)
                    },
                )
                GlassRow(
                    icon = Icons.Filled.Code,
                    title = tx(R.string.ui_set_7b3e9949),
                    description = tx(R.string.ui_set_c382c38b),
                    onClick = {
                        container.diagnostics.log(LogCategory.CLICK, "Updates → commits opened")
                        navController.navigate(Dest.UPDATE_COMMITS)
                    },
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = tx(R.string.ui_set_a21f8e17),
                style = MaterialTheme.typography.labelSmall,
                color = AnsuColors.TextTertiary,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp),
            )
        }
    }
}

/** The trailing line of "System update", worded as vivi's updater words it: "Update" / "Up to date". */
@Composable
private fun UpdateTrailing(state: UpdateState) {
    val (label, color) = when {
        state.isChecking -> tx(R.string.ui_b_96) to AnsuColors.TextSecondary
        state.isDownloading -> tx(R.string.ui_set_c7e71bad) to AnsuColors.Accent
        state.result is UpdateCheckResult.Available -> tx(R.string.ui_set_06933067) to AnsuColors.Error
        state.result is UpdateCheckResult.Failed -> tx(R.string.ui_set_85e5e1c7) to AnsuColors.Error
        else -> tx(R.string.ui_set_092671d6) to AnsuColors.ScoreGreen
    }
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        fontWeight = FontWeight.Medium,
    )
}

/** The first row's trailing pill used by [UpdateScreen]: the one thing the page has to say first. */
@Composable
internal fun UpdateStatusPill(state: UpdateState, modifier: Modifier = Modifier) {
    val (label, color) = updateStatus(state)
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

/** What the updater is doing, as a label and the colour that belongs to it. */
internal fun updateStatus(state: UpdateState): Pair<String, Color> {
    val failure = state.error
    return when {
        state.isDownloading -> tx(R.string.ui_set_c7e71bad) to AnsuColors.Accent
        state.isChecking -> tx(R.string.ui_b_96) to AnsuColors.TextSecondary
        failure != null -> tx(R.string.ui_set_0b21d364) to AnsuColors.Error
        else -> when (val result = state.result) {
            null -> tx(R.string.ui_set_170635e5) to AnsuColors.TextSecondary
            is UpdateCheckResult.UpToDate -> tx(R.string.ui_set_092671d6) to AnsuColors.ScoreGreen
            is UpdateCheckResult.Failed -> tx(R.string.ui_set_85e5e1c7) to AnsuColors.Error
            is UpdateCheckResult.Available -> tx(R.string.ui_set_217b4168) to AnsuColors.Error
        }
    }
}

/**
 * Opens Anisu's own notification screen, where the runtime permission's switch and the "App updates"
 * channel both live. `ACTION_APP_NOTIFICATION_SETTINGS` exists since Android 8, this app's `minSdk`.
 */
internal fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}
