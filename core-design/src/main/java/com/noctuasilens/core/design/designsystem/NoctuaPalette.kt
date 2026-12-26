package com.noctuasilens.core.design.designsystem

import androidx.compose.ui.graphics.Color

/**
 * Strict Noctua Design System (NDS v1) color primitives.
 * Obsidian tonal elevation + single Emerald brand accent + restrained semantics.
 */
object NoctuaPalette {
    // Dark (Obsidian)
    val ObsidianBase = Color(0xFF0A0D10)
    val ObsidianSurface = Color(0xFF11161C)
    val ObsidianElevated = Color(0xFF181F27)
    val HairlineBorder = Color(0x12FFFFFF) // #FFFFFF at 7%
    val SubtleDivider = Color(0x0FFFFFFF)  // #FFFFFF at 6%

    // Brand accent & semantics (Dark)
    val EmeraldPrimary = Color(0xFF10B981)
    val EmeraldSubtle = Color(0x1F10B981)  // EmeraldPrimary at 12%
    val AmberAttention = Color(0xFFE5A93B)
    val CrimsonCritical = Color(0xFFE05252)

    // Ink hierarchy (Dark)
    val InkPrimary = Color(0xFFF3F6F9)
    val InkSecondary = Color(0xFF9AA6B2)
    val InkMuted = Color(0xFF667380)

    // Light counterparts
    val LightBase = Color(0xFFF7F9FB)
    val LightSurface = Color(0xFFFFFFFF)
    val LightElevated = Color(0xFFEEF2F6)
    val LightHairlineBorder = Color(0x140F172A)
    val LightSubtleDivider = Color(0x0F0F172A)

    val EmeraldLight = Color(0xFF047857)
    val EmeraldSubtleLight = Color(0x1A047857)
    val AmberLight = Color(0xFFB45309)
    val CrimsonLight = Color(0xFFB91C1C)

    val InkLightPrimary = Color(0xFF0F172A)
    val InkLightSecondary = Color(0xFF334155)
    val InkLightMuted = Color(0xFF64748B)

    // Manga Personality — Dark inked paper & panels
    val InkPaperDark = Color(0xFF0B0E11)
    val MangaPanelDark = Color(0xFF141A21)
    val MangaElevatedDark = Color(0xFF1C242E)
    val MangaInkStrokeDark = Color(0xFFC8D2DC)
    val MangaDividerDark = Color(0x2EC8D2DC)
    val MangaShadowDark = Color(0xFF2B3742)
    val MangaHalftoneDark = Color(0x0BFFFFFF) // ~4.3%

    // Manga Personality — Light warm archival paper & solid ink
    val InkPaperLight = Color(0xFFF4F1EA)
    val MangaPanelLight = Color(0xFFFAF8F3)
    val MangaElevatedLight = Color(0xFFEBE6DB)
    val MangaInkStrokeLight = Color(0xFF111315)
    val MangaDividerLight = Color(0x33111315)
    val MangaShadowLight = Color(0xFF111315)
    val MangaHalftoneLight = Color(0x0D111315) // ~5%

    val InkWarmPrimary = Color(0xFF111315)
    val InkWarmSecondary = Color(0xFF333A42)
    val InkWarmMuted = Color(0xFF565E68)

    // Tactical Personality — Deep obsidian HUD & dark translucent elevated cards
    val TacticalBaseDark = Color(0xFF09080E)
    val TacticalSurfaceDark = Color(0xFF13111C)
    val TacticalElevatedDark = Color(0xFF1B1828)
    val TacticalDividerDark = Color(0x16FFFFFF)
    val TacticalTrackDark = Color(0xFF232033)
    val TacticalInkPrimary = Color(0xFFF4F6FA)
    val TacticalInkSecondary = Color(0xFFA0A8B8)
    val TacticalInkMuted = Color(0xFF6C7488)

    // Tactical Personality — Light crisp HUD counterpart (WCAG AA)
    val TacticalBaseLight = Color(0xFFF3F4F8)
    val TacticalSurfaceLight = Color(0xFFFFFFFF)
    val TacticalElevatedLight = Color(0xFFE7EAF2)
    val TacticalDividerLight = Color(0x160F172A)
}
