package com.noctuasilens.core.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.noctuasilens.core.design.designsystem.NoctuaPalette
import com.noctuasilens.core.design.designsystem.NoctuaPersonality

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
 * Semantic color palette for Noctua Security apps (NDS v1).
 * Primary text/surface pairs and [onPrimary]/[primary] satisfy WCAG AA contrast (>= 4.5:1);
 * [textMuted] satisfies SC 1.4.11 metadata/UI contrast (>= 3.0:1).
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
    val danger: Color,
    val subtleDivider: Color = if (isDark) NoctuaPalette.SubtleDivider else NoctuaPalette.LightSubtleDivider,
    val primarySubtle: Color = if (isDark) NoctuaPalette.EmeraldSubtle else NoctuaPalette.EmeraldSubtleLight,
    val hardShadow: Color = if (isDark) NoctuaPalette.MangaShadowDark else NoctuaPalette.MangaShadowLight,
    val halftoneDot: Color = if (isDark) NoctuaPalette.MangaHalftoneDark else NoctuaPalette.MangaHalftoneLight
)

private val DarkPalette = NoctuaColors(
    isDark = true,
    background = NoctuaPalette.ObsidianBase,
    surface = NoctuaPalette.ObsidianSurface,
    surfaceElevated = NoctuaPalette.ObsidianElevated,
    border = NoctuaPalette.HairlineBorder,
    subtleDivider = NoctuaPalette.SubtleDivider,
    primary = NoctuaPalette.EmeraldPrimary,
    primarySubtle = NoctuaPalette.EmeraldSubtle,
    onPrimary = Color(0xFF041510),
    secondary = NoctuaPalette.EmeraldPrimary,
    textPrimary = NoctuaPalette.InkPrimary,
    textSecondary = NoctuaPalette.InkSecondary,
    textMuted = NoctuaPalette.InkMuted,
    success = NoctuaPalette.EmeraldPrimary,
    warning = NoctuaPalette.AmberAttention,
    danger = NoctuaPalette.CrimsonCritical
)

private val LightPalette = NoctuaColors(
    isDark = false,
    background = NoctuaPalette.LightBase,
    surface = NoctuaPalette.LightSurface,
    surfaceElevated = NoctuaPalette.LightElevated,
    border = NoctuaPalette.LightHairlineBorder,
    subtleDivider = NoctuaPalette.LightSubtleDivider,
    primary = NoctuaPalette.EmeraldLight,
    primarySubtle = NoctuaPalette.EmeraldSubtleLight,
    onPrimary = Color.White,
    secondary = NoctuaPalette.EmeraldLight,
    textPrimary = NoctuaPalette.InkLightPrimary,
    textSecondary = NoctuaPalette.InkLightSecondary,
    textMuted = NoctuaPalette.InkLightMuted,
    success = NoctuaPalette.EmeraldLight,
    warning = NoctuaPalette.AmberLight,
    danger = NoctuaPalette.CrimsonLight
)

private val AmoledPalette = NoctuaColors(
    isDark = true,
    background = Color(0xFF000000),
    surface = Color(0xFF0B0F14),
    surfaceElevated = Color(0xFF141B23),
    border = NoctuaPalette.HairlineBorder,
    subtleDivider = NoctuaPalette.SubtleDivider,
    primary = NoctuaPalette.EmeraldPrimary,
    primarySubtle = NoctuaPalette.EmeraldSubtle,
    onPrimary = Color(0xFF041510),
    secondary = NoctuaPalette.EmeraldPrimary,
    textPrimary = NoctuaPalette.InkPrimary,
    textSecondary = NoctuaPalette.InkSecondary,
    textMuted = NoctuaPalette.InkMuted,
    success = NoctuaPalette.EmeraldPrimary,
    warning = NoctuaPalette.AmberAttention,
    danger = NoctuaPalette.CrimsonCritical
)

private val EmeraldPalette = NoctuaColors(
    isDark = true,
    background = Color(0xFF07120F),
    surface = Color(0xFF0D1B16),
    surfaceElevated = Color(0xFF13261F),
    border = Color(0x14FFFFFF),
    subtleDivider = Color(0x10FFFFFF),
    primary = Color(0xFF34D399),
    primarySubtle = Color(0x1F34D399),
    onPrimary = Color(0xFF041510),
    secondary = Color(0xFF34D399),
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFF9ACBB8),
    textMuted = Color(0xFF669482),
    success = Color(0xFF34D399),
    warning = NoctuaPalette.AmberAttention,
    danger = NoctuaPalette.CrimsonCritical
)

