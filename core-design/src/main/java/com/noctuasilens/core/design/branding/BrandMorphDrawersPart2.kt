package com.noctuasilens.core.design.branding

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Apps 5..8 morph drawers: VIGILIA, ECO, SUSURRO, VUELO.
 * Uses strictly `quadraticBezierTo` (compatible with Compose UI 1.6.x / BOM 2024.06.00).
 */

internal fun DrawScope.drawVigiliaMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.28f))
    val riseT = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.26f, 0.62f))
    val owlFade = 1f - NoctuaTransitionTimeline.segment(progress, 0.34f, 0.60f)

    drawNoctuaOwlEmblem(
        emeraldGlow = act1 * 0.85f,
        yOffset = -18f * riseT,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 0.68f, riseT),
        overallAlpha = act1 * owlFade
    )

    // Glowing emerald crescent moon floats at the upper horizon
    val moonT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.36f, 0.72f))
    if (moonT > 0.01f) {
        val moonCenter = Offset(54f, NoctuaTransitionTimeline.lerp(42f, 26f, NoctuaTransitionTimeline.segment(progress, 0.45f, 0.82f)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoctuaBrandPalette.Emerald.copy(alpha = 0.36f * moonT), Color.Transparent),
                center = moonCenter,
                radius = 22f
            ),
            radius = 22f,
            center = moonCenter
        )
        drawCircle(NoctuaBrandPalette.EmeraldBright.copy(alpha = moonT), radius = 9.5f, center = moonCenter)
        drawCircle(NoctuaBrandPalette.SquircleSurface.copy(alpha = moonT), radius = 8.1f, center = Offset(moonCenter.x + 4.0f, moonCenter.y - 2.3f))
    }

    // Minimalist white calendar outline & dots grid
    val calT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.48f, 0.90f))
    if (calT > 0.01f) {
        val calY = NoctuaTransitionTimeline.lerp(46f, 38f, calT)
        drawRoundRect(
            color = NoctuaBrandPalette.White.copy(alpha = calT),
            topLeft = Offset(27f, calY),
            size = Size(54f, 44f),
            cornerRadius = CornerRadius(7f, 7f),
            style = Stroke(width = 3.0f)
        )
        // Top divider bar
        drawLine(
            color = NoctuaBrandPalette.White.copy(alpha = calT),
            start = Offset(27f, calY + 13f),
            end = Offset(81f, calY + 13f),
            strokeWidth = 2.4f
        )
        // Binding rings
        drawRoundRect(NoctuaBrandPalette.Emerald.copy(alpha = calT), Offset(39f, calY - 5f), Size(4.5f, 10f), CornerRadius(2.2f, 2.2f))
        drawRoundRect(NoctuaBrandPalette.Emerald.copy(alpha = calT), Offset(64.5f, calY - 5f), Size(4.5f, 10f), CornerRadius(2.2f, 2.2f))

        // Day dots grid (highlighted night emerald dot)
        val dotReveal = NoctuaTransitionTimeline.segment(progress, 0.66f, 0.98f)
        val cols = listOf(38f, 48.5f, 59.5f, 70f)
        val rows = listOf(calY + 22f, calY + 32f)
        rows.forEachIndexed { r, ry ->
            cols.forEachIndexed { c, cx ->
                val idx = r * 4 + c
                val alpha = NoctuaTransitionTimeline.segment(dotReveal, idx * 0.08f, idx * 0.08f + 0.35f) * calT
                if (alpha > 0.01f) {
                    val isHighlight = (r == 1 && c == 2)
                    drawCircle(
                        color = if (isHighlight) NoctuaBrandPalette.EmeraldBright.copy(alpha = alpha) else NoctuaBrandPalette.Slate.copy(alpha = 0.85f * alpha),
                        radius = if (isHighlight) 3.4f else 2.5f,
                        center = Offset(cx, ry)
                    )
                }
            }
        }
    }
}

