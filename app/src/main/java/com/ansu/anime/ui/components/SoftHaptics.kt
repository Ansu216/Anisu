package com.ansu.anime.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Drives the vibrator directly with a light tick, so it is soft and does not depend on the phone's
 * "touch feedback" switch the way the standard view haptics do.
 */
private class SoftHaptics(context: Context) : HapticFeedback {
    @Suppress("DEPRECATION")
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        val device = vibrator?.takeIf { it.hasVibrator() } ?: return
        // Scrolling through chips is lighter than a press-and-hold or a swipe threshold.
        val strength = if (hapticFeedbackType == HapticFeedbackType.TextHandleMove) 0.3f else 0.5f
        val tick = VibrationEffect.Composition.PRIMITIVE_TICK
        val effect = when {
            Build.VERSION.SDK_INT >= 30 && device.areAllPrimitivesSupported(tick) ->
                VibrationEffect.startComposition().addPrimitive(tick, strength).compose()
            Build.VERSION.SDK_INT >= 29 -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            else -> VibrationEffect.createOneShot(10L, (strength * 120).toInt())
        }
        device.vibrate(effect)
    }
}

@Composable
fun ProvideSoftHaptics(content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    val haptics = remember(context) { SoftHaptics(context) }
    CompositionLocalProvider(LocalHapticFeedback provides haptics, content = content)
}

/** The soft haptics, usable anywhere, including sheets and dialogs that open in their own window. */
@Composable
fun rememberSoftHaptics(): HapticFeedback {
    val context = LocalContext.current.applicationContext
    return remember(context) { SoftHaptics(context) }
}
