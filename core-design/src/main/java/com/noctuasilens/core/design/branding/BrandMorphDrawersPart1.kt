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
 * Apps 1..4 morph drawers: CENTINELA, PLUMA, IRIS, FOLIO.
 * Uses strictly `quadraticBezierTo` (compatible with Compose UI 1.6.x / BOM 2024.06.00).
 */

internal fun DrawScope.drawCentinelaMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.30f))
    val act2 = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.28f, 0.72f))
    val act3 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.68f, 1.00f))

    // Act 1 -> Act 2: Owl opens wings and morphs out
    val owlAlpha = act1 * (1f - NoctuaTransitionTimeline.segment(progress, 0.38f, 0.68f))
    drawNoctuaOwlEmblem(
        wingsSpread = act2,
        emeraldGlow = act1 * 0.9f + act3 * 0.3f,
        yOffset = -6f * act2,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 1.04f, act1),
        overallAlpha = owlAlpha
    )

    // Act 2 -> Act 3: Winged emerald lighthouse tower rises and glows
    val towerAlpha = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.38f, 0.74f))
    if (towerAlpha > 0.01f) {
        val wingExpand = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.44f, 0.88f))
        val riseY = NoctuaTransitionTimeline.lerp(10f, 0f, towerAlpha)

        withTransform({
            translate(left = 0f, top = riseY)
        }) {
            // Radial emerald beacon glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NoctuaBrandPalette.Emerald.copy(alpha = 0.38f * towerAlpha * (0.6f + 0.4f * act3)),
                        Color.Transparent
                    ),
                    center = Offset(54f, 41f),
                    radius = 34f
                ),
                radius = 34f,
                center = Offset(54f, 41f)
            )

            // Winged light beams (left & right)
            withTransform({
                scale(scaleX = NoctuaTransitionTimeline.lerp(0.25f, 1f, wingExpand), scaleY = 1f, pivot = Offset(46f, 41f))
            }) {
                drawPath(Path().apply { moveTo(45.5f, 35.5f); lineTo(24.5f, 27f); lineTo(27.8f, 33.2f); lineTo(45.5f, 38.2f); close() }, NoctuaBrandPalette.Emerald.copy(alpha = towerAlpha))
                drawPath(Path().apply { moveTo(45.5f, 38.6f); lineTo(23.5f, 34f); lineTo(27.6f, 39.5f); lineTo(45.5f, 41.6f); close() }, NoctuaBrandPalette.EmeraldMid.copy(alpha = towerAlpha))
                drawPath(Path().apply { moveTo(45.5f, 42f); lineTo(27f, 41f); lineTo(31.2f, 45.8f); lineTo(45.5f, 44.4f); close() }, NoctuaBrandPalette.EmeraldBright.copy(alpha = towerAlpha))
                drawPath(Path().apply { moveTo(45.5f, 44.8f); lineTo(32.2f, 47.2f); lineTo(36.6f, 50.5f); lineTo(45.5f, 46.8f); close() }, NoctuaBrandPalette.EmeraldDark.copy(alpha = towerAlpha))
            }
            withTransform({
                scale(scaleX = NoctuaTransitionTimeline.lerp(0.25f, 1f, wingExpand), scaleY = 1f, pivot = Offset(62f, 41f))
            }) {
                drawPath(Path().apply { moveTo(62.5f, 35.5f); lineTo(83.5f, 27f); lineTo(80.2f, 33.2f); lineTo(62.5f, 38.2f); close() }, NoctuaBrandPalette.Emerald.copy(alpha = towerAlpha))
                drawPath(Path().apply { moveTo(62.5f, 38.6f); lineTo(84.5f, 34f); lineTo(80.4f, 39.5f); lineTo(62.5f, 41.6f); close() }, NoctuaBrandPalette.EmeraldMid.copy(alpha = towerAlpha))
                drawPath(Path().apply { moveTo(62.5f, 42f); lineTo(81f, 41f); lineTo(76.8f, 45.8f); lineTo(62.5f, 44.4f); close() }, NoctuaBrandPalette.EmeraldBright.copy(alpha = towerAlpha))
                drawPath(Path().apply { moveTo(62.5f, 44.8f); lineTo(75.8f, 47.2f); lineTo(71.4f, 50.5f); lineTo(62.5f, 46.8f); close() }, NoctuaBrandPalette.EmeraldDark.copy(alpha = towerAlpha))
            }

            // Lantern supports
            drawPath(
                Path().apply { moveTo(49.5f, 47f); lineTo(49.5f, 51.2f); moveTo(58.5f, 47f); lineTo(58.5f, 51.2f) },
                NoctuaBrandPalette.White.copy(alpha = towerAlpha),
                style = Stroke(width = 2.1f, cap = StrokeCap.Round)
            )

            // Emerald hexagonal lighthouse core
            val hexOuter = Path().apply {
                moveTo(54f, 32f); lineTo(61.8f, 36.5f); lineTo(61.8f, 45.5f)
                lineTo(54f, 50f); lineTo(46.2f, 45.5f); lineTo(46.2f, 36.5f); close()
            }
            val hexMid = Path().apply {
                moveTo(54f, 34.4f); lineTo(59.7f, 37.7f); lineTo(59.7f, 44.3f)
                lineTo(54f, 47.6f); lineTo(48.3f, 44.3f); lineTo(48.3f, 37.7f); close()
            }
            val hexInner = Path().apply {
                moveTo(54f, 36.3f); lineTo(58.1f, 38.7f); lineTo(58.1f, 43.3f)
                lineTo(54f, 45.7f); lineTo(49.9f, 43.3f); lineTo(49.9f, 38.7f); close()
            }
            val hexCore = Path().apply {
                moveTo(54f, 38.4f); lineTo(56.2f, 39.7f); lineTo(56.2f, 42.3f)
                lineTo(54f, 43.6f); lineTo(51.8f, 42.3f); lineTo(51.8f, 39.7f); close()
            }
            drawPath(hexOuter, NoctuaBrandPalette.EmeraldOutline.copy(alpha = towerAlpha))
            drawPath(hexMid, NoctuaBrandPalette.EmeraldDark.copy(alpha = towerAlpha))
            drawPath(hexInner, NoctuaBrandPalette.Emerald.copy(alpha = towerAlpha))
            drawPath(hexCore, NoctuaBrandPalette.EmeraldGlow.copy(alpha = towerAlpha))

            // Parapet gallery & cornice
            val strokeWhite = Stroke(width = 2.1f, join = StrokeJoin.Miter, cap = StrokeCap.Round)
            drawPath(
                Path().apply { moveTo(45f, 51.2f); lineTo(63f, 51.2f); lineTo(63f, 55.8f); lineTo(45f, 55.8f); close() },
                NoctuaBrandPalette.White.copy(alpha = towerAlpha),
                style = strokeWhite
            )
            drawPath(
                Path().apply {
                    moveTo(49.5f, 51.2f); lineTo(49.5f, 55.8f)
                    moveTo(54f, 51.2f); lineTo(54f, 55.8f)
                    moveTo(58.5f, 51.2f); lineTo(58.5f, 55.8f)
                    moveTo(45.5f, 55.8f); lineTo(48f, 59.5f); lineTo(60f, 59.5f); lineTo(62.5f, 55.8f)
                },
                NoctuaBrandPalette.White.copy(alpha = towerAlpha),
                style = Stroke(width = 1.9f, join = StrokeJoin.Miter)
            )
            // Tower body
            drawPath(
                Path().apply {
                    moveTo(48f, 59.5f); lineTo(45.2f, 76.8f); lineTo(62.8f, 76.8f); lineTo(60f, 59.5f)
                    moveTo(51.8f, 59.5f); lineTo(50.6f, 76.8f)
                    moveTo(56.2f, 59.5f); lineTo(57.4f, 76.8f)
                },
                NoctuaBrandPalette.White.copy(alpha = towerAlpha),
                style = strokeWhite
            )
            // Stepped base
            drawPath(
                Path().apply {
                    moveTo(42.8f, 76.8f); lineTo(65.2f, 76.8f); lineTo(66.6f, 80.2f); lineTo(41.4f, 80.2f); close()
                    moveTo(39.2f, 80.2f); lineTo(68.8f, 80.2f); lineTo(70.6f, 84.2f); lineTo(37.4f, 84.2f); close()
                    moveTo(48.5f, 76.8f); lineTo(47.2f, 84.2f)
                    moveTo(59.5f, 76.8f); lineTo(60.8f, 84.2f)
                },
                NoctuaBrandPalette.White.copy(alpha = towerAlpha),
                style = strokeWhite
            )
        }
    }
}

