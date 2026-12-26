package com.ansu.anime.ui.components

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** Returns the click handler for a reset button: it asks first and runs [onConfirm] only after "Reset". */
@Composable
fun rememberResetConfirm(title: String, message: String, onConfirm: () -> Unit): () -> Unit {
    var asking by rememberSaveable { mutableStateOf(false) }
    if (asking) {
        GlassAlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { asking = false; onConfirm() }) { Text(tx(R.string.ui_b_208)) }
            },
            dismissButton = { TextButton(onClick = { asking = false }) { Text(tx(R.string.ui_b_5)) } },
        )
    }
    return { asking = true }
}
