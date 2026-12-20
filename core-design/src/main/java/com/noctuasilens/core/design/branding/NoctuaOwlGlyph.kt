package com.noctuasilens.core.design.branding

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Shared Noctua Security brand palette constants for icon/transition Canvas rendering.
 */
internal object NoctuaBrandPalette {
    val ObsidianBg = Color(0xFF0C1116)
    val SquircleSurface = Color(0xFF111822)
    val SquircleBorder = Color(0xFF1E2B3A)
    val White = Color(0xFFF1F5F9)
    val Slate = Color(0xFFCBD5E1)
    val Emerald = Color(0xFF10B981)
    val EmeraldBright = Color(0xFF34D399)
    val EmeraldGlow = Color(0xFF6EE7B7)
    val EmeraldMid = Color(0xFF14C990)
    val EmeraldDark = Color(0xFF065F46)
    val EmeraldDeep = Color(0xFF064E3B)
    val EmeraldOutline = Color(0xFF15803D)
    val CyanAccent = Color(0xFF38BDF8)
    val DarkInk = Color(0xFF0B131C)
}

/**
 * Draws a normalized `108×108` coordinate space scaled cleanly to fit the DrawScope canvas.
 */
internal inline fun DrawScope.withNoctuaViewport(
    crossinline block: (scale: Float) -> Unit
) {
    val minSide = minOf(size.width, size.height)
    val s = minSide / 108f
    val tx = (size.width - 108f * s) / 2f
    val ty = (size.height - 108f * s) / 2f
    withTransform({
        translate(left = tx, top = ty)
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
    }) {
        block(s)
    }
}

/**
 * Shared helper drawing the signature Noctua Security Owl emblem in a `108×108` viewport.
 * Individual morph drawers modulate alpha, eye closing, beak pulse, wing spread, and eye zoom.
 */
