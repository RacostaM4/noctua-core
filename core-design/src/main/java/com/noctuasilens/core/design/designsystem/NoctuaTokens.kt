package com.noctuasilens.core.design.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.core.design.R

/**
 * Bundled 100% offline typefaces for the Noctua Security ecosystem (zero network calls).
 */
val NoctuaDisplayFontFamily = FontFamily(
    Font(R.font.space_grotesk_medium, weight = FontWeight.Medium),
    Font(R.font.space_grotesk_semibold, weight = FontWeight.SemiBold),
    Font(R.font.space_grotesk_bold, weight = FontWeight.Bold)
)

val NoctuaBodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, weight = FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, weight = FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, weight = FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, weight = FontWeight.Bold)
)

val NoctuaMonoFontFamily = FontFamily(
    Font(R.font.space_mono_regular, weight = FontWeight.Normal),
    Font(R.font.space_mono_bold, weight = FontWeight.Bold)
)

/**
 * Typographic discipline: ALL CAPS is permitted only on short labels (<= 3 words).
 */
fun formatNoctuaLabel(text: String): String {
    val trimmed = text.trim()
    val wordCount = trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
    return if (wordCount <= 3) trimmed.uppercase() else trimmed
}

@Immutable
data class NoctuaSpacing(
    val screenHorizontal: Dp = 20.dp,
    val sectionGap: Dp = 28.dp,
    val cardPadding: Dp = 18.dp,
    val rowVertical: Dp = 14.dp,
    val itemGap: Dp = 10.dp
) {
    companion object {
        val Default = NoctuaSpacing()
    }
}

/**
 * Geometric corner-radius hierarchy separating outer containers from inner controls
 * and micro-indicators: 16.dp > 10.dp > 8.dp > 6.dp. Dividers remain straight hairlines.
 */
@Immutable
data class NoctuaShapes(
    val surfaceRadius: Dp = 16.dp,
    val controlRadius: Dp = 10.dp,
    val indicatorRadius: Dp = 8.dp,
    val microRadius: Dp = 6.dp,
    val pillRadius: Dp = 999.dp
) {
    val surface: RoundedCornerShape = RoundedCornerShape(surfaceRadius)
    val control: RoundedCornerShape = RoundedCornerShape(controlRadius)
    val indicator: RoundedCornerShape = RoundedCornerShape(indicatorRadius)
    val micro: RoundedCornerShape = RoundedCornerShape(microRadius)
    val pill: RoundedCornerShape = RoundedCornerShape(pillRadius)

    companion object {
        val Default = NoctuaShapes()
    }
}

@Immutable
data class NoctuaTypographyTokens(
    val metricHero: TextStyle = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.75).sp,
        fontFeatureSettings = "tnum"
    ),
    val metricValue: TextStyle = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    val monoMetric: TextStyle = TextStyle(
        fontFamily = NoctuaMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    ),
    val sectionLabel: TextStyle = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.1.sp
    ),
    val rowTitle: TextStyle = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
    ),
    val tabularMeta: TextStyle = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    ),
    val materialTypography: Typography = NoctuaMaterialTypography
) {
    companion object {
        val Default = NoctuaTypographyTokens()
    }
}

val NoctuaMaterialTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.75).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = NoctuaDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.1).sp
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
        letterSpacing = 0.15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = NoctuaBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
        fontFeatureSettings = "tnum"
    )
)
