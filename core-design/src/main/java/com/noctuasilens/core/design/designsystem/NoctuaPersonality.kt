package com.noctuasilens.core.design.designsystem

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Triple visual personality supported across the Noctua Security ecosystem.
 * All personalities share the active brand/rank accent, clean row hierarchy,
 * tactile haptics, motion physics, and 100% offline bundled typography.
 */
enum class NoctuaPersonality {
    CLASSIC,
    MANGA,
    TACTICAL;

    companion object {
        fun fromStorageValue(raw: String?): NoctuaPersonality =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CLASSIC
    }
}

/**
 * Surface border, hard offset shadow, divider weight, and atmospheric effect settings
 * resolved from the active [NoctuaPersonality].
 */
@Immutable
data class NoctuaSurfaceStyle(
    val borderWidth: Dp,
    val dividerThickness: Dp,
    val shadowOffsetX: Dp,
    val shadowOffsetY: Dp,
    val usesHalftoneBackground: Boolean,
    val panelCornerRadius: Dp,
    val controlCornerRadius: Dp,
    val badgeCornerRadius: Dp,
    val usesRadialGlow: Boolean = false
) {
    val hasHardShadow: Boolean
        get() = shadowOffsetX > 0.dp || shadowOffsetY > 0.dp

    companion object {
        val Classic = NoctuaSurfaceStyle(
            borderWidth = 1.dp,
            dividerThickness = 0.75.dp,
            shadowOffsetX = 0.dp,
            shadowOffsetY = 0.dp,
            usesHalftoneBackground = false,
            panelCornerRadius = 16.dp,
            controlCornerRadius = 10.dp,
            badgeCornerRadius = 6.dp,
            usesRadialGlow = false
        )

        val Manga = NoctuaSurfaceStyle(
            borderWidth = 2.dp,
            dividerThickness = 1.5.dp,
            shadowOffsetX = 3.dp,
            shadowOffsetY = 3.dp,
            usesHalftoneBackground = true,
            panelCornerRadius = 4.dp,
            controlCornerRadius = 2.dp,
            badgeCornerRadius = 2.dp,
            usesRadialGlow = false
        )

        val Tactical = NoctuaSurfaceStyle(
            borderWidth = 1.dp,
            dividerThickness = 0.75.dp,
            shadowOffsetX = 0.dp,
            shadowOffsetY = 0.dp,
            usesHalftoneBackground = false,
            panelCornerRadius = 14.dp,
            controlCornerRadius = 12.dp,
            badgeCornerRadius = 999.dp,
            usesRadialGlow = true
        )
    }
}

val NoctuaMangaShapes = NoctuaShapes(
    surfaceRadius = 4.dp,
    controlRadius = 2.dp,
    indicatorRadius = 2.dp,
    microRadius = 2.dp,
    pillRadius = 2.dp
)

val NoctuaTacticalShapes = NoctuaShapes(
    surfaceRadius = 14.dp,
    controlRadius = 12.dp,
    indicatorRadius = 999.dp,
    microRadius = 999.dp,
    pillRadius = 999.dp
)

val NoctuaMangaMaterialTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.9).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 27.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.05.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.05.sp
    ),
    bodySmall = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.05.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum"
    )
)

val NoctuaMangaTypographyTokens = NoctuaTypographyTokens(
    metricHero = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.9).sp,
        fontFeatureSettings = "tnum"
    ),
    metricValue = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    ),
    monoMetric = TextStyle(
        fontFamily = NoctuaMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum"
    ),
    sectionLabel = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    ),
    rowTitle = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp
    ),
    tabularMeta = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.05.sp,
        fontFeatureSettings = "tnum"
    ),
    materialTypography = NoctuaMangaMaterialTypography
)

val NoctuaTacticalMaterialTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.6).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.05.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp
    ),
    bodySmall = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
        fontFeatureSettings = "tnum"
    )
)

val NoctuaTacticalTypographyTokens = NoctuaTypographyTokens(
    metricHero = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.6).sp,
        fontFeatureSettings = "tnum"
    ),
    metricValue = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp,
        fontFeatureSettings = "tnum"
    ),
    monoMetric = TextStyle(
        fontFamily = NoctuaMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    ),
    sectionLabel = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.0.sp
    ),
    rowTitle = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    tabularMeta = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    ),
    materialTypography = NoctuaTacticalMaterialTypography
)

fun noctuaSurfaceStyleFor(personality: NoctuaPersonality): NoctuaSurfaceStyle = when (personality) {
    NoctuaPersonality.CLASSIC -> NoctuaSurfaceStyle.Classic
    NoctuaPersonality.MANGA -> NoctuaSurfaceStyle.Manga
    NoctuaPersonality.TACTICAL -> NoctuaSurfaceStyle.Tactical
}

fun noctuaShapesFor(personality: NoctuaPersonality): NoctuaShapes = when (personality) {
    NoctuaPersonality.CLASSIC -> NoctuaShapes.Default
    NoctuaPersonality.MANGA -> NoctuaMangaShapes
    NoctuaPersonality.TACTICAL -> NoctuaTacticalShapes
}

fun noctuaTypographyFor(personality: NoctuaPersonality): NoctuaTypographyTokens = when (personality) {
    NoctuaPersonality.CLASSIC -> NoctuaTypographyTokens.Default
    NoctuaPersonality.MANGA -> NoctuaMangaTypographyTokens
    NoctuaPersonality.TACTICAL -> NoctuaTacticalTypographyTokens
}

val LocalNoctuaPersonality = staticCompositionLocalOf { NoctuaPersonality.CLASSIC }
val LocalNoctuaShapes = staticCompositionLocalOf { NoctuaShapes.Default }
val LocalNoctuaTypography = staticCompositionLocalOf { NoctuaTypographyTokens.Default }
val LocalNoctuaSurfaceStyle = staticCompositionLocalOf { NoctuaSurfaceStyle.Classic }
