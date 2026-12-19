package com.noctuasilens.core.design

import androidx.compose.ui.graphics.Color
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
        NoctuaThemeMode.entries.forEach { mode ->
            val colors = noctuaColorsFor(mode)

            assertContrastAtLeast(
                label = "$mode textPrimary on background",
                foreground = colors.textPrimary,
                background = colors.background
            )
            assertContrastAtLeast(
                label = "$mode textPrimary on surface",
                foreground = colors.textPrimary,
                background = colors.surface
            )
            assertContrastAtLeast(
                label = "$mode textPrimary on surfaceElevated",
                foreground = colors.textPrimary,
                background = colors.surfaceElevated
            )

            assertContrastAtLeast(
                label = "$mode textSecondary on background",
                foreground = colors.textSecondary,
                background = colors.background
            )
            assertContrastAtLeast(
                label = "$mode textSecondary on surface",
                foreground = colors.textSecondary,
                background = colors.surface
            )
            assertContrastAtLeast(
                label = "$mode textSecondary on surfaceElevated",
                foreground = colors.textSecondary,
                background = colors.surfaceElevated
            )

            assertContrastAtLeast(
                label = "$mode textMuted on background",
                foreground = colors.textMuted,
                background = colors.background
            )
            assertContrastAtLeast(
                label = "$mode textMuted on surface",
                foreground = colors.textMuted,
                background = colors.surface
            )

            assertContrastAtLeast(
                label = "$mode onPrimary on primary",
                foreground = colors.onPrimary,
                background = colors.primary
            )
        }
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
