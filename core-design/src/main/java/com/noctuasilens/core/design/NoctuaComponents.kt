package com.noctuasilens.core.design

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noctuasilens.core.design.designsystem.NoctuaMotion
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import com.noctuasilens.core.design.designsystem.noctuaHardShadow
import com.noctuasilens.core.design.designsystem.noctuaPressScale
import com.noctuasilens.core.design.designsystem.rememberAnimationsEnabled
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics

/**
 * Elevated or flat surface card adapting automatically to [NoctuaPersonality]
 * (`CLASSIC` hairline tonal card vs `MANGA` inked panel with hard offset shadow).
 */
@Composable
fun NoctuaCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(NoctuaThemeTokens.spacing.cardPadding),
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

    Box(modifier = modifier.then(shadowClearance)) {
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
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

/**
 * Restrained status badge adapting to [NoctuaPersonality]
 * (`6.dp` tonal pill in `CLASSIC`, `2.dp` ink-bordered badge in `MANGA`).
 */
@Composable
fun NoctuaBadge(
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = NoctuaThemeTokens.colors.primary
) {
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val isManga = NoctuaThemeTokens.personality == NoctuaPersonality.MANGA
    val subtleBg = if (accentColor == colors.primary) colors.primarySubtle else accentColor.copy(alpha = 0.12f)
    val badgeBorder = if (isManga) BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)) else null
    Surface(
        modifier = modifier,
        shape = shapes.micro,
        color = subtleBg,
        contentColor = accentColor,
        border = badgeBorder
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isManga) FontWeight.Bold else FontWeight.Medium,
                color = accentColor
            )
        }
    }
}

/**
 * Primary action button adhering to NDS Emerald tokens.
 * In [NoctuaPersonality.MANGA], renders with `2.dp` ink border, sharp corners, and an animated
 * hard offset shadow (`3.dp` unpressed → `1.dp` pressed).
 */
@Composable
fun NoctuaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hapticOnClick: Boolean = false
) {
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val isManga = NoctuaThemeTokens.personality == NoctuaPersonality.MANGA
    val haptics = rememberNoctuaHaptics()
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val mangaShadowOffset by animateDpAsState(
        targetValue = if (isManga && enabled && isPressed) 1.dp else 3.dp,
        animationSpec = if (animationsEnabled) NoctuaMotion.pressSpring() else snap(),
        label = "primaryBtnShadowOffset"
    )
    val mangaShift by animateDpAsState(
        targetValue = if (isManga && enabled && isPressed) 1.5.dp else 0.dp,
        animationSpec = if (animationsEnabled) NoctuaMotion.pressSpring() else snap(),
        label = "primaryBtnShift"
    )

    val buttonModifier = if (isManga) {
        modifier
            .padding(end = 3.dp, bottom = 3.dp)
            .graphicsLayer {
                val shiftPx = mangaShift.toPx()
                translationX = shiftPx
                translationY = shiftPx
            }
            .noctuaHardShadow(
                offsetX = if (enabled) mangaShadowOffset else 0.dp,
                offsetY = if (enabled) mangaShadowOffset else 0.dp,
                cornerRadius = shapes.controlRadius,
                color = colors.hardShadow
            )
            .defaultMinSize(minHeight = 48.dp)
    } else {
        modifier
            .noctuaPressScale(pressedScale = 0.95f, enabled = enabled, interactionSource = interactionSource)
            .defaultMinSize(minHeight = 48.dp)
    }

    Button(
        onClick = {
            if (hapticOnClick) {
                haptics.subtlePress()
            }
            onClick()
        },
        modifier = buttonModifier,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shapes.control,
        border = if (isManga) BorderStroke(2.dp, colors.border) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceElevated,
            disabledContentColor = colors.textMuted
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isManga) FontWeight.ExtraBold else FontWeight.SemiBold
        )
    }
}
