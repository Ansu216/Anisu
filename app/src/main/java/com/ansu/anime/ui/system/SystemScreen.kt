@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.system

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.ui.components.BouncyIconButton
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.withoutTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.theme.AnsuColors
import java.io.File

/**
 * Settings → System, rebuilt from scratch: a header, then one black-glass card for the diagnostics
 * tooling, whose report can be shared or saved to the device. Backup and restore used to be the
 * second card here; it has its own screen now, one row above in Settings.
 */
@Composable
fun SystemScreen(container: AppContainer, navController: NavHostController) {
    val context = LocalContext.current
    val diagnostics = container.diagnostics
    var refresh by remember { mutableIntStateOf(0) }
    var loggingEnabled by remember { mutableStateOf(diagnostics.enabled) }

    // Save the diagnostics report to a location the user picks (Downloads, Drive, …), not only share it.
    val saveLogsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val file = diagnostics.buildExportFile()
        if (file == null) {
            toast(context, tx(R.string.ui_b_628))
            return@rememberLauncherForActivityResult
        }
        val saved = writeFileTo(context, uri, file)
        toast(context, if (saved) tx(R.string.ui_b_629) else tx(R.string.ui_b_630))
        if (saved) diagnostics.log(LogCategory.CLICK, "Diagnostics report saved to device (${file.length()} bytes)")
        refresh++
    }

    val topBackdrop = rememberBackdropState()
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_b_631)) },
                navigationIcon = { if (!com.ansu.anime.ui.components.LocalHideBack.current)
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx(R.string.ui_b_35))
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HeaderCard(
                sessionCount = diagnostics.sessionEntries().size,
                sizeBytes = diagnostics.logSizeBytes(),
                lastCrashAt = diagnostics.lastCrashAt,
                refreshKey = refresh,
            )

            Column {
                GlassGroupLabel("Diagnostics")
                Text(
                    text = "Anisu keeps a local log of crashes, playback, taps, navigation and network errors. It is on by default and can be switched off at any time; nothing is ever uploaded, the report is written on this device and only you decide whether to share or save it. Entries older than 7 days are deleted automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AnsuColors.TextSecondary,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                )
                GlassGroup {
                    GlassToggleRow(
                        icon = Icons.Filled.BugReport,
                        title = tx(R.string.ui_b_633),
                        description = if (loggingEnabled) tx(R.string.ui_b_634) else tx(R.string.ui_b_635),
                        checked = loggingEnabled,
                        onCheckedChange = { on ->
                            diagnostics.setEnabled(on)
                            loggingEnabled = on
                            refresh++
                        },
                    )
                    if (!com.ansu.anime.ui.tv.rememberIsTv()) GlassRow(
                        icon = Icons.Filled.FileUpload,
                        title = tx(R.string.ui_b_636),
                        description = tx(R.string.ui_b_637),
                        showDivider = false,
                        onClick = {
                            val file = diagnostics.buildExportFile()
                            if (file == null) {
                                toast(context, tx(R.string.ui_b_628))
                            } else {
                                val intent = diagnostics.exportIntent(file)
                                if (intent == null) {
                                    toast(context, tx(R.string.ui_b_638))
                                } else {
                                    diagnostics.log(LogCategory.CLICK, "Export logs shared (${file.length()} bytes)")
                                    runCatching { context.startActivity(Intent.createChooser(intent, tx(R.string.ui_b_639))) }
                                    refresh++
                                }
                            }
                        },
                    )
                    GlassRow(
                        icon = Icons.Filled.Save,
                        title = tx(R.string.ui_b_640),
                        description = tx(R.string.ui_b_641),
                        onClick = { runCatching { saveLogsLauncher.launch("Anisu-diagnostics-${timestampName()}.txt") }.onFailure { toast(context, "No file picker on this device") } },
                    )
                    GlassRow(
                        icon = Icons.Filled.Delete,
                        title = tx(R.string.ui_b_642),
                        description = tx(R.string.ui_b_643),
                        onClick = {
                            container.diagnostics.clear()
                            container.diagnostics.log(LogCategory.CLICK, "Diagnostics log cleared by the user")
                            refresh++
                        },
                    )
                }
            }
        }
    }
}

/** Header card: what the diagnostics log currently holds, over a soft accent glow. */
@Composable
private fun HeaderCard(sessionCount: Int, sizeBytes: Long, lastCrashAt: Long, refreshKey: Int) {
    val stamp = remember(refreshKey) { System.currentTimeMillis() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(AnsuColors.Accent.copy(alpha = 0.18f), AnsuColors.BackgroundElevated),
                ),
            )
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = AnsuColors.TextPrimary, modifier = Modifier.size(28.dp))
                Text(
                    tx(R.string.ui_b_644),
                    style = MaterialTheme.typography.titleLarge,
                    color = AnsuColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            InfoLine(tx(R.string.ui_b_645), sessionCount.toString())
            InfoLine(tx(R.string.ui_b_646), formatBytes(sizeBytes))
            InfoLine(tx(R.string.ui_b_647), if (lastCrashAt > 0L) relativeStamp(lastCrashAt, stamp) else tx(R.string.ui_b_511))
        }
    }
}

/** A black-glass card with a heading. */
@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AnsuColors.TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = AnsuColors.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

/** Copies [source] into the document the user chose through the system file picker. */
private fun writeFileTo(context: Context, uri: Uri, source: File): Boolean = runCatching {
    context.contentResolver.openOutputStream(uri)?.use { output ->
        source.inputStream().use { it.copyTo(output) }
    } ?: error("The system returned no writable file")
    true
}.getOrDefault(false)

private fun toast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}

private fun timestampName(): String =
    java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(java.util.Date())

private fun formatBytes(bytes: Long): String = when {
    bytes <= 0L -> "0 KB"
    bytes < 1024L * 1024L -> "${bytes / 1024} KB"
    else -> String.format(java.util.Locale.US, "%.1f MB", bytes / 1024.0 / 1024.0)
}

private fun relativeStamp(millis: Long, now: Long): String {
    val minutes = ((now - millis) / 60_000L).coerceAtLeast(0L)
    return when {
        minutes < 1L -> "just now"
        minutes < 60L -> "$minutes min ago"
        minutes < 60L * 24L -> "${minutes / 60L} h ago"
        else -> "${minutes / (60L * 24L)} d ago"
    }
}