internal fun DrawScope.drawEcoMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.28f))
    val beakPulse = kotlin.math.sin(NoctuaTransitionTimeline.segment(progress, 0.22f, 0.62f) * Math.PI * 2.0).toFloat().coerceAtLeast(0f)
    val owlFade = 1f - NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.42f, 0.68f))

    drawNoctuaOwlEmblem(
        beakPulse = beakPulse,
        emeraldGlow = act1 * 0.7f + beakPulse * 0.3f,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 1.0f, act1),
        overallAlpha = act1 * owlFade
    )

    // 3 concentric emerald soundwave arcs radiating upward-right from beak / handset
    val waveCenter = Offset(55f, 52f)
    listOf(0.32f, 0.44f, 0.56f).forEachIndexed { index, start ->
        val wt = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, start, start + 0.36f))
        if (wt > 0.01f) {
            val radius = (14f + index * 9f) * NoctuaTransitionTimeline.lerp(0.65f, 1.0f, wt)
            val color = when (index) {
                0 -> NoctuaBrandPalette.EmeraldGlow
                1 -> NoctuaBrandPalette.EmeraldBright
                else -> NoctuaBrandPalette.Emerald
            }
            drawArc(
                color = color.copy(alpha = wt * (1f - index * 0.14f)),
                startAngle = -88f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = Offset(waveCenter.x - radius, waveCenter.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        }
    }

    // Crisp minimalist white handset silhouette settles into Eco icon
    val phoneT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.48f, 0.88f))
    if (phoneT > 0.01f) {
        withTransform({
            translate(left = NoctuaTransitionTimeline.lerp(-6f, 0f, phoneT), top = NoctuaTransitionTimeline.lerp(8f, 0f, phoneT))
            rotate(degrees = NoctuaTransitionTimeline.lerp(-14f, 0f, phoneT), pivot = Offset(48f, 58f))
        }) {
            val handset = Path().apply {
                moveTo(31f, 39f)
                quadraticBezierTo(28f, 34f, 34f, 32f)
                lineTo(41f, 31f)
                quadraticBezierTo(44f, 31f, 45f, 35f)
                lineTo(46f, 43f)
                quadraticBezierTo(46f, 46f, 43f, 48f)
                lineTo(40f, 50f)
                quadraticBezierTo(44f, 60f, 55f, 65f)
                lineTo(58f, 62f)
                quadraticBezierTo(61f, 59f, 65f, 60f)
                lineTo(72f, 62f)
                quadraticBezierTo(76f, 64f, 75f, 68f)
                lineTo(73f, 74f)
                quadraticBezierTo(71f, 79f, 64f, 78f)
                cubicTo(45f, 76f, 29f, 59f, 31f, 39f)
                close()
            }
            drawPath(handset, NoctuaBrandPalette.SquircleSurface.copy(alpha = 0.88f * phoneT))
            drawPath(
                handset,
                NoctuaBrandPalette.White.copy(alpha = phoneT),
                style = Stroke(width = 3.0f, join = StrokeJoin.Round, cap = StrokeCap.Round)
            )
        }
    }
}

