package com.noctuasilens.core.design.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.core.design.NoctuaThemeTokens
import kotlin.math.ceil

/**
 * Segmented circular HUD gauge for [NoctuaPersonality.TACTICAL].
 * Draws a ~264° arc composed of 30 discrete geometric segments with a subtle radial glow,
 * centered tabular score readout, and geometric mini-laurels flanking the current rank title.
 */
@Composable
fun NoctuaTacticalGauge(
    progress: Float,
    scorePercent: Int,
    pointsLabel: String,
    rankTitle: String,
    accentColor: Color = NoctuaThemeTokens.colors.primary,
    modifier: Modifier = Modifier
) {
    val colors = NoctuaThemeTokens.colors
    val typography = NoctuaThemeTokens.typography
    val animationsEnabled = rememberAnimationsEnabled()
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (animationsEnabled) NoctuaMotion.gentleSpring() else snap(),
        label = "tacticalGaugeProgress"
    )

    val trackSegmentColor = if (colors.isDark) {
        NoctuaPalette.TacticalTrackDark
    } else {
        colors.surfaceElevated
    }

    Box(
        modifier = modifier.size(214.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)

            // Subtle atmospheric radial glow behind the dial
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (colors.isDark) 0.17f else 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = center
            )

            // Segmented arc geometry (open at bottom)
            val totalSegments = 30
            val startAngle = 138f
            val totalSweep = 264f
            val gapDeg = 3.2f
            val segmentSweep = (totalSweep - gapDeg * (totalSegments - 1)) / totalSegments
            val strokeWidth = 11.dp.toPx()
            val arcInset = strokeWidth / 2f + 10.dp.toPx()
            val arcSize = Size(w - arcInset * 2f, h - arcInset * 2f)
            val topLeft = Offset(arcInset, arcInset)

            // Thin inner hairline guide ring
            val innerInset = arcInset + 14.dp.toPx()
            drawArc(
                color = accentColor.copy(alpha = 0.16f),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = Offset(innerInset, innerInset),
                size = Size(w - innerInset * 2f, h - innerInset * 2f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
            )

            val activeCount = ceil(animatedProgress * totalSegments).toInt().coerceIn(0, totalSegments)

            for (i in 0 until totalSegments) {
                val segStart = startAngle + i * (segmentSweep + gapDeg)
                val isLit = i < activeCount
                val isTip = isLit && i == activeCount - 1

                if (isTip) {
                    // Subtle bloom on leading active segment
                    drawArc(
                        color = accentColor.copy(alpha = 0.32f),
                        startAngle = segStart - 0.6f,
                        sweepAngle = segmentSweep + 1.2f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth + 5.dp.toPx(), cap = StrokeCap.Butt)
                    )
                }

                drawArc(
                    color = if (isLit) accentColor else trackSegmentColor,
                    startAngle = segStart,
                    sweepAngle = segmentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = "$scorePercent%",
                style = typography.metricHero.copy(
                    fontSize = 42.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = pointsLabel,
                style = typography.tabularMeta,
                color = colors.textSecondary
            )
        }

        // Bottom opening: geometric mini-laurels + current rank label
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            MiniLaurelGlyph(color = accentColor, mirror = false)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = rankTitle,
                style = typography.labelSmallTextCompat(),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            MiniLaurelGlyph(color = accentColor, mirror = true)
        }
    }
}

@Composable
private fun NoctuaTypographyTokens.labelSmallTextCompat() =
    sectionLabel.copy(
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp
    )

@Composable
private fun MiniLaurelGlyph(
    color: Color,
    mirror: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 14.dp, height = 18.dp)) {
        val w = size.width
        val h = size.height
        fun fx(x: Float) = if (mirror) w - x else x
        val stem = Path().apply {
            moveTo(fx(w * 0.78f), h * 0.90f)
            quadraticBezierTo(fx(w * 0.25f), h * 0.56f, fx(w * 0.52f), h * 0.14f)
        }
        drawPath(
            path = stem,
            color = color,
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Three small stylized leaves along the stem
        val leaves = listOf(
            Offset(fx(w * 0.30f), h * 0.72f) to Offset(fx(w * 0.56f), h * 0.68f),
            Offset(fx(w * 0.16f), h * 0.48f) to Offset(fx(w * 0.42f), h * 0.44f),
            Offset(fx(w * 0.28f), h * 0.25f) to Offset(fx(w * 0.52f), h * 0.26f)
        )
        leaves.forEach { (tip, base) ->
            drawLine(
                color = color,
                start = base,
                end = tip,
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
