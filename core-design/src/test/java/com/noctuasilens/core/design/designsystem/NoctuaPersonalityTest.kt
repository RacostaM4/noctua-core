package com.noctuasilens.core.design.designsystem

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.noctuasilens.core.design.NoctuaColors
import com.noctuasilens.core.design.NoctuaThemeMode
import com.noctuasilens.core.design.adaptForPersonality
import com.noctuasilens.core.design.noctuaColorsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoctuaPersonalityTest {

    @Test
    fun fromStorageValueDefaultsToClassicSafely() {
        assertEquals(NoctuaPersonality.CLASSIC, NoctuaPersonality.fromStorageValue(null))
        assertEquals(NoctuaPersonality.CLASSIC, NoctuaPersonality.fromStorageValue(""))
        assertEquals(NoctuaPersonality.CLASSIC, NoctuaPersonality.fromStorageValue("unknown"))
        assertEquals(NoctuaPersonality.CLASSIC, NoctuaPersonality.fromStorageValue("classic"))
        assertEquals(NoctuaPersonality.MANGA, NoctuaPersonality.fromStorageValue("MANGA"))
        assertEquals(NoctuaPersonality.MANGA, NoctuaPersonality.fromStorageValue("manga"))
        assertEquals(NoctuaPersonality.TACTICAL, NoctuaPersonality.fromStorageValue("TACTICAL"))
        assertEquals(NoctuaPersonality.TACTICAL, NoctuaPersonality.fromStorageValue("tactical"))
    }

    @Test
    fun surfaceStyleDistinguishesClassicMangaAndTacticalGeometry() {
        val classic = noctuaSurfaceStyleFor(NoctuaPersonality.CLASSIC)
        val manga = noctuaSurfaceStyleFor(NoctuaPersonality.MANGA)
        val tactical = noctuaSurfaceStyleFor(NoctuaPersonality.TACTICAL)

        assertEquals(1f, classic.borderWidth.value, 0.001f)
        assertEquals(0f, classic.shadowOffsetX.value, 0.001f)
        assertFalse(classic.hasHardShadow)
        assertFalse(classic.usesHalftoneBackground)
        assertFalse(classic.usesRadialGlow)

        assertEquals(2f, manga.borderWidth.value, 0.001f)
        assertEquals(3f, manga.shadowOffsetX.value, 0.001f)
        assertTrue(manga.hasHardShadow)
        assertTrue(manga.usesHalftoneBackground)
        assertFalse(manga.usesRadialGlow)

        assertEquals(1f, tactical.borderWidth.value, 0.001f)
        assertEquals(0f, tactical.shadowOffsetX.value, 0.001f)
        assertFalse(tactical.hasHardShadow)
        assertFalse(tactical.usesHalftoneBackground)
        assertTrue(tactical.usesRadialGlow)
        assertEquals(14f, tactical.panelCornerRadius.value, 0.001f)
        assertEquals(12f, tactical.controlCornerRadius.value, 0.001f)
    }

    @Test
    fun mangaAndTacticalShapesAndTypographyFollowDiscipline() {
        val mangaShapes = noctuaShapesFor(NoctuaPersonality.MANGA)
        assertEquals(4f, mangaShapes.surfaceRadius.value, 0.001f)
        assertEquals(2f, mangaShapes.controlRadius.value, 0.001f)
        assertEquals(2f, mangaShapes.microRadius.value, 0.001f)

        val tacticalShapes = noctuaShapesFor(NoctuaPersonality.TACTICAL)
        assertEquals(14f, tacticalShapes.surfaceRadius.value, 0.001f)
        assertEquals(12f, tacticalShapes.controlRadius.value, 0.001f)
        assertEquals(999f, tacticalShapes.pillRadius.value, 0.001f)

        val mangaType = noctuaTypographyFor(NoctuaPersonality.MANGA)
        assertEquals(FontWeight.ExtraBold, mangaType.metricHero.fontWeight)
        assertEquals(FontWeight.ExtraBold, mangaType.metricValue.fontWeight)
        assertTrue(mangaType.sectionLabel.fontSize.value >= 11f)
        assertTrue(mangaType.materialTypography.labelSmall.fontSize.value >= 11f)
        assertTrue(mangaType.materialTypography.bodyLarge.fontSize.value >= 15f)

        val tacticalType = noctuaTypographyFor(NoctuaPersonality.TACTICAL)
        assertEquals(38f, tacticalType.metricHero.fontSize.value, 0.001f)
        assertTrue(tacticalType.materialTypography.labelSmall.fontSize.value >= 11f)
        assertTrue(tacticalType.materialTypography.bodyLarge.fontSize.value >= 15f)
    }

    @Test
    fun adaptForPersonalityPreservesProAccentsInMangaAndTactical() {
        val goldAccent = Color(0xFFD4AF37)
        val proTheme = NoctuaColors(
            isDark = true,
            background = Color(0xFF0B0A08),
            surface = Color(0xFF15120E),
            surfaceElevated = Color(0xFF1E1A14),
            border = Color(0x14FFFFFF),
            primary = goldAccent,
            onPrimary = Color(0xFF1A1204),
            secondary = goldAccent,
            textPrimary = Color(0xFFFAF6EE),
            textSecondary = Color(0xFFBBAE97),
            textMuted = Color(0xFF847864),
            success = NoctuaPalette.EmeraldPrimary,
            warning = NoctuaPalette.AmberAttention,
            danger = NoctuaPalette.CrimsonCritical
        )

        val mangaPro = proTheme.adaptForPersonality(NoctuaPersonality.MANGA)
        assertEquals(goldAccent, mangaPro.primary)
        assertEquals(Color(0xFF0B0A08), mangaPro.background)
        assertEquals(NoctuaPalette.MangaInkStrokeDark, mangaPro.border)
        assertEquals(NoctuaPalette.MangaShadowDark, mangaPro.hardShadow)

        val tacticalPro = proTheme.adaptForPersonality(NoctuaPersonality.TACTICAL)
        assertEquals(goldAccent, tacticalPro.primary)
        assertEquals(goldAccent.copy(alpha = 0.26f), tacticalPro.border)

        val darkClassic = noctuaColorsFor(NoctuaThemeMode.DARK, NoctuaPersonality.CLASSIC)
        val darkManga = noctuaColorsFor(NoctuaThemeMode.DARK, NoctuaPersonality.MANGA)
        val darkTactical = noctuaColorsFor(NoctuaThemeMode.DARK, NoctuaPersonality.TACTICAL)
        assertEquals(NoctuaPalette.EmeraldPrimary, darkClassic.primary)
        assertEquals(NoctuaPalette.EmeraldPrimary, darkManga.primary)
        assertEquals(NoctuaPalette.EmeraldPrimary, darkTactical.primary)
    }

    @Test
    fun spotlightControllerTransitionsCleanly() {
        val controller = NoctuaSpotlightController()
        assertFalse(controller.isActive)
        assertNull(controller.activeStepIndex)

        controller.registerTarget("a", Rect(0f, 0f, 100f, 50f))
        assertEquals(Rect(0f, 0f, 100f, 50f), controller.targetBounds("a"))

        controller.start()
        assertTrue(controller.isActive)
        assertEquals(0, controller.activeStepIndex)

        controller.previous()
        assertEquals(0, controller.activeStepIndex)

        assertFalse(controller.next(totalSteps = 3))
        assertEquals(1, controller.activeStepIndex)

        assertFalse(controller.next(totalSteps = 3))
        assertEquals(2, controller.activeStepIndex)

        assertTrue(controller.next(totalSteps = 3))
        assertFalse(controller.isActive)
        assertNull(controller.activeStepIndex)

        controller.start()
        controller.dismiss()
        assertFalse(controller.isActive)
    }
}