private val MangaDarkPalette = DarkPalette.copy(
    background = NoctuaPalette.InkPaperDark,
    surface = NoctuaPalette.MangaPanelDark,
    surfaceElevated = NoctuaPalette.MangaElevatedDark,
    border = NoctuaPalette.MangaInkStrokeDark,
    subtleDivider = NoctuaPalette.MangaDividerDark,
    hardShadow = NoctuaPalette.MangaShadowDark,
    halftoneDot = NoctuaPalette.MangaHalftoneDark
)

private val MangaLightPalette = LightPalette.copy(
    background = NoctuaPalette.InkPaperLight,
    surface = NoctuaPalette.MangaPanelLight,
    surfaceElevated = NoctuaPalette.MangaElevatedLight,
    border = NoctuaPalette.MangaInkStrokeLight,
    subtleDivider = NoctuaPalette.MangaDividerLight,
    textPrimary = NoctuaPalette.InkWarmPrimary,
    textSecondary = NoctuaPalette.InkWarmSecondary,
    textMuted = NoctuaPalette.InkWarmMuted,
    hardShadow = NoctuaPalette.MangaShadowLight,
    halftoneDot = NoctuaPalette.MangaHalftoneLight
)

private val MangaAmoledPalette = AmoledPalette.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0E1319),
    surfaceElevated = Color(0xFF171F29),
    border = NoctuaPalette.MangaInkStrokeDark,
    subtleDivider = NoctuaPalette.MangaDividerDark,
    hardShadow = NoctuaPalette.MangaShadowDark,
    halftoneDot = NoctuaPalette.MangaHalftoneDark
)

private val MangaEmeraldPalette = EmeraldPalette.copy(
    background = Color(0xFF07120F),
    surface = Color(0xFF0F1F19),
    surfaceElevated = Color(0xFF162B23),
    border = Color(0xFFB5DDD0),
    subtleDivider = Color(0x30B5DDD0),
    hardShadow = Color(0xFF1C3A2F),
    halftoneDot = NoctuaPalette.MangaHalftoneDark
)

private val TacticalDarkPalette = DarkPalette.copy(
    background = NoctuaPalette.TacticalBaseDark,
    surface = NoctuaPalette.TacticalSurfaceDark,
    surfaceElevated = NoctuaPalette.TacticalElevatedDark,
    border = NoctuaPalette.EmeraldPrimary.copy(alpha = 0.26f),
    subtleDivider = NoctuaPalette.TacticalDividerDark,
    textPrimary = NoctuaPalette.TacticalInkPrimary,
    textSecondary = NoctuaPalette.TacticalInkSecondary,
    textMuted = NoctuaPalette.TacticalInkMuted
)

private val TacticalLightPalette = LightPalette.copy(
    background = NoctuaPalette.TacticalBaseLight,
    surface = NoctuaPalette.TacticalSurfaceLight,
    surfaceElevated = NoctuaPalette.TacticalElevatedLight,
    border = NoctuaPalette.EmeraldLight.copy(alpha = 0.26f),
    subtleDivider = NoctuaPalette.TacticalDividerLight
)

private val TacticalAmoledPalette = AmoledPalette.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0E0D15),
    surfaceElevated = Color(0xFF171522),
    border = NoctuaPalette.EmeraldPrimary.copy(alpha = 0.28f),
    subtleDivider = NoctuaPalette.TacticalDividerDark,
    textPrimary = NoctuaPalette.TacticalInkPrimary,
    textSecondary = NoctuaPalette.TacticalInkSecondary,
    textMuted = NoctuaPalette.TacticalInkMuted
)

private val TacticalEmeraldPalette = EmeraldPalette.copy(
    background = Color(0xFF060E0C),
    surface = Color(0xFF0D1B17),
    surfaceElevated = Color(0xFF132620),
    border = Color(0xFF34D399).copy(alpha = 0.28f),
    subtleDivider = Color(0x18FFFFFF)
)

/**
 * Returns the WCAG AA verified [NoctuaColors] palette for the given [mode] and [personality].
 */