internal fun DrawScope.drawNoctuaOwlEmblem(
    shieldAlpha: Float = 1f,
    browsAlpha: Float = 1f,
    eyesAlpha: Float = 1f,
    eyeCloseProgress: Float = 0f,
    beakPulse: Float = 0f,
    wingsSpread: Float = 0f,
    emeraldGlow: Float = 0f,
    zoomOnEye: Float = 0f,
    yOffset: Float = 0f,
    overallScale: Float = 1f,
    overallAlpha: Float = 1f
) {
    val a = overallAlpha.coerceIn(0f, 1f)
    if (a <= 0.005f) return

    val eyePivot = Offset(45f, 49.8f)
    val zoomScale = NoctuaTransitionTimeline.lerp(1f, 3.2f, zoomOnEye)
    val cx = NoctuaTransitionTimeline.lerp(54f, eyePivot.x, zoomOnEye)
    val cy = NoctuaTransitionTimeline.lerp(54f, eyePivot.y, zoomOnEye)

    withTransform({
        translate(left = 54f - cx * zoomScale, top = 54f - cy * zoomScale + yOffset)
        scale(scaleX = zoomScale, scaleY = zoomScale, pivot = Offset.Zero)
        scale(scaleX = overallScale, scaleY = overallScale, pivot = Offset(54f, 54f))
    }) {
        // Soft radial emerald aura behind the owl
        if (emeraldGlow > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NoctuaBrandPalette.Emerald.copy(alpha = (0.34f * emeraldGlow * a).coerceIn(0f, 1f)),
                        NoctuaBrandPalette.EmeraldDark.copy(alpha = (0.14f * emeraldGlow * a).coerceIn(0f, 1f)),
                        Color.Transparent
                    ),
                    center = Offset(54f, 50f),
                    radius = 44f
                ),
                radius = 44f,
                center = Offset(54f, 50f)
            )
        }

        // Optional spreading wing feathers behind the shield (used by Centinela & Vuelo)
        if (wingsSpread > 0.01f) {
            val w = wingsSpread.coerceIn(0f, 1f)
            val wAlpha = (w * a).coerceIn(0f, 1f)
            val dx = 18f * w
            val lift = 8f * w
            // Left outer & inner feather blades
            val leftOuter = Path().apply {
                moveTo(35f, 48f)
                lineTo(35f - dx, 36f - lift)
                lineTo(32f - dx * 0.72f, 44f - lift * 0.45f)
                lineTo(34f, 53f)
                close()
            }
            val rightOuter = Path().apply {
                moveTo(73f, 48f)
                lineTo(73f + dx, 36f - lift)
                lineTo(76f + dx * 0.72f, 44f - lift * 0.45f)
                lineTo(74f, 53f)
                close()
            }
            drawPath(leftOuter, NoctuaBrandPalette.Emerald.copy(alpha = 0.85f * wAlpha))
            drawPath(rightOuter, NoctuaBrandPalette.Emerald.copy(alpha = 0.85f * wAlpha))

            val leftLower = Path().apply {
                moveTo(35f, 53f)
                lineTo(34f - dx * 0.85f, 50f - lift * 0.2f)
                lineTo(33f - dx * 0.5f, 58f)
                lineTo(38f, 61f)
                close()
            }
            val rightLower = Path().apply {
                moveTo(73f, 53f)
                lineTo(74f + dx * 0.85f, 50f - lift * 0.2f)
                lineTo(75f + dx * 0.5f, 58f)
                lineTo(70f, 61f)
                close()
            }
            drawPath(leftLower, NoctuaBrandPalette.EmeraldBright.copy(alpha = 0.72f * wAlpha))
            drawPath(rightLower, NoctuaBrandPalette.EmeraldBright.copy(alpha = 0.72f * wAlpha))
        }

        // Exterior shield silhouette
        val sAlpha = (shieldAlpha * a).coerceIn(0f, 1f)
        if (sAlpha > 0.01f) {
            val shieldPath = Path().apply {
                moveTo(54f, 23f)
                lineTo(76f, 30f)
                lineTo(76f, 52f)
                cubicTo(76f, 66.5f, 66.2f, 78.5f, 54f, 84f)
                cubicTo(41.8f, 78.5f, 32f, 66.5f, 32f, 52f)
                lineTo(32f, 30f)
                close()
            }
            drawPath(
                path = shieldPath,
                color = NoctuaBrandPalette.SquircleSurface.copy(alpha = 0.9f * sAlpha)
            )
            drawPath(
                path = shieldPath,
                color = NoctuaBrandPalette.Emerald.copy(alpha = sAlpha),
                style = Stroke(width = 3.2f, join = StrokeJoin.Round, cap = StrokeCap.Round)
            )
            // Subtle folded wings inside shield
            val wingInner = Path().apply {
                moveTo(35f, 54f)
                quadraticBezierTo(42.5f, 65.5f, 54f, 75f)
                moveTo(73f, 54f)
                quadraticBezierTo(65.5f, 65.5f, 54f, 75f)
            }
            drawPath(
                path = wingInner,
                color = NoctuaBrandPalette.Slate.copy(alpha = 0.65f * sAlpha),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
        }

        // Owl angular brows
        val bAlpha = (browsAlpha * a).coerceIn(0f, 1f)
        if (bAlpha > 0.01f) {
            val browsPath = Path().apply {
                moveTo(37f, 38f)
                lineTo(48f, 43f)
                lineTo(54f, 40f)
                lineTo(60f, 43f)
                lineTo(71f, 38f)
            }
            drawPath(
                path = browsPath,
                color = NoctuaBrandPalette.White.copy(alpha = bAlpha),
                style = Stroke(width = 2.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Owl eyes (supports smooth eyelid closing for Susurro)
        val eAlpha = (eyesAlpha * a).coerceIn(0f, 1f)
        if (eAlpha > 0.01f) {
            val close = eyeCloseProgress.coerceIn(0f, 1f)
            val openScaleY = (1f - close * 0.92f).coerceAtLeast(0.08f)
            listOf(45f, 63f).forEach { ex ->
                withTransform({
                    scale(scaleX = 1f, scaleY = openScaleY, pivot = Offset(ex, 49.8f))
                }) {
                    drawCircle(
                        color = NoctuaBrandPalette.EmeraldBright.copy(alpha = eAlpha),
                        radius = 4.9f,
                        center = Offset(ex, 49.8f),
                        style = Stroke(width = 2.4f)
                    )
                    drawCircle(
                        color = NoctuaBrandPalette.White.copy(alpha = eAlpha * (1f - close * 0.7f)),
                        radius = 1.9f,
                        center = Offset(ex, 49.8f)
                    )
                }
            }
        }

        // Owl diamond beak (supports rhythmic pulse for Eco)
        val beakScale = 1f + 0.45f * beakPulse.coerceIn(0f, 1f)
        val beakAlpha = (maxOf(browsAlpha, eyesAlpha, shieldAlpha) * a).coerceIn(0f, 1f)
        if (beakAlpha > 0.01f) {
            val beakColor = if (beakPulse > 0.05f) {
                NoctuaBrandPalette.EmeraldGlow.copy(alpha = beakAlpha)
            } else {
                NoctuaBrandPalette.White.copy(alpha = beakAlpha)
            }
            withTransform({
                scale(scaleX = beakScale, scaleY = beakScale, pivot = Offset(54f, 57.5f))
            }) {
                val beak = Path().apply {
                    moveTo(54f, 53f)
                    lineTo(50.6f, 57.5f)
                    lineTo(54f, 62f)
                    lineTo(57.4f, 57.5f)
                    close()
                }
                drawPath(beak, color = beakColor)
            }
        }
    }
}
