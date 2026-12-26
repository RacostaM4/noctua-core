package com.noctuasilens.core.design.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noctuasilens.core.design.NoctuaThemeTokens

/**
 * Optional screen background that renders a subtle procedural halftone screentone
 * in [NoctuaPersonality.MANGA] (3%–5% opacity, 100% offline Canvas via [drawWithCache]).
 * In [NoctuaPersonality.CLASSIC], it renders a flat Obsidian/Light surface with zero draw overhead.
 */
@Composable
fun NoctuaHalftoneBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = NoctuaThemeTokens.colors
    val surfaceStyle = NoctuaThemeTokens.surfaceStyle
    val dotColor = colors.halftoneDot

    val patternModifier = when {
        surfaceStyle.usesHalftoneBackground -> Modifier.drawWithCache {
            val spacingPx = 14.dp.toPx()
            val radiusPx = 1.05.dp.toPx()
            onDrawBehind {
                var rowIndex = 0
                var y = spacingPx * 0.5f
                while (y < size.height + spacingPx) {
                    val xOffset = if (rowIndex % 2 == 1) spacingPx * 0.5f else 0f
                    var x = xOffset
                    while (x < size.width + spacingPx) {
                        drawCircle(
                            color = dotColor,
                            radius = radiusPx,
                            center = Offset(x, y)
                        )
                        x += spacingPx
                    }
                    y += spacingPx
                    rowIndex++
                }
            }
        }

        surfaceStyle.usesRadialGlow -> {
            val glowColor = colors.primary.copy(alpha = if (colors.isDark) 0.16f else 0.09f)
            Modifier.drawWithCache {
                val center = Offset(size.width * 0.5f, size.height * 0.16f)
                val radius = size.width * 0.85f
                val brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = center,
                    radius = radius
                )
                onDrawBehind {
                    drawRect(brush = brush)
                }
            }
        }

        else -> Modifier
    }

    Box(
        modifier = modifier
            .background(colors.background)
            .then(patternModifier),
        content = content
    )
}

/**
 * Quiet section header with optional right-aligned tabular metric,
 * collapsible chevron, and discreet `(i)` info affordance.
 * In [NoctuaPersonality.MANGA], adds a crisp diagonal emerald ink slash accent.
 * Applies uppercase only to short labels (<= 3 words).
 */