fun noctuaColorsFor(
    mode: NoctuaThemeMode,
    personality: NoctuaPersonality
): NoctuaColors = when (personality) {
    NoctuaPersonality.CLASSIC -> when (mode) {
        NoctuaThemeMode.DARK -> DarkPalette
        NoctuaThemeMode.LIGHT -> LightPalette
        NoctuaThemeMode.AMOLED -> AmoledPalette
        NoctuaThemeMode.EMERALD -> EmeraldPalette
    }

    NoctuaPersonality.MANGA -> when (mode) {
        NoctuaThemeMode.DARK -> MangaDarkPalette
        NoctuaThemeMode.LIGHT -> MangaLightPalette
        NoctuaThemeMode.AMOLED -> MangaAmoledPalette
        NoctuaThemeMode.EMERALD -> MangaEmeraldPalette
    }

    NoctuaPersonality.TACTICAL -> when (mode) {
        NoctuaThemeMode.DARK -> TacticalDarkPalette
        NoctuaThemeMode.LIGHT -> TacticalLightPalette
        NoctuaThemeMode.AMOLED -> TacticalAmoledPalette
        NoctuaThemeMode.EMERALD -> TacticalEmeraldPalette
    }
}

/**
 * Returns the WCAG AA verified [NoctuaColors] palette for the given [mode] (Classic personality).
 */
fun noctuaColorsFor(mode: NoctuaThemeMode): NoctuaColors =
    noctuaColorsFor(mode, NoctuaPersonality.CLASSIC)

/**
 * Adapts an existing (e.g. app-specific Pro) [NoctuaColors] palette to the active [personality]
 * while preserving the custom brand/rank accent colors intact.
 */
fun NoctuaColors.adaptForPersonality(personality: NoctuaPersonality): NoctuaColors = when (personality) {
    NoctuaPersonality.CLASSIC -> this
    NoctuaPersonality.MANGA -> if (isDark) {
        val isBaseDark = background == NoctuaPalette.ObsidianBase
        copy(
            background = if (isBaseDark) NoctuaPalette.InkPaperDark else background,
            surface = if (isBaseDark) NoctuaPalette.MangaPanelDark else surface,
            surfaceElevated = if (isBaseDark) NoctuaPalette.MangaElevatedDark else surfaceElevated,
            border = NoctuaPalette.MangaInkStrokeDark,
            subtleDivider = NoctuaPalette.MangaDividerDark,
            hardShadow = NoctuaPalette.MangaShadowDark,
            halftoneDot = NoctuaPalette.MangaHalftoneDark
        )
    } else {
        val isBaseLight = background == NoctuaPalette.LightBase
        copy(
            background = if (isBaseLight) NoctuaPalette.InkPaperLight else background,
            surface = if (isBaseLight) NoctuaPalette.MangaPanelLight else surface,
            surfaceElevated = if (isBaseLight) NoctuaPalette.MangaElevatedLight else surfaceElevated,
            border = NoctuaPalette.MangaInkStrokeLight,
            subtleDivider = NoctuaPalette.MangaDividerLight,
            textPrimary = if (isBaseLight) NoctuaPalette.InkWarmPrimary else textPrimary,
            textSecondary = if (isBaseLight) NoctuaPalette.InkWarmSecondary else textSecondary,
            textMuted = if (isBaseLight) NoctuaPalette.InkWarmMuted else textMuted,
            hardShadow = NoctuaPalette.MangaShadowLight,
            halftoneDot = NoctuaPalette.MangaHalftoneLight
        )
    }
    NoctuaPersonality.TACTICAL -> if (isDark) {
        val isBaseDark = background == NoctuaPalette.ObsidianBase
        copy(
            background = if (isBaseDark) NoctuaPalette.TacticalBaseDark else background,
            surface = if (isBaseDark) NoctuaPalette.TacticalSurfaceDark else surface,
            surfaceElevated = if (isBaseDark) NoctuaPalette.TacticalElevatedDark else surfaceElevated,
            border = primary.copy(alpha = 0.26f),
            subtleDivider = NoctuaPalette.TacticalDividerDark,
            textPrimary = if (isBaseDark) NoctuaPalette.TacticalInkPrimary else textPrimary,
            textSecondary = if (isBaseDark) NoctuaPalette.TacticalInkSecondary else textSecondary,
            textMuted = if (isBaseDark) NoctuaPalette.TacticalInkMuted else textMuted
        )
    } else {
        val isBaseLight = background == NoctuaPalette.LightBase
        copy(
            background = if (isBaseLight) NoctuaPalette.TacticalBaseLight else background,
            surface = if (isBaseLight) NoctuaPalette.TacticalSurfaceLight else surface,
            surfaceElevated = if (isBaseLight) NoctuaPalette.TacticalElevatedLight else surfaceElevated,
            border = primary.copy(alpha = 0.28f),
            subtleDivider = NoctuaPalette.TacticalDividerLight
        )
    }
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
