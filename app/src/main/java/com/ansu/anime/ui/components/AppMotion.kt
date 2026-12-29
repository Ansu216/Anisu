package com.ansu.anime.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale

/** The app's animation speed. At zero, Compose animations jump straight to their end and loops stand still. */
object AppMotion : MotionDurationScale {
    var off by mutableStateOf(false)

    /** Android's own "animator duration scale", which still applies while animations are on. */
    var system by mutableStateOf(1f)

    override val scaleFactor: Float get() = if (off) 0f else system
}

/** The navigation bar keeps moving when "Turn off animations" is on; only Android's own scale applies to it. */
object NavMotion : MotionDurationScale {
    override val scaleFactor: Float get() = AppMotion.system
}