internal fun DrawScope.drawPlumaMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.30f))
    val owlFade = 1f - NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.28f, 0.56f))
    drawNoctuaOwlEmblem(
        emeraldGlow = act1 * 0.85f,
        overallScale = NoctuaTransitionTimeline.lerp(0.90f, 1.0f, act1),
        overallAlpha = act1 * owlFade
    )

    // Folded document page emerges underneath
    val pageAlpha = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.36f, 0.68f))
    if (pageAlpha > 0.01f) {
        val pageRise = NoctuaTransitionTimeline.lerp(12f, 0f, pageAlpha)
        withTransform({ translate(left = 0f, top = pageRise) }) {
            val page = Path().apply {
                moveTo(34f, 26f); lineTo(59f, 26f); lineTo(70f, 37f)
                lineTo(70f, 76f); cubicTo(70f, 79.3f, 67.3f, 82f, 64f, 82f)
                lineTo(34f, 82f); cubicTo(30.7f, 82f, 28f, 79.3f, 28f, 76f)
                lineTo(28f, 32f); cubicTo(28f, 28.7f, 30.7f, 26f, 34f, 26f); close()
            }
            drawPath(page, NoctuaBrandPalette.White.copy(alpha = pageAlpha))
            // Folded corner
            drawPath(
                Path().apply { moveTo(59f, 26f); lineTo(59f, 37f); lineTo(70f, 37f); close() },
                NoctuaBrandPalette.SquircleSurface.copy(alpha = pageAlpha)
            )
            drawPath(
                Path().apply { moveTo(59f, 26f); lineTo(70f, 37f); lineTo(61.5f, 37f); cubicTo(60.1f, 37f, 59f, 35.9f, 59f, 34.5f); close() },
                NoctuaBrandPalette.Slate.copy(alpha = pageAlpha)
            )

            // 3 emerald writing lines drawing sequentially as quill lands
            val linesProgress = NoctuaTransitionTimeline.segment(progress, 0.54f, 0.90f)
            val l1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(linesProgress, 0.0f, 0.45f))
            val l2 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(linesProgress, 0.25f, 0.70f))
            val l3 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(linesProgress, 0.50f, 1.0f))
            if (l1 > 0.01f) drawRoundRect(NoctuaBrandPalette.Emerald.copy(alpha = pageAlpha), Offset(34f, 47f), Size(26f * l1, 4f), CornerRadius(2f, 2f))
            if (l2 > 0.01f) drawRoundRect(NoctuaBrandPalette.Emerald.copy(alpha = pageAlpha), Offset(34f, 55f), Size(24f * l2, 4f), CornerRadius(2f, 2f))
            if (l3 > 0.01f) drawRoundRect(NoctuaBrandPalette.Emerald.copy(alpha = pageAlpha), Offset(34f, 63f), Size(18f * l3, 4f), CornerRadius(2f, 2f))

            // Privacy shield badge on page bottom-right
            val badgeAlpha = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.68f, 0.95f))
            if (badgeAlpha > 0.01f) {
                val shieldBadge = Path().apply {
                    moveTo(61f, 67f); lineTo(66f, 69.2f); lineTo(66f, 73.2f)
                    cubicTo(66f, 76.3f, 63.8f, 78.7f, 61f, 79.8f)
                    cubicTo(58.2f, 78.7f, 56f, 76.3f, 56f, 73.2f)
                    lineTo(56f, 69.2f); close()
                }
                drawPath(shieldBadge, NoctuaBrandPalette.Emerald.copy(alpha = badgeAlpha))
            }
        }
    }

    // Floating emerald feather quill drifting smoothly onto the page
    val fallT = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.24f, 0.78f))
    val quillAlpha = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.22f, 0.36f))
    if (quillAlpha > 0.01f) {
        val driftX = NoctuaTransitionTimeline.lerp(18f, 0f, fallT) + kotlin.math.sin(fallT * Math.PI).toFloat() * -5f
        val driftY = NoctuaTransitionTimeline.lerp(-24f, 0f, fallT)
        val rotDeg = NoctuaTransitionTimeline.lerp(-22f, 0f, fallT)
        withTransform({
            translate(left = driftX, top = driftY)
            rotate(degrees = rotDeg, pivot = Offset(66f, 48f))
        }) {
            drawPath(
                Path().apply { moveTo(54.5f, 63.5f); lineTo(62.5f, 58.5f); lineTo(82.5f, 33.5f); lineTo(78.5f, 33f); lineTo(60.5f, 53f); close() },
                NoctuaBrandPalette.EmeraldDeep.copy(alpha = quillAlpha)
            )
            drawPath(
                Path().apply { moveTo(60.5f, 55.5f); cubicTo(64f, 45.5f, 72.5f, 36.5f, 83.5f, 32f); cubicTo(81.5f, 43f, 74.5f, 52f, 64.5f, 57.5f); lineTo(57f, 61.5f); close() },
                NoctuaBrandPalette.Emerald.copy(alpha = quillAlpha)
            )
            drawPath(
                Path().apply { moveTo(66f, 49.5f); cubicTo(70.5f, 42.5f, 76.5f, 36.5f, 83.5f, 32f); cubicTo(81.5f, 38f, 76.5f, 44.5f, 70.5f, 49.5f); close() },
                NoctuaBrandPalette.EmeraldBright.copy(alpha = quillAlpha)
            )
            drawLine(
                color = NoctuaBrandPalette.DarkInk.copy(alpha = quillAlpha),
                start = Offset(54.5f, 63.5f),
                end = Offset(77.5f, 38.5f),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        }
    }
}