@Composable
fun NoctuaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    trailingColor: Color? = null,
    collapsible: Boolean = false,
    expanded: Boolean = true,
    onHeaderClick: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    infoContentDescription: String? = null
) {
    val colors = NoctuaThemeTokens.colors
    val typography = NoctuaThemeTokens.typography
    val isManga = NoctuaThemeTokens.personality == NoctuaPersonality.MANGA
    val haptics = rememberNoctuaHaptics()
    val animationsEnabled = rememberAnimationsEnabled()
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = if (animationsEnabled) NoctuaMotion.snappySpring() else snap(),
        label = "sectionChevronRotation"
    )

    val rowClickableModifier = if (onHeaderClick != null) {
        Modifier
            .clip(NoctuaThemeTokens.shapes.control)
            .clickable {
                haptics.subtlePress()
                onHeaderClick()
            }
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(rowClickableModifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isManga) {
                Canvas(
                    modifier = Modifier
                        .size(width = 6.dp, height = 13.dp)
                ) {
                    val slashPath = Path().apply {
                        moveTo(size.width * 0.42f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width * 0.58f, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path = slashPath, color = colors.primary)
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = formatNoctuaLabel(title),
                style = typography.sectionLabel,
                color = if (isManga) colors.textPrimary else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (onInfoClick != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = {
                                haptics.subtlePress()
                                onInfoClick()
                            }
                        )
                        .semantics {
                            if (infoContentDescription != null) {
                                contentDescription = infoContentDescription
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    NoctuaInfoGlyph(
                        color = colors.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (!trailingLabel.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = trailingLabel,
                style = typography.tabularMeta,
                color = trailingColor ?: colors.textSecondary,
                maxLines = 1
            )
        }

        if (collapsible) {
            Spacer(modifier = Modifier.width(6.dp))
            NoctuaChevronGlyph(
                color = if (isManga) colors.textPrimary else colors.textMuted,
                modifier = Modifier
                    .size(12.dp)
                    .rotate(chevronRotation)
            )
        }
    }
}

/**
 * Canonical polymorphic panel container that adapts automatically to [NoctuaPersonality]:
 * - `CLASSIC`: quiet tonal Obsidian surface with `1.dp` hairline border and `16.dp` radius.
 * - `MANGA`: crisp inked comic panel with `2.dp` ink border, `3.dp` solid hard-offset shadow,
 *   and sharp `4.dp` corners.
 */
@Composable
fun NoctuaPanel(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val surfaceStyle = NoctuaThemeTokens.surfaceStyle

    val shadowClearance = if (surfaceStyle.hasHardShadow) {
        Modifier.padding(end = surfaceStyle.shadowOffsetX, bottom = surfaceStyle.shadowOffsetY)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(shadowClearance)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .noctuaHardShadow(
                    offsetX = surfaceStyle.shadowOffsetX,
                    offsetY = surfaceStyle.shadowOffsetY,
                    cornerRadius = shapes.surfaceRadius,
                    color = colors.hardShadow
                ),
            shape = shapes.surface,
            color = if (elevated) colors.surfaceElevated else colors.surface,
            contentColor = colors.textPrimary,
            border = BorderStroke(surfaceStyle.borderWidth, colors.border)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

/**
 * Single tonal Obsidian container (Classic) or inked panel (Manga) for grouping related rows
 * separated by [NoctuaSurfaceDivider]. Delegates to [NoctuaPanel].
 */
@Composable
fun NoctuaGroupedSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    NoctuaPanel(modifier = modifier, content = content)
}

/**
 * Hairline inset divider (Classic) or full-width inked rule (Manga) sitting between rows
 * inside a [NoctuaPanel] / [NoctuaGroupedSurface].
 */
@Composable
fun NoctuaSurfaceDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 50.dp,
    endIndent: Dp = 0.dp
) {
    val colors = NoctuaThemeTokens.colors
    val surfaceStyle = NoctuaThemeTokens.surfaceStyle
    val isManga = NoctuaThemeTokens.personality == NoctuaPersonality.MANGA
    HorizontalDivider(
        modifier = modifier.padding(
            start = if (isManga) 0.dp else startIndent,
            end = if (isManga) 0.dp else endIndent
        ),
        thickness = surfaceStyle.dividerThickness,
        color = colors.subtleDivider
    )
}

/**
 * Minimalist list row enforcing a clean visual budget:
 * (1) bare geometric leading icon/slot, (2) 1-line title (+ optional compact subtitle),
 * and (3) compact status dot + tabular label + discreet chevron OR trailing control.
 */
@Composable
fun NoctuaListRow(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    trailingText: String? = null,
    trailingTextColor: Color? = null,
    statusDotColor: Color? = null,
    showChevron: Boolean? = null,
    trailingControl: (@Composable () -> Unit)? = null,
    hapticOnClick: Boolean = false,
    isProtectedStatus: Boolean? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = NoctuaThemeTokens.colors
    val spacing = NoctuaThemeTokens.spacing
    val typography = NoctuaThemeTokens.typography
    val isTactical = NoctuaThemeTokens.personality == NoctuaPersonality.TACTICAL
    val haptics = rememberNoctuaHaptics()
    val shouldShowChevron = showChevron ?: (onClick != null && trailingControl == null)

    val clickableModifier = if (onClick != null) {
        Modifier
            .noctuaPressScale(pressedScale = 0.985f, enabled = true)
            .clickable(
                role = Role.Button,
                onClick = {
                    if (hapticOnClick) {
                        haptics.subtlePress()
                    }
                    onClick()
                }
            )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickableModifier)
            .padding(horizontal = 16.dp, vertical = spacing.rowVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leadingContent != null -> {
                leadingContent()
                Spacer(modifier = Modifier.width(14.dp))
            }
            icon != null -> {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint ?: colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.rowTitle,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = typography.tabularMeta.copy(
                        fontWeight = FontWeight.Normal,
                        fontFeatureSettings = "kern"
                    ),
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailingControl != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailingControl()
        } else if (
            statusDotColor != null ||
            isProtectedStatus != null ||
            !trailingText.isNullOrBlank() ||
            shouldShowChevron
        ) {
            Spacer(modifier = Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isTactical && isProtectedStatus != null) {
                    TacticalStatusBadgeGlyph(
                        isProtected = isProtectedStatus,
                        protectedColor = colors.success,
                        pendingColor = statusDotColor ?: colors.warning,
                        checkColor = colors.onPrimary
                    )
                } else if (statusDotColor != null) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(statusDotColor)
                    )
                }
                if (!trailingText.isNullOrBlank()) {
                    Text(
                        text = trailingText,
                        style = typography.tabularMeta,
                        color = trailingTextColor ?: colors.textSecondary,
                        maxLines = 1
                    )
                }
                if (shouldShowChevron) {
                    NoctuaChevronGlyph(
                        color = colors.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

/**
 * Polymorphic segmented filter:
 * - `CLASSIC`: hairline container with soft elevated indicator and Emerald active text.
 * - `MANGA`: `2.dp` inked container with `2.dp` hard shadow and high-contrast inverted
 *   Emerald active segment.
 */
@Composable
fun NoctuaSegmentedFilter(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    badgeCounts: List<Int?>? = null,
    badgeColors: List<Color?>? = null
) {
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val surfaceStyle = NoctuaThemeTokens.surfaceStyle
    val typography = NoctuaThemeTokens.typography
    val personality = NoctuaThemeTokens.personality
    val isManga = personality == NoctuaPersonality.MANGA
    val isTactical = personality == NoctuaPersonality.TACTICAL
    val haptics = rememberNoctuaHaptics()
    val animationsEnabled = rememberAnimationsEnabled()

    val outerShadowOffset = if (isManga) 2.dp else 0.dp
    val shadowClearance = if (isManga) {
        Modifier.padding(end = outerShadowOffset, bottom = outerShadowOffset)
    } else {
        Modifier
    }
    val containerShape = if (isTactical) shapes.pill else shapes.control
    val containerCorner = if (isTactical) shapes.pillRadius else shapes.controlRadius

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(shadowClearance)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .noctuaHardShadow(
                    offsetX = outerShadowOffset,
                    offsetY = outerShadowOffset,
                    cornerRadius = containerCorner,
                    color = colors.hardShadow
                ),
            shape = containerShape,
            color = colors.surface,
            border = BorderStroke(surfaceStyle.borderWidth, colors.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    val targetBg = when {
                        selected && (isManga || isTactical) -> colors.primary
                        selected -> colors.surfaceElevated
                        else -> Color.Transparent
                    }
                    val targetText = when {
                        selected && (isManga || isTactical) -> colors.onPrimary
                        selected -> colors.primary
                        else -> colors.textMuted
                    }
                    val bgColor by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = if (animationsEnabled) NoctuaMotion.snappySpring() else snap(),
                        label = "segmentBg"
                    )
                    val textColor by animateColorAsState(
                        targetValue = targetText,
                        animationSpec = if (animationsEnabled) NoctuaMotion.snappySpring() else snap(),
                        label = "segmentText"
                    )
                    val badgeCount = badgeCounts?.getOrNull(index)
                    val badgeTint = badgeColors?.getOrNull(index) ?: colors.primary

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .noctuaPressScale(pressedScale = 0.96f, enabled = !selected)
                            .clip(shapes.indicator)
                            .background(bgColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab
                            ) {
                                if (!selected) {
                                    haptics.subtlePress()
                                    onOptionSelected(index)
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = label,
                                style = typography.tabularMeta.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (badgeCount != null) {
                                val chipBg = if (selected && (isManga || isTactical)) {
                                    colors.onPrimary.copy(alpha = 0.2f)
                                } else {
                                    badgeTint.copy(alpha = 0.18f)
                                }
                                val chipText = if (selected && (isManga || isTactical)) {
                                    colors.onPrimary
                                } else {
                                    badgeTint
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(chipBg)
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgeCount.toString(),
                                        style = typography.tabularMeta.copy(fontWeight = FontWeight.Bold),
                                        color = chipText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Polymorphic progress bar:
 * - `CLASSIC`: smooth `5.dp` pill bar using EmeraldPrimary over ObsidianElevated.
 * - `MANGA`: `8.dp` ink-framed bar with sharp `2.dp` corners and subtle diagonal
 *   comic-style hatch lines over the solid filled portion.
 */
@Composable
fun NoctuaThinProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = NoctuaThemeTokens.colors.primary,
    trackColor: Color = NoctuaThemeTokens.colors.surfaceElevated,
    height: Dp = 5.dp
) {
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val isManga = NoctuaThemeTokens.personality == NoctuaPersonality.MANGA
    val effectiveHeight = if (isManga) maxOf(height, 8.dp) else height
    val barShape = if (isManga) shapes.micro else shapes.pill
    val clamped = progress.coerceIn(0f, 1f)
    val animationsEnabled = rememberAnimationsEnabled()
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (animationsEnabled) NoctuaMotion.gentleSpring() else snap(),
        label = "thinProgressAnimation"
    )

    val frameModifier = if (isManga) {
        Modifier.border(1.5.dp, colors.border, barShape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(effectiveHeight)
            .clip(barShape)
            .background(trackColor)
            .then(frameModifier)
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(effectiveHeight)
                    .clip(barShape)
                    .background(color)
            ) {
                if (isManga) {
                    val hatchColor = colors.onPrimary.copy(alpha = 0.22f)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val step = 6.dp.toPx()
                        val stroke = 1.dp.toPx()
                        var x = -size.height
                        while (x < size.width + size.height) {
                            drawLine(
                                color = hatchColor,
                                start = Offset(x, size.height),
                                end = Offset(x + size.height, 0f),
                                strokeWidth = stroke
                            )
                            x += step
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalStatusBadgeGlyph(
    isProtected: Boolean,
    protectedColor: Color,
    pendingColor: Color,
    checkColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val radius = size.minDimension / 2f
        val center = Offset(w / 2f, h / 2f)

        if (isProtected) {
            drawCircle(color = protectedColor, radius = radius, center = center)
            val check = Path().apply {
                moveTo(w * 0.28f, h * 0.52f)
                lineTo(w * 0.44f, h * 0.68f)
                lineTo(w * 0.74f, h * 0.34f)
            }
            drawPath(
                path = check,
                color = checkColor,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        } else {
            drawCircle(color = pendingColor.copy(alpha = 0.16f), radius = radius, center = center)
            drawCircle(
                color = pendingColor.copy(alpha = 0.55f),
                radius = radius - 0.75.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            // Compact clock hands
            drawLine(
                color = pendingColor,
                start = center,
                end = Offset(center.x, h * 0.28f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = pendingColor,
                start = center,
                end = Offset(w * 0.68f, center.y + h * 0.08f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun NoctuaChevronGlyph(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.30f, h * 0.16f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.30f, h * 0.84f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = (w * 0.13f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun NoctuaInfoGlyph(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.09f).coerceAtLeast(1.2f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (size.minDimension - stroke) / 2f

        drawCircle(
            color = color,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = stroke * 0.68f,
            center = Offset(cx, size.height * 0.31f)
        )
        drawLine(
            color = color,
            start = Offset(cx, size.height * 0.46f),
            end = Offset(cx, size.height * 0.72f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Reusable, personality-aware empty state card for Noctua Security applications.
 * Keeps copy quiet and concise, with an optional thumb-zone primary action (`>= 48.dp`).
 */
@Composable
fun NoctuaEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    leadingGlyph: (@Composable () -> Unit)? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val typography = NoctuaThemeTokens.typography

    NoctuaPanel(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingGlyph != null || icon != null) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(shapes.control)
                        .background(colors.primarySubtle),
                    contentAlignment = Alignment.Center
                ) {
                    if (leadingGlyph != null) {
                        leadingGlyph()
                    } else if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Text(
                text = title,
                style = typography.rowTitle.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Text(
                text = subtitle,
                style = typography.tabularMeta.copy(
                    fontWeight = FontWeight.Normal,
                    fontFeatureSettings = "kern"
                ),
                color = colors.textSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                Spacer(modifier = Modifier.height(4.dp))
                com.noctuasilens.core.design.NoctuaPrimaryButton(
                    text = actionLabel,
                    onClick = onActionClick,
                    hapticOnClick = true
                )
            }
        }
    }
}
