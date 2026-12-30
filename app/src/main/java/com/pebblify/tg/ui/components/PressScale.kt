package com.pebblify.tg.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** A small press-in scale: the thing under the finger gives a little, then springs back. */
@Composable
fun Modifier.pressScale(interaction: MutableInteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) 0.965f else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 650f),
            label = "pressScale",
        )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
