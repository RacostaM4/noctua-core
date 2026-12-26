package com.noctuasilens.core.design.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class NoctuaHapticsAndTypographyTest {

    @Test
    fun securityConfirmWaveformSatisfiesSignatureInvariants() {
        val timings = NoctuaHapticPatterns.SECURITY_CONFIRM_TIMINGS
        val amps = NoctuaHapticPatterns.SECURITY_CONFIRM_AMPLITUDES

        assertEquals(timings.size, amps.size)
        assertTrue("Pause must be >= 50ms", NoctuaHapticPatterns.SECURITY_CONFIRM_PAUSE_MS >= 50L)
        assertEquals("Waveform must start at amplitude 0", 0, amps.first())
        assertEquals("Waveform must end at amplitude 0", 0, amps.last())

        val firstPulse = amps[1]
        val secondPulse = amps[3]
        assertTrue("First pulse must be positive", firstPulse > 0)
        assertTrue(
            "Second pulse intensity must be >= 1.4x first pulse (was ${secondPulse.toFloat() / firstPulse})",
            secondPulse.toFloat() / firstPulse >= 1.4f
        )
        assertTrue(
            "Primitive intensity ratio must be >= 1.4x",
            NoctuaHapticPatterns.SECURITY_CONFIRM_SECOND_SCALE /
                NoctuaHapticPatterns.SECURITY_CONFIRM_FIRST_SCALE >= 1.4f
        )
    }

    @Test
    fun subtlePressAndCautionWaveformsStartAndEndAtZero() {
        assertEquals(
            NoctuaHapticPatterns.SUBTLE_PRESS_TIMINGS.size,
            NoctuaHapticPatterns.SUBTLE_PRESS_AMPLITUDES.size
        )
        assertEquals(0, NoctuaHapticPatterns.SUBTLE_PRESS_AMPLITUDES.first())
        assertEquals(0, NoctuaHapticPatterns.SUBTLE_PRESS_AMPLITUDES.last())

        assertEquals(
            NoctuaHapticPatterns.CAUTION_TIMINGS.size,
            NoctuaHapticPatterns.CAUTION_AMPLITUDES.size
        )
        assertEquals(0, NoctuaHapticPatterns.CAUTION_AMPLITUDES.first())
        assertEquals(0, NoctuaHapticPatterns.CAUTION_AMPLITUDES.last())
    }

    @Test
    fun formatNoctuaLabelUppercasesOnlyShortLabels() {
        assertEquals("SEGURIDAD", formatNoctuaLabel("Seguridad"))
        assertEquals("DISPOSITIVO FÍSICO", formatNoctuaLabel("Dispositivo Físico"))
        assertEquals("RED Y PRIVACIDAD", formatNoctuaLabel("Red y Privacidad"))
        assertEquals(
            "Dispositivo Físico y Pantalla",
            formatNoctuaLabel("Dispositivo Físico y Pantalla")
        )
        assertEquals(
            "Apps, Permisos y Navegadores",
            formatNoctuaLabel("Apps, Permisos y Navegadores")
        )
    }

    @Test
    fun shapesMaintainStrictGeometricHierarchy() {
        val shapes = NoctuaShapes.Default
        assertTrue(shapes.surfaceRadius > shapes.controlRadius)
        assertTrue(shapes.controlRadius > shapes.indicatorRadius)
        assertTrue(shapes.indicatorRadius > shapes.microRadius)
        assertEquals(16f, shapes.surfaceRadius.value, 0.001f)
        assertEquals(10f, shapes.controlRadius.value, 0.001f)
        assertEquals(8f, shapes.indicatorRadius.value, 0.001f)
        assertEquals(6f, shapes.microRadius.value, 0.001f)
    }

    @Test
    fun bundledOfflineFontsExistAndAreValidSize() {
        val candidates = listOf(
            File("src/main/res/font"),
            File("core-design/src/main/res/font")
        )
        val fontDir = candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate res/font directory from ${File(".").absolutePath}")

        val expectedFonts = listOf(
            "space_grotesk_medium.ttf",
            "space_grotesk_semibold.ttf",
            "space_grotesk_bold.ttf",
            "plus_jakarta_sans_regular.ttf",
            "plus_jakarta_sans_medium.ttf",
            "plus_jakarta_sans_semibold.ttf",
            "plus_jakarta_sans_bold.ttf",
            "space_mono_regular.ttf",
            "space_mono_bold.ttf"
        )

        expectedFonts.forEach { name ->
            val file = File(fontDir, name)
            assertTrue("Missing font file: ${file.absolutePath}", file.isFile)
            assertTrue("Font file too small (${file.length()} bytes): $name", file.length() > 30_000L)
        }
    }
}