internal fun DrawScope.drawIrisMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.28f))
    val zoomT = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.24f, 0.66f))
    val owlFade = 1f - NoctuaTransitionTimeline.segment(progress, 0.44f, 0.68f)

    drawNoctuaOwlEmblem(
        emeraldGlow = act1 * 0.85f + zoomT * 0.2f,
        zoomOnEye = zoomT,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 1.0f, act1),
        overallAlpha = act1 * owlFade
    )

    // Expanding iris ring transforms into rounded photo frame with mountains & moon
    val irisRingAlpha = NoctuaTransitionTimeline.segment(progress, 0.40f, 0.56f) *
        (1f - NoctuaTransitionTimeline.segment(progress, 0.66f, 0.82f))
    if (irisRingAlpha > 0.01f) {
        val r = NoctuaTransitionTimeline.lerp(12f, 34f, NoctuaTransitionTimeline.segment(progress, 0.40f, 0.72f))
        drawCircle(
            color = NoctuaBrandPalette.EmeraldBright.copy(alpha = irisRingAlpha),
            radius = r,
            center = Offset(54f, 54f),
            style = Stroke(width = 3.0f)
        )
    }

    val frameT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.52f, 0.90f))
    if (frameT > 0.01f) {
        withTransform({
            scale(
                scaleX = NoctuaTransitionTimeline.lerp(0.76f, 1f, frameT),
                scaleY = NoctuaTransitionTimeline.lerp(0.76f, 1f, frameT),
                pivot = Offset(54f, 54f)
            )
        }) {
            // Subtle emerald glow behind gallery frame
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NoctuaBrandPalette.Emerald.copy(alpha = 0.24f * frameT), Color.Transparent),
                    center = Offset(54f, 54f),
                    radius = 40f
                ),
                radius = 40f,
                center = Offset(54f, 54f)
            )
            // Outer white gallery frame
            drawRoundRect(
                color = NoctuaBrandPalette.White.copy(alpha = frameT),
                topLeft = Offset(23f, 30f),
                size = Size(62f, 48f),
                cornerRadius = CornerRadius(7f, 7f),
                style = Stroke(width = 3.2f)
            )
            // Inner iris-emerald photo border
            drawRoundRect(
                color = NoctuaBrandPalette.Emerald.copy(alpha = 0.75f * frameT),
                topLeft = Offset(28.5f, 35.5f),
                size = Size(51f, 37f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1.6f)
            )
            // Mountain silhouette (left & right peaks)
            val m1 = Path().apply {
                moveTo(29f, 71f); lineTo(45f, 51f); lineTo(59f, 71f); close()
            }
            val m2 = Path().apply {
                moveTo(49f, 71f); lineTo(62f, 56f); lineTo(79f, 71f); close()
            }
            drawPath(m1, NoctuaBrandPalette.EmeraldDark.copy(alpha = frameT))
            drawPath(m1, NoctuaBrandPalette.EmeraldBright.copy(alpha = frameT), style = Stroke(width = 2.0f, join = StrokeJoin.Round))
            drawPath(m2, NoctuaBrandPalette.White.copy(alpha = 0.9f * frameT), style = Stroke(width = 2.0f, join = StrokeJoin.Round))

            // Crescent moon inside frame (the glowing pupil/iris reminder)
            val moonX = 66f
            val moonY = 44.5f
            drawCircle(
                color = NoctuaBrandPalette.EmeraldGlow.copy(alpha = frameT),
                radius = 5.4f,
                center = Offset(moonX, moonY)
            )
            drawCircle(
                color = NoctuaBrandPalette.SquircleSurface.copy(alpha = frameT),
                radius = 4.6f,
                center = Offset(moonX + 2.3f, moonY - 1.4f)
            )
        }
    }
}

