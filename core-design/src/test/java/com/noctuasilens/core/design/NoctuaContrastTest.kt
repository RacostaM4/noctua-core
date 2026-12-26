package com.noctuasilens.core.design

import androidx.compose.ui.graphics.Color
import com.noctuasilens.core.design.designsystem.NoctuaPalette
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Verifies WCAG 2.1 AA contrast (>= 4.5:1) across every [NoctuaThemeMode] palette.
 */
class NoctuaContrastTest {

    @Test
    fun allThemeModesMeetWcagAaContrast() {
        NoctuaPersonality.entries.forEach { personality ->
            NoctuaThemeMode.entries.forEach { mode ->
                val colors = noctuaColorsFor(mode, personality)
                val tag = "$personality/$mode"

                assertContrastAtLeast(
                    label = "$tag textPrimary on background",
                    foreground = colors.textPrimary,
                    background = colors.background
                )
                assertContrastAtLeast(
                    label = "$tag textPrimary on surface",
                    foreground = colors.textPrimary,
                    background = colors.surface
                )
                assertContrastAtLeast(
                    label = "$tag textPrimary on surfaceElevated",
                    foreground = colors.textPrimary,
                    background = colors.surfaceElevated
                )

                assertContrastAtLeast(
                    label = "$tag textSecondary on background",
                    foreground = colors.textSecondary,
                    background = colors.background
                )
                assertContrastAtLeast(
                    label = "$tag textSecondary on surface",
                    foreground = colors.textSecondary,
                    background = colors.surface
                )
                assertContrastAtLeast(
                    label = "$tag textSecondary on surfaceElevated",
                    foreground = colors.textSecondary,
                    background = colors.surfaceElevated
                )

                assertContrastAtLeast(
                    label = "$tag textMuted on background",
                    foreground = colors.textMuted,
                    background = colors.background,
                    minimumRatio = 3.0
                )
                assertContrastAtLeast(
                    label = "$tag textMuted on surface",
                    foreground = colors.textMuted,
                    background = colors.surface,
                    minimumRatio = 3.0
                )

                assertContrastAtLeast(
                    label = "$tag onPrimary on primary",
                    foreground = colors.onPrimary,
                    background = colors.primary
                )
            }
        }
    }

    @Test
    fun darkPaletteMatchesNdsV1TokensWithoutNeonCyan() {
        val dark = noctuaColorsFor(NoctuaThemeMode.DARK)
        assertEquals(Color(0xFF0A0D10), dark.background)
        assertEquals(Color(0xFF11161C), dark.surface)
        assertEquals(Color(0xFF181F27), dark.surfaceElevated)
        assertEquals(Color(0xFF10B981), dark.primary)
        assertEquals(NoctuaPalette.InkPrimary, dark.textPrimary)
        assertEquals(NoctuaPalette.InkSecondary, dark.textSecondary)
        assertEquals(NoctuaPalette.InkMuted, dark.textMuted)
        assertNotEquals(Color(0xFF38BDF8), dark.primary)
        assertNotEquals(Color(0xFF38BDF8), dark.secondary)
    }

    private fun assertContrastAtLeast(
        label: String,
        foreground: Color,
        background: Color,
        minimumRatio: Double = 4.5
    ) {
        val ratio = contrastRatio(foreground, background)
        assertTrue(
            "$label contrast ratio was $ratio, expected >= $minimumRatio",
            ratio >= minimumRatio
        )
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val lum1 = relativeLuminance(first)
        val lum2 = relativeLuminance(second)
        val lighter = max(lum1, lum2)
        val darker = min(lum1, lum2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        val r = linearizeChannel(color.red.toDouble())
        val g = linearizeChannel(color.green.toDouble())
        val b = linearizeChannel(color.blue.toDouble())
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearizeChannel(channel: Double): Double =
        if (channel <= 0.03928) {
            channel / 12.92
        } else {
            ((channel + 0.055) / 1.055).pow(2.4)
        }
}