internal fun DrawScope.drawSusurroMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.28f))
    val closeT = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.24f, 0.56f))
    val owlFade = 1f - NoctuaTransitionTimeline.segment(progress, 0.38f, 0.64f)

    drawNoctuaOwlEmblem(
        eyeCloseProgress = closeT,
        emeraldGlow = act1 * 0.8f,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 1.0f, act1),
        overallAlpha = act1 * owlFade
    )

    // Interlocking chat bubbles gliding apart from the owl's eyes
    val bubbleT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.42f, 0.90f))
    if (bubbleT > 0.01f) {
        val leftX = NoctuaTransitionTimeline.lerp(45f, 40f, bubbleT)
        val leftY = NoctuaTransitionTimeline.lerp(49.8f, 47f, bubbleT)
        val rightX = NoctuaTransitionTimeline.lerp(63f, 66f, bubbleT)
        val rightY = NoctuaTransitionTimeline.lerp(49.8f, 61f, bubbleT)

        // Back/right emerald whisper bubble
        val bubbleRight = Path().apply {
            moveTo(rightX - 18f, rightY - 11f)
            lineTo(rightX + 12f, rightY - 11f)
            quadraticBezierTo(rightX + 18f, rightY - 11f, rightX + 18f, rightY - 5f)
            lineTo(rightX + 18f, rightY + 7f)
            quadraticBezierTo(rightX + 18f, rightY + 13f, rightX + 12f, rightY + 13f)
            lineTo(rightX + 9f, rightY + 13f)
            lineTo(rightX + 14f, rightY + 21f)
            lineTo(rightX + 1f, rightY + 13f)
            lineTo(rightX - 12f, rightY + 13f)
            quadraticBezierTo(rightX - 18f, rightY + 13f, rightX - 18f, rightY + 7f)
            lineTo(rightX - 18f, rightY - 5f)
            quadraticBezierTo(rightX - 18f, rightY - 11f, rightX - 12f, rightY - 11f)
            close()
        }
        drawPath(bubbleRight, NoctuaBrandPalette.EmeraldDark.copy(alpha = bubbleT))
        drawPath(bubbleRight, NoctuaBrandPalette.EmeraldBright.copy(alpha = bubbleT), style = Stroke(width = 2.6f, join = StrokeJoin.Round))

        // Front/left white whisper bubble
        val bubbleLeft = Path().apply {
            moveTo(leftX - 12f, leftY - 14f)
            lineTo(leftX + 13f, leftY - 14f)
            quadraticBezierTo(leftX + 19f, leftY - 14f, leftX + 19f, leftY - 8f)
            lineTo(leftX + 19f, leftY + 5f)
            quadraticBezierTo(leftX + 19f, leftY + 11f, leftX + 13f, leftY + 11f)
            lineTo(leftX - 1f, leftY + 11f)
            lineTo(leftX - 12f, leftY + 19f)
            lineTo(leftX - 8f, leftY + 11f)
            lineTo(leftX - 12f, leftY + 11f)
            quadraticBezierTo(leftX - 18f, leftY + 11f, leftX - 18f, leftY + 5f)
            lineTo(leftX - 18f, leftY - 8f)
            quadraticBezierTo(leftX - 18f, leftY - 14f, leftX - 12f, leftY - 14f)
            close()
        }
        drawPath(bubbleLeft, NoctuaBrandPalette.SquircleSurface.copy(alpha = 0.96f * bubbleT))
        drawPath(bubbleLeft, NoctuaBrandPalette.White.copy(alpha = bubbleT), style = Stroke(width = 2.8f, join = StrokeJoin.Round))

        // Subtle owl-eye whisper dots inside left bubble
        val dotsAlpha = NoctuaTransitionTimeline.segment(progress, 0.70f, 0.96f)
        if (dotsAlpha > 0.01f) {
            drawCircle(NoctuaBrandPalette.EmeraldBright.copy(alpha = dotsAlpha), radius = 2.5f, center = Offset(leftX - 4f, leftY - 1.5f))
            drawCircle(NoctuaBrandPalette.EmeraldBright.copy(alpha = dotsAlpha), radius = 2.5f, center = Offset(leftX + 5f, leftY - 1.5f))
        }
    }
}