internal fun DrawScope.drawFolioMorph(progress: Float) {
    val act1 = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.00f, 0.28f))
    val owlFade = 1f - NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.28f, 0.54f))
    drawNoctuaOwlEmblem(
        emeraldGlow = act1 * 0.9f,
        overallScale = NoctuaTransitionTimeline.lerp(0.92f, 1.0f, act1),
        overallAlpha = act1 * owlFade
    )

    // Central hexagonal emerald shield pulses and opens into folder front
    val shieldT = NoctuaTransitionTimeline.easeOutCubic(NoctuaTransitionTimeline.segment(progress, 0.30f, 0.60f))
    val unfoldT = NoctuaTransitionTimeline.easeInOutCubic(NoctuaTransitionTimeline.segment(progress, 0.50f, 0.90f))

    if (unfoldT > 0.01f) {
        val folderW = NoctuaTransitionTimeline.lerp(24f, 64f, unfoldT)
        val leftX = 54f - folderW / 2f
        val topY = 36f
        val backTabW = folderW * 0.36f
        // Folder back tab
        val folderBack = Path().apply {
            moveTo(leftX, topY - 5f)
            lineTo(leftX + backTabW, topY - 5f)
            lineTo(leftX + backTabW + 5f, topY)
            lineTo(leftX + folderW, topY)
            lineTo(leftX + folderW, topY + 42f)
            lineTo(leftX, topY + 42f)
            close()
        }
        drawPath(folderBack, NoctuaBrandPalette.EmeraldDark.copy(alpha = unfoldT))
        // Inner white document sheets peeking out
        val sheetRise = NoctuaTransitionTimeline.lerp(6f, 0f, NoctuaTransitionTimeline.segment(progress, 0.60f, 0.95f))
        drawRoundRect(
            color = NoctuaBrandPalette.Slate.copy(alpha = 0.85f * unfoldT),
            topLeft = Offset(leftX + 6f, topY + 2f + sheetRise),
            size = Size((folderW - 12f).coerceAtLeast(2f), 20f),
            cornerRadius = CornerRadius(2.5f, 2.5f)
        )
        // Folder front cover
        val folderFront = Path().apply {
            moveTo(leftX, topY + 9f)
            lineTo(leftX + folderW, topY + 9f)
            lineTo(leftX + folderW, topY + 39f)
            cubicTo(leftX + folderW, topY + 42.5f, leftX + folderW - 3.5f, topY + 45f, leftX + folderW - 7f, topY + 45f)
            lineTo(leftX + 7f, topY + 45f)
            cubicTo(leftX + 3.5f, topY + 45f, leftX, topY + 42.5f, leftX, topY + 39f)
            close()
        }
        drawPath(folderFront, NoctuaBrandPalette.White.copy(alpha = unfoldT))
    }

    // Hexagonal emerald shield badge settles onto the front of the folder
    if (shieldT > 0.01f) {
        val badgeScale = NoctuaTransitionTimeline.lerp(1.22f, 0.68f, unfoldT)
        val badgeY = NoctuaTransitionTimeline.lerp(0f, 9f, unfoldT)
        withTransform({
            translate(left = 0f, top = badgeY)
            scale(scaleX = badgeScale, scaleY = badgeScale, pivot = Offset(54f, 54f))
        }) {
            val shield = Path().apply {
                moveTo(54f, 38f); lineTo(67f, 44f); lineTo(67f, 56f)
                cubicTo(67f, 64f, 61.5f, 70f, 54f, 73f)
                cubicTo(46.5f, 70f, 41f, 64f, 41f, 56f)
                lineTo(41f, 44f); close()
            }
            drawPath(shield, NoctuaBrandPalette.Emerald.copy(alpha = shieldT))
            drawPath(shield, NoctuaBrandPalette.EmeraldDark.copy(alpha = shieldT), style = Stroke(width = 2.4f, join = StrokeJoin.Round))
            // Clean lock keyhole dot inside shield
            drawCircle(NoctuaBrandPalette.DarkInk.copy(alpha = shieldT), radius = 3.2f, center = Offset(54f, 53.5f))
            drawLine(NoctuaBrandPalette.DarkInk.copy(alpha = shieldT), Offset(54f, 55.5f), Offset(54f, 60.5f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }
    }
}
