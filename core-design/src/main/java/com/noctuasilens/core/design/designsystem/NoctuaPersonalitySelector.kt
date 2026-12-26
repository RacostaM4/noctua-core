package com.noctuasilens.core.design.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.core.design.NoctuaThemeMode
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.noctuaColorsFor

/**
 * Compact 3-card live preview selector for switching between [NoctuaPersonality.CLASSIC],
 * [NoctuaPersonality.MANGA], and [NoctuaPersonality.TACTICAL] in real time from Settings.
 */
@Composable
fun NoctuaPersonalitySelector(
    selectedPersonality: NoctuaPersonality,
    onSelectPersonality: (NoctuaPersonality) -> Unit,
    classicTitle: String,
    classicSubtitle: String,
    mangaTitle: String,
    mangaSubtitle: String,
    modifier: Modifier = Modifier,
    tacticalTitle: String = "Táctico",
    tacticalSubtitle: String = "HUD oscuro"
) {
    val haptics = rememberNoctuaHaptics()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PersonalityOptionCard(
            personality = NoctuaPersonality.CLASSIC,
            title = classicTitle,
            subtitle = classicSubtitle,
            isSelected = selectedPersonality == NoctuaPersonality.CLASSIC,
            onClick = {
                if (selectedPersonality != NoctuaPersonality.CLASSIC) {
                    haptics.subtlePress()
                    onSelectPersonality(NoctuaPersonality.CLASSIC)
                }
            },
            modifier = Modifier.weight(1f)
        )

        PersonalityOptionCard(
            personality = NoctuaPersonality.MANGA,
            title = mangaTitle,
            subtitle = mangaSubtitle,
            isSelected = selectedPersonality == NoctuaPersonality.MANGA,
            onClick = {
                if (selectedPersonality != NoctuaPersonality.MANGA) {
                    haptics.subtlePress()
                    onSelectPersonality(NoctuaPersonality.MANGA)
                }
            },
            modifier = Modifier.weight(1f)
        )

        PersonalityOptionCard(
            personality = NoctuaPersonality.TACTICAL,
            title = tacticalTitle,
            subtitle = tacticalSubtitle,
            isSelected = selectedPersonality == NoctuaPersonality.TACTICAL,
            onClick = {
                if (selectedPersonality != NoctuaPersonality.TACTICAL) {
                    haptics.subtlePress()
                    onSelectPersonality(NoctuaPersonality.TACTICAL)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PersonalityOptionCard(
    personality: NoctuaPersonality,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColors = NoctuaThemeTokens.colors
    val activeShapes = NoctuaThemeTokens.shapes
    val activeSurfaceStyle = NoctuaThemeTokens.surfaceStyle
    val typography = NoctuaThemeTokens.typography
    val isActiveManga = NoctuaThemeTokens.personality == NoctuaPersonality.MANGA
    val previewMode = when {
        personality == NoctuaPersonality.TACTICAL -> NoctuaThemeMode.DARK
        activeColors.isDark -> NoctuaThemeMode.DARK
        else -> NoctuaThemeMode.LIGHT
    }
    val previewColors = noctuaColorsFor(previewMode, personality)

    val borderColor = if (isSelected) activeColors.primary else activeColors.border
    val borderWidth = when {
        isActiveManga -> 2.dp
        isSelected -> 1.5.dp
        else -> 1.dp
    }
    val shadowClearance = if (activeSurfaceStyle.hasHardShadow) {
        Modifier.padding(end = activeSurfaceStyle.shadowOffsetX, bottom = activeSurfaceStyle.shadowOffsetY)
    } else {
        Modifier
    }

    Box(modifier = modifier.then(shadowClearance)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .noctuaHardShadow(
                    offsetX = activeSurfaceStyle.shadowOffsetX,
                    offsetY = activeSurfaceStyle.shadowOffsetY,
                    cornerRadius = activeShapes.surfaceRadius,
                    color = if (isSelected) activeColors.primary.copy(alpha = 0.55f) else activeColors.hardShadow
                )
                .noctuaPressScale(pressedScale = 0.96f)
                .semantics { selected = isSelected }
                .clip(activeShapes.surface)
                .clickable(role = Role.RadioButton, onClick = onClick),
            shape = activeShapes.surface,
            color = if (isSelected && !isActiveManga) activeColors.surfaceElevated else activeColors.surface,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PersonalityMiniPreview(
                    personality = personality,
                    previewBackground = previewColors.background,
                    previewSurface = previewColors.surface,
                    previewBorder = previewColors.border,
                    previewShadow = previewColors.hardShadow,
                    previewAccent = activeColors.primary,
                    previewInk = previewColors.textPrimary,
                    previewMuted = previewColors.textMuted,
                    previewHalftone = previewColors.halftoneDot
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = typography.rowTitle.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isSelected) activeColors.primary else activeColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(if (isActiveManga) RoundedCornerShape(2.dp) else CircleShape)
                            .background(if (isSelected) activeColors.primary else Color.Transparent)
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) activeColors.primary else activeColors.textMuted,
                                shape = if (isActiveManga) RoundedCornerShape(2.dp) else CircleShape
                            )
                    )
                }

                Text(
                    text = subtitle,
                    style = typography.tabularMeta.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Normal,
                        fontFeatureSettings = "kern"
                    ),
                    color = activeColors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PersonalityMiniPreview(
    personality: NoctuaPersonality,
    previewBackground: Color,
    previewSurface: Color,
    previewBorder: Color,
    previewShadow: Color,
    previewAccent: Color,
    previewInk: Color,
    previewMuted: Color,
    previewHalftone: Color
) {
    if (personality == NoctuaPersonality.TACTICAL) {
        val containerShape = RoundedCornerShape(9.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(containerShape)
                .background(previewBackground)
                .border(1.dp, previewAccent.copy(alpha = 0.35f), containerShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(44.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(previewAccent.copy(alpha = 0.25f), Color.Transparent),
                        center = center,
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = center
                )
                val segments = 12
                val startAngle = 138f
                val totalSweep = 264f
                val gap = 6f
                val segSweep = (totalSweep - gap * (segments - 1)) / segments
                val inset = 4.dp.toPx()
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                for (i in 0 until segments) {
                    val lit = i < 9
                    drawArc(
                        color = if (lit) previewAccent else NoctuaPalette.TacticalTrackDark,
                        startAngle = startAngle + i * (segSweep + gap),
                        sweepAngle = segSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Butt)
                    )
                }
                drawCircle(color = previewInk.copy(alpha = 0.9f), radius = 3.dp.toPx(), center = center)
            }
        }
        return
    }

    val isMangaPreview = personality == NoctuaPersonality.MANGA
    val containerShape = RoundedCornerShape(if (isMangaPreview) 3.dp else 9.dp)
    val panelShape = RoundedCornerShape(if (isMangaPreview) 2.dp else 7.dp)
    val barShape = RoundedCornerShape(if (isMangaPreview) 1.dp else 999.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(containerShape)
            .background(previewBackground)
            .border(
                width = if (isMangaPreview) 1.5.dp else 1.dp,
                color = if (isMangaPreview) previewBorder.copy(alpha = 0.65f) else previewBorder,
                shape = containerShape
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isMangaPreview) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val spacing = 7.dp.toPx()
                val radius = 0.85.dp.toPx()
                var row = 0
                var y = spacing * 0.4f
                while (y < size.height) {
                    var x = if (row % 2 == 1) spacing * 0.5f else 0f
                    while (x < size.width) {
                        drawCircle(color = previewHalftone, radius = radius, center = Offset(x, y))
                        x += spacing
                    }
                    y += spacing
                    row++
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    end = if (isMangaPreview) 2.dp else 0.dp,
                    bottom = if (isMangaPreview) 2.dp else 0.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .noctuaHardShadow(
                        offsetX = if (isMangaPreview) 2.dp else 0.dp,
                        offsetY = if (isMangaPreview) 2.dp else 0.dp,
                        cornerRadius = if (isMangaPreview) 2.dp else 7.dp,
                        color = previewShadow
                    )
                    .clip(panelShape)
                    .background(previewSurface)
                    .border(
                        width = if (isMangaPreview) 1.5.dp else 1.dp,
                        color = previewBorder,
                        shape = panelShape
                    )
                    .padding(horizontal = 7.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(4.dp)
                            .clip(barShape)
                            .background(previewInk.copy(alpha = 0.85f))
                    )
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(if (isMangaPreview) RoundedCornerShape(1.dp) else CircleShape)
                            .background(previewAccent)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isMangaPreview) 5.dp else 3.5.dp)
                        .clip(barShape)
                        .background(previewMuted.copy(alpha = 0.25f))
                        .then(
                            if (isMangaPreview) Modifier.border(1.dp, previewBorder, barShape) else Modifier
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(if (isMangaPreview) 5.dp else 3.5.dp)
                            .clip(barShape)
                            .background(previewAccent)
                    )
                }
            }
        }
    }
}