internal fun DrawScope.drawVueloMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.28f))
    val spreadT = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.24f, 0.72f))
    val owlFade = 1f - NoctuaTransitionTimeline.segment(progress, 0.36f, 0.64f)

    drawNoctuaOwlEmblem(
        wingsSpread = spreadT,
        emeraldGlow = act1 * 0.85f,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 1.0f, act1),
        overallAlpha = act1 * owlFade
    )

    // Layered aerodynamic VPN shield wings + central emerald hex core
    val wingT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.38f, 0.88f))
    if (wingT > 0.01f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoctuaBrandPalette.Emerald.copy(alpha = 0.34f * wingT), Color.Transparent),
                center = Offset(54f, 52f),
                radius = 38f
            ),
            radius = 38f,
            center = Offset(54f, 52f)
        )

        val sx = NoctuaTransitionTimeline.lerp(0.30f, 1f, wingT)
        withTransform({
            scale(scaleX = sx, scaleY = 1f, pivot = Offset(54f, 52f))
        }) {
            // Left layered aerodynamic feathers
            drawPath(Path().apply { moveTo(46f, 44f); lineTo(18f, 30f); lineTo(24f, 41f); lineTo(46f, 49f); close() }, NoctuaBrandPalette.White.copy(alpha = wingT))
            drawPath(Path().apply { moveTo(46f, 50f); lineTo(21f, 44f); lineTo(27f, 53f); lineTo(46f, 55f); close() }, NoctuaBrandPalette.Emerald.copy(alpha = wingT))
            drawPath(Path().apply { moveTo(46f, 56f); lineTo(27f, 57f); lineTo(34f, 65f); lineTo(47f, 62f); close() }, NoctuaBrandPalette.EmeraldBright.copy(alpha = wingT))
            drawPath(Path().apply { moveTo(48f, 63f); lineTo(37f, 68f); lineTo(45f, 75f); lineTo(50f, 69f); close() }, NoctuaBrandPalette.White.copy(alpha = 0.9f * wingT))

            // Right layered aerodynamic feathers
            drawPath(Path().apply { moveTo(62f, 44f); lineTo(90f, 30f); lineTo(84f, 41f); lineTo(62f, 49f); close() }, NoctuaBrandPalette.White.copy(alpha = wingT))
            drawPath(Path().apply { moveTo(62f, 50f); lineTo(87f, 44f); lineTo(81f, 53f); lineTo(62f, 55f); close() }, NoctuaBrandPalette.Emerald.copy(alpha = wingT))
            drawPath(Path().apply { moveTo(62f, 56f); lineTo(81f, 57f); lineTo(74f, 65f); lineTo(61f, 62f); close() }, NoctuaBrandPalette.EmeraldBright.copy(alpha = wingT))
            drawPath(Path().apply { moveTo(60f, 63f); lineTo(71f, 68f); lineTo(63f, 75f); lineTo(58f, 69f); close() }, NoctuaBrandPalette.White.copy(alpha = 0.9f * wingT))
        }

        // Central hexagonal emerald privacy core
        val hexOuter = Path().apply {
            moveTo(54f, 36f); lineTo(64f, 42f); lineTo(64f, 56f)
            lineTo(54f, 66f); lineTo(44f, 56f); lineTo(44f, 42f); close()
        }
        val hexCore = Path().apply {
            moveTo(54f, 42f); lineTo(59.5f, 45.5f); lineTo(59.5f, 53f)
            lineTo(54f, 59f); lineTo(48.5f, 53f); lineTo(48.5f, 45.5f); close()
        }
        drawPath(hexOuter, NoctuaBrandPalette.EmeraldDark.copy(alpha = wingT))
        drawPath(hexOuter, NoctuaBrandPalette.White.copy(alpha = wingT), style = Stroke(width = 2.4f, join = StrokeJoin.Round))
        drawPath(hexCore, NoctuaBrandPalette.EmeraldBright.copy(alpha = wingT))
    }
}

/**
 * App 9 morph drawer: CIFRA (precision private calculator).
 * Owl eyes align into a geometric 2x2 emerald mathematical grid inside a clean frame.
 */
