package com.noctuasilens.core.design.designsystem

import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.noctuasilens.core.design.NoctuaThemeTokens
import kotlin.math.roundToInt

/**
 * Definition of a single stop in a [NoctuaSpotlightOverlay] interactive tour.
 */
@Immutable
data class NoctuaSpotlightStep(
    val targetId: String,
    val title: String,
    val description: String,
    val cornerRadius: Dp = 14.dp,
    val padding: Dp = 6.dp
)

/**
 * Lightweight state holder tracking measured target bounds and active step index
 * for [NoctuaSpotlightOverlay].
 */
class NoctuaSpotlightController {
    internal val targets = mutableStateMapOf<String, Rect>()

    var activeStepIndex by mutableStateOf<Int?>(null)
        private set

    val isActive: Boolean
        get() = activeStepIndex != null

    fun registerTarget(id: String, rect: Rect) {
        if (rect.width > 0f && rect.height > 0f) {
            targets[id] = rect
        }
    }

    fun targetBounds(id: String): Rect? = targets[id]

    fun start() {
        activeStepIndex = 0
    }

    /**
     * Advances to the next step. Returns `true` when the final step is completed
     * and the overlay closes.
     */
    fun next(totalSteps: Int): Boolean {
        val current = activeStepIndex ?: return false
        if (totalSteps <= 0 || current >= totalSteps - 1) {
            activeStepIndex = null
            return true
        }
        activeStepIndex = current + 1
        return false
    }

    fun previous() {
        val current = activeStepIndex ?: return
        if (current > 0) {
            activeStepIndex = current - 1
        }
    }

    fun dismiss() {
        activeStepIndex = null
    }
}

val LocalNoctuaSpotlightController = staticCompositionLocalOf<NoctuaSpotlightController?> { null }

@Composable
fun rememberNoctuaSpotlightController(): NoctuaSpotlightController =
    remember { NoctuaSpotlightController() }

/**
 * Registers the hosting composable's root bounds under [id] so [NoctuaSpotlightOverlay]
 * can cut a crisp transparent highlight around it.
 */
fun Modifier.noctuaSpotlightTarget(id: String): Modifier = composed {
    val controller = LocalNoctuaSpotlightController.current
    if (controller == null) {
        this
    } else {
        this.onGloballyPositioned { coords ->
            if (coords.isAttached) {
                controller.registerTarget(id, coords.boundsInRoot())
            }
        }
    }
}

/**
 * Reusable interactive spotlight tutorial overlay powered by an offscreen Canvas
 * cutout (`BlendMode.Clear`), smooth spring rect animation, and personality-aware
 * floating tooltip positioned safely above or below the highlighted element.
 */
