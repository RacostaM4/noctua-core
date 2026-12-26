package com.noctuasilens.core.design.designsystem

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Restrained spring physics for interactive UI across the Noctua Security ecosystem.
 * Avoids linear easing and excessive bounce while respecting system reduced-motion settings.
 */
object NoctuaMotion {

    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> pressSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> gentleSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessLow
    )

    fun areAnimationsEnabled(context: Context): Boolean {
        return runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }
}

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) { NoctuaMotion.areAnimationsEnabled(context) }
}

/**
 * Draws a crisp, solid hard-offset comic shadow behind a composable with zero blur
 * and zero elevation cost. Returns `this` unchanged when both offsets are `0.dp`.
 */
fun Modifier.noctuaHardShadow(
    offsetX: Dp,
    offsetY: Dp,
    cornerRadius: Dp,
    color: Color
): Modifier {
    if (offsetX <= 0.dp && offsetY <= 0.dp) return this
    return this.drawBehind {
        val radiusPx = cornerRadius.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
            size = size,
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
    }
}

/**
 * GPU-composited press microinteraction using [graphicsLayer] (zero relayout/jank).
 * In [NoctuaPersonality.CLASSIC], scales cleanly to [pressedScale].
 * In [NoctuaPersonality.MANGA], shifts slightly toward the hard-offset shadow for a
 * physical inked-panel press sensation alongside a restrained scale.
 * Automatically becomes a no-op when [enabled] is false or system animations are disabled.
 */
fun Modifier.noctuaPressScale(
    pressedScale: Float = 0.95f,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null
): Modifier = composed {
    val animationsEnabled = rememberAnimationsEnabled()
    if (!enabled || !animationsEnabled) {
        return@composed this
    }

    val isManga = LocalNoctuaPersonality.current == NoctuaPersonality.MANGA
    var localPressed by remember { mutableStateOf(false) }

    val activePressed = if (interactionSource != null) {
        val collected by interactionSource.collectIsPressedAsState()
        collected
    } else {
        localPressed
    }

    val targetScale = if (activePressed) {
        if (isManga) maxOf(pressedScale, 0.98f) else pressedScale
    } else {
        1f
    }

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (animationsEnabled) NoctuaMotion.pressSpring() else snap(),
        label = "noctuaPressScale"
    )

    val pressOffset by animateDpAsState(
        targetValue = if (isManga && activePressed) 1.5.dp else 0.dp,
        animationSpec = if (animationsEnabled) NoctuaMotion.pressSpring() else snap(),
        label = "noctuaMangaPressOffset"
    )

    val pointerModifier = if (interactionSource == null) {
        Modifier.pointerInput(enabled) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                localPressed = true
                waitForUpOrCancellation()
                localPressed = false
            }
        }
    } else {
        Modifier
    }

    this
        .then(pointerModifier)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            val shiftPx = pressOffset.toPx()
            translationX = shiftPx
            translationY = shiftPx
        }
}
