package com.noctuasilens.core.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Available visual themes across the Noctua Security ecosystem.
 */
enum class NoctuaThemeMode {
    DARK,
    LIGHT,
    AMOLED,
    EMERALD
}

/**
 * Semantic color palette for Noctua Security apps.
 * All text/surface pairs and [onPrimary]/[primary] satisfy WCAG AA contrast (>= 4.5:1).
 */
@Immutable
data class NoctuaColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

private val DarkPalette = NoctuaColors(
    isDark = true,
    background = Color(0xFF0C1116),
    surface = Color(0xFF111822),
    surfaceElevated = Color(0xFF182230),
    border = Color(0xFF263344),
    primary = Color(0xFF10B981),
    onPrimary = Color(0xFF041510),
    secondary = Color(0xFF38BDF8),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFFCBD5E1),
    textMuted = Color(0xFF94A3B8),
    success = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444)
)

private val LightPalette = NoctuaColors(
    isDark = false,
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF1F5F9),
    border = Color(0xFFCBD5E1),
    primary = Color(0xFF047857),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0369A1),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF334155),
    textMuted = Color(0xFF475569),
    success = Color(0xFF047857),
    warning = Color(0xFFB45309),
    danger = Color(0xFFB91C1C)
)

private val AmoledPalette = NoctuaColors(
    isDark = true,
    background = Color(0xFF000000),
    surface = Color(0xFF0B1017),
    surfaceElevated = Color(0xFF141D29),
    border = Color(0xFF1F2937),
    primary = Color(0xFF10B981),
    onPrimary = Color(0xFF041510),
    secondary = Color(0xFF38BDF8),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFFCBD5E1),
    textMuted = Color(0xFF94A3B8),
    success = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444)
)

private val EmeraldPalette = NoctuaColors(
    isDark = true,
    background = Color(0xFF071310),
    surface = Color(0xFF0D1F1A),
    surfaceElevated = Color(0xFF132B24),
    border = Color(0xFF1E3F35),
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF041510),
    secondary = Color(0xFF38BDF8),
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFFA7F3D0),
    textMuted = Color(0xFF6EE7B7),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

/**
 * Returns the WCAG AA verified [NoctuaColors] palette for the given [mode].
 */
fun noctuaColorsFor(mode: NoctuaThemeMode): NoctuaColors = when (mode) {
    NoctuaThemeMode.DARK -> DarkPalette
    NoctuaThemeMode.LIGHT -> LightPalette
    NoctuaThemeMode.AMOLED -> AmoledPalette
    NoctuaThemeMode.EMERALD -> EmeraldPalette
}

/**
 * Maps this [NoctuaColors] instance to a Material 3 [ColorScheme].
 */
fun NoctuaColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        onSecondary = onPrimary,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = textSecondary,
        outline = border,
        error = danger,
        onError = onPrimary
    )
} else {
    lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        onSecondary = onPrimary,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = textSecondary,
        outline = border,
        error = danger,
        onError = onPrimary
    )
}
