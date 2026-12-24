package com.ansu.anime.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** The usual ripple plus a small bounce, for every `clickable` that uses the theme's indication. */
object BounceIndication : IndicationNodeFactory {
    private val inner = ripple()
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        BounceNode(interactionSource, inner.create(interactionSource))
    override fun hashCode() = 1
    override fun equals(other: Any?) = other === this
}

private class BounceNode(private val source: InteractionSource, rippleNode: DelegatableNode) :
    DelegatingNode(), LayoutModifierNode {
    private val scale = Animatable(1f)

    init {
        delegate(rippleNode)
    }

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { press ->
                when (press) {
                    is PressInteraction.Press -> launch { scale.animateTo(0.95f, tween(90)) }
                    is PressInteraction.Release, is PressInteraction.Cancel -> launch {
                        // A quick tap still dips before it springs back.
                        scale.animateTo(0.95f, tween(60))
                        scale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
                    }
                }
            }
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        // Screen-sized tap areas (scrims, the player) must stay still.
        val small = placeable.height < 320.dp.roundToPx()
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val s = if (small) scale.value else 1f
                scaleX = s
                scaleY = s
            }
        }
    }
}

/** [text] counting up from 0, when it is a whole number with an optional "%"; anything else is returned as is. */
@Composable
fun countUp(text: String): String {
    val match = Regex("(\\d{1,7})(%?)").matchEntire(text) ?: return text
    val (number, suffix) = match.destructured
    val count = remember { Animatable(0f) }
    LaunchedEffect(number) { count.animateTo(number.toFloat(), tween(1100, easing = FastOutSlowInEasing)) }
    return "${count.value.toInt()}$suffix"
}