internal fun DrawScope.drawCifraMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.28f))
    val settleT = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.26f, 0.62f))
    val owlFade = 1f - NoctuaTransitionTimeline.segment(progress, 0.34f, 0.60f)

    drawNoctuaOwlEmblem(
        emeraldGlow = act1 * 0.85f,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 0.78f, settleT),
        overallAlpha = act1 * owlFade
    )

    val frameT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.38f, 0.82f))
    if (frameT > 0.01f) {
        val frameTop = NoctuaTransitionTimeline.lerp(30f, 22f, frameT)
        val frameSizeW = NoctuaTransitionTimeline.lerp(46f, 52f, frameT)
        val frameSizeH = NoctuaTransitionTimeline.lerp(48f, 64f, frameT)
        val frameLeft = 54f - frameSizeW / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoctuaBrandPalette.Emerald.copy(alpha = 0.26f * frameT), Color.Transparent),
                center = Offset(54f, 54f),
                radius = 38f
            ),
            radius = 38f,
            center = Offset(54f, 54f)
        )

        // Outer Obsidian frame with crisp White border
        drawRoundRect(
            color = NoctuaBrandPalette.SquircleSurface.copy(alpha = 0.94f * frameT),
            topLeft = Offset(frameLeft, frameTop),
            size = Size(frameSizeW, frameSizeH),
            cornerRadius = CornerRadius(9f, 9f)
        )
        drawRoundRect(
            color = NoctuaBrandPalette.White.copy(alpha = frameT),
            topLeft = Offset(frameLeft, frameTop),
            size = Size(frameSizeW, frameSizeH),
            cornerRadius = CornerRadius(9f, 9f),
            style = Stroke(width = 2.8f)
        )

        // Tabular display bar at top of calculator
        val displayT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.56f, 0.94f))
        if (displayT > 0.01f) {
            drawRoundRect(
                color = NoctuaBrandPalette.EmeraldDark.copy(alpha = 0.65f * displayT),
                topLeft = Offset(frameLeft + 7f, frameTop + 8f),
                size = Size(frameSizeW - 14f, 12f),
                cornerRadius = CornerRadius(3.5f, 3.5f)
            )
            // Right-aligned tabular result indicator bar
            val barW = 14f * displayT
            drawLine(
                color = NoctuaBrandPalette.EmeraldGlow.copy(alpha = displayT),
                start = Offset(frameLeft + frameSizeW - 11f - barW, frameTop + 14f),
                end = Offset(frameLeft + frameSizeW - 11f, frameTop + 14f),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
        }

        // 2x2 mathematical keypad grid
        val gridT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.48f, 0.92f))
        if (gridT > 0.01f) {
            val cellSize = 15.5f
            val gap = 6.5f
            val startX = 54f - cellSize - gap / 2f
            val startY = frameTop + 26f
            val strokeOp = Stroke(width = 2.4f, cap = StrokeCap.Round)

            // Top-left cell: +
            val tl = Offset(startX, startY)
            drawRoundRect(NoctuaBrandPalette.SquircleBorder.copy(alpha = gridT), tl, Size(cellSize, cellSize), CornerRadius(3.5f, 3.5f))
            drawLine(NoctuaBrandPalette.White.copy(alpha = gridT), Offset(tl.x + 4.2f, tl.y + cellSize / 2f), Offset(tl.x + cellSize - 4.2f, tl.y + cellSize / 2f), strokeOp.width, StrokeCap.Round)
            drawLine(NoctuaBrandPalette.White.copy(alpha = gridT), Offset(tl.x + cellSize / 2f, tl.y + 4.2f), Offset(tl.x + cellSize / 2f, tl.y + cellSize - 4.2f), strokeOp.width, StrokeCap.Round)

            // Top-right cell: −
            val tr = Offset(startX + cellSize + gap, startY)
            drawRoundRect(NoctuaBrandPalette.SquircleBorder.copy(alpha = gridT), tr, Size(cellSize, cellSize), CornerRadius(3.5f, 3.5f))
            drawLine(NoctuaBrandPalette.White.copy(alpha = gridT), Offset(tr.x + 4.2f, tr.y + cellSize / 2f), Offset(tr.x + cellSize - 4.2f, tr.y + cellSize / 2f), strokeOp.width, StrokeCap.Round)

            // Bottom-left cell: ×
            val bl = Offset(startX, startY + cellSize + gap)
            drawRoundRect(NoctuaBrandPalette.SquircleBorder.copy(alpha = gridT), bl, Size(cellSize, cellSize), CornerRadius(3.5f, 3.5f))
            drawLine(NoctuaBrandPalette.White.copy(alpha = gridT), Offset(bl.x + 4.6f, bl.y + 4.6f), Offset(bl.x + cellSize - 4.6f, bl.y + cellSize - 4.6f), strokeOp.width, StrokeCap.Round)
            drawLine(NoctuaBrandPalette.White.copy(alpha = gridT), Offset(bl.x + cellSize - 4.6f, bl.y + 4.6f), Offset(bl.x + 4.6f, bl.y + cellSize - 4.6f), strokeOp.width, StrokeCap.Round)

            // Bottom-right cell: glowing emerald =
            val br = Offset(startX + cellSize + gap, startY + cellSize + gap)
            drawRoundRect(NoctuaBrandPalette.Emerald.copy(alpha = gridT), br, Size(cellSize, cellSize), CornerRadius(3.5f, 3.5f))
            drawLine(NoctuaBrandPalette.DarkInk.copy(alpha = gridT), Offset(br.x + 4.2f, br.y + 5.6f), Offset(br.x + cellSize - 4.2f, br.y + 5.6f), strokeOp.width, StrokeCap.Round)
            drawLine(NoctuaBrandPalette.DarkInk.copy(alpha = gridT), Offset(br.x + 4.2f, br.y + cellSize - 5.6f), Offset(br.x + cellSize - 4.2f, br.y + cellSize - 5.6f), strokeOp.width, StrokeCap.Round)
        }
    }
}