@Composable
fun NoctuaSpotlightOverlay(
    controller: NoctuaSpotlightController,
    steps: List<NoctuaSpotlightStep>,
    skipLabel: String,
    backLabel: String,
    nextLabel: String,
    finishLabel: String,
    modifier: Modifier = Modifier,
    onStepChanged: (Int) -> Unit = {},
    onSkip: () -> Unit = {},
    onFinish: () -> Unit = {}
) {
    val stepIndex = controller.activeStepIndex ?: return
    if (stepIndex !in steps.indices) return

    val step = steps[stepIndex]
    val isLastStep = stepIndex == steps.lastIndex
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val typography = NoctuaThemeTokens.typography
    val isTactical = NoctuaThemeTokens.personality == NoctuaPersonality.TACTICAL
    val haptics = rememberNoctuaHaptics()
    val animationsEnabled = rememberAnimationsEnabled()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(stepIndex) {
                detectTapGestures { /* Consume taps so underlying UI stays inert during tour */ }
            }
    ) {
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val rootHeightPx = with(density) { maxHeight.toPx() }
        val padPx = with(density) { step.padding.toPx() }
        val cornerPx = with(density) { step.cornerRadius.toPx() }

        val rawBounds = controller.targets[step.targetId]
        val targetRect = if (rawBounds != null) {
            Rect(
                left = (rawBounds.left - padPx).coerceAtLeast(4f),
                top = (rawBounds.top - padPx).coerceAtLeast(4f),
                right = (rawBounds.right + padPx).coerceAtMost(rootWidthPx - 4f),
                bottom = (rawBounds.bottom + padPx).coerceAtMost(rootHeightPx - 4f)
            )
        } else {
            val fallbackW = rootWidthPx * 0.4f
            val fallbackH = rootHeightPx * 0.08f
            Rect(
                left = (rootWidthPx - fallbackW) / 2f,
                top = (rootHeightPx - fallbackH) / 2f,
                right = (rootWidthPx + fallbackW) / 2f,
                bottom = (rootHeightPx + fallbackH) / 2f
            )
        }

        val animatedRect by animateRectAsState(
            targetValue = targetRect,
            animationSpec = if (animationsEnabled) NoctuaMotion.snappySpring() else snap(),
            label = "spotlightCutoutRect"
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.74f))

            if (rawBounds != null) {
                val topLeft = Offset(animatedRect.left, animatedRect.top)
                val rectSize = Size(animatedRect.width, animatedRect.height)
                val radius = CornerRadius(cornerPx, cornerPx)

                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = topLeft,
                    size = rectSize,
                    cornerRadius = radius,
                    blendMode = BlendMode.Clear
                )

                if (isTactical) {
                    drawRoundRect(
                        color = colors.primary.copy(alpha = 0.28f),
                        topLeft = Offset(topLeft.x - 3.dp.toPx(), topLeft.y - 3.dp.toPx()),
                        size = Size(rectSize.width + 6.dp.toPx(), rectSize.height + 6.dp.toPx()),
                        cornerRadius = CornerRadius(cornerPx + 3.dp.toPx(), cornerPx + 3.dp.toPx()),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                drawRoundRect(
                    color = colors.primary,
                    topLeft = topLeft,
                    size = rectSize,
                    cornerRadius = radius,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Smart placement: prefer the side (below vs above) with more vertical room
        val estimatedTooltipPx = with(density) { 210.dp.toPx() }
        val gapPx = with(density) { 16.dp.toPx() }
        val availableBelow = rootHeightPx - animatedRect.bottom
        val availableAbove = animatedRect.top
        val placeBelow = availableBelow >= estimatedTooltipPx || availableBelow >= availableAbove

        val tooltipModifier = if (placeBelow) {
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .offset {
                    val y = (animatedRect.bottom + gapPx)
                        .coerceAtLeast(with(density) { 16.dp.toPx() })
                        .coerceAtMost((rootHeightPx - estimatedTooltipPx).coerceAtLeast(0f))
                    IntOffset(0, y.roundToInt())
                }
        } else {
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .offset {
                    val bottomDistance = (rootHeightPx - animatedRect.top + gapPx)
                        .coerceAtLeast(with(density) { 18.dp.toPx() })
                    val maxOffset = (rootHeightPx - estimatedTooltipPx).coerceAtLeast(0f)
                    IntOffset(0, -bottomDistance.coerceAtMost(maxOffset).roundToInt())
                }
        }

        NoctuaPanel(
            elevated = true,
            modifier = tooltipModifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(shapes.micro)
                            .background(colors.primarySubtle)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${stepIndex + 1} / ${steps.size}",
                            style = typography.tabularMeta.copy(fontWeight = FontWeight.Bold),
                            color = colors.primary
                        )
                    }

                    TextButton(
                        onClick = {
                            haptics.subtlePress()
                            controller.dismiss()
                            onSkip()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = skipLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textMuted
                        )
                    }
                }

                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )

                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (stepIndex > 0) {
                        OutlinedButton(
                            onClick = {
                                haptics.subtlePress()
                                controller.previous()
                                controller.activeStepIndex?.let(onStepChanged)
                            },
                            shape = shapes.control,
                            border = BorderStroke(1.dp, colors.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.noctuaPressScale()
                        ) {
                            Text(
                                text = backLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Button(
                        onClick = {
                            val finished = controller.next(steps.size)
                            if (finished) {
                                haptics.securityConfirm()
                                onFinish()
                            } else {
                                haptics.subtlePress()
                                controller.activeStepIndex?.let(onStepChanged)
                            }
                        },
                        shape = shapes.control,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        modifier = Modifier.noctuaPressScale()
                    ) {
                        Text(
                            text = if (isLastStep) finishLabel else nextLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
