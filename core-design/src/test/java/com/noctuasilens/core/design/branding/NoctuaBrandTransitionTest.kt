package com.noctuasilens.core.design.branding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoctuaBrandTransitionTest {

    @Test
    fun catalogContainsAllNineOfficialNoctuaAppsWithMetadata() {
        val brands = NoctuaAppBrand.entries
        assertEquals(9, brands.size)
        assertEquals(
            listOf(
                "Centinela",
                "Pluma",
                "Iris",
                "Folio",
                "Vigilia",
                "Cifra",
                "Eco",
                "Susurro",
                "Vuelo"
            ),
            brands.map { it.displayName }
        )
        brands.forEach { brand ->
            assertTrue("${brand.name} tagline must not be blank", brand.tagline.isNotBlank())
            assertTrue(
                "${brand.name} transitionDescription must not be blank",
                brand.transitionDescription.isNotBlank()
            )
        }
    }

    @Test
    fun timelineSegmentClampsAndInterpolatesCorrectly() {
        assertEquals(0f, NoctuaTransitionTimeline.segment(-0.2f, 0.2f, 0.8f), 1e-5f)
        assertEquals(0f, NoctuaTransitionTimeline.segment(0.2f, 0.2f, 0.8f), 1e-5f)
        assertEquals(0.5f, NoctuaTransitionTimeline.segment(0.5f, 0.2f, 0.8f), 1e-5f)
        assertEquals(1f, NoctuaTransitionTimeline.segment(0.8f, 0.2f, 0.8f), 1e-5f)
        assertEquals(1f, NoctuaTransitionTimeline.segment(1.4f, 0.2f, 0.8f), 1e-5f)
        // Degenerate range fallback
        assertEquals(0f, NoctuaTransitionTimeline.segment(0.3f, 0.5f, 0.5f), 1e-5f)
        assertEquals(1f, NoctuaTransitionTimeline.segment(0.5f, 0.5f, 0.5f), 1e-5f)
    }

    @Test
    fun easingCurvesAreBoundedAndMonotonic() {
        val steps = (0..10).map { it / 10f }

        val outValues = steps.map { NoctuaTransitionTimeline.easeOutCubic(it) }
        assertEquals(0f, outValues.first(), 1e-5f)
        assertEquals(1f, outValues.last(), 1e-5f)
        outValues.zipWithNext().forEach { (prev, next) ->
            assertTrue("easeOutCubic must be non-decreasing: $prev -> $next", next >= prev)
        }

        val inOutValues = steps.map { NoctuaTransitionTimeline.easeInOutCubic(it) }
        assertEquals(0f, inOutValues.first(), 1e-5f)
        assertEquals(1f, inOutValues.last(), 1e-5f)
        inOutValues.zipWithNext().forEach { (prev, next) ->
            assertTrue("easeInOutCubic must be non-decreasing: $prev -> $next", next >= prev)
        }

        // Clamping beyond [0, 1]
        assertEquals(0f, NoctuaTransitionTimeline.easeOutCubic(-1f), 1e-5f)
        assertEquals(1f, NoctuaTransitionTimeline.easeOutCubic(2f), 1e-5f)
        assertEquals(0f, NoctuaTransitionTimeline.easeInOutCubic(-1f), 1e-5f)
        assertEquals(1f, NoctuaTransitionTimeline.easeInOutCubic(2f), 1e-5f)
    }

    @Test
    fun lerpClampsFractionAndComputesEndpoints() {
        assertEquals(10f, NoctuaTransitionTimeline.lerp(10f, 30f, -0.5f), 1e-5f)
        assertEquals(10f, NoctuaTransitionTimeline.lerp(10f, 30f, 0f), 1e-5f)
        assertEquals(20f, NoctuaTransitionTimeline.lerp(10f, 30f, 0.5f), 1e-5f)
        assertEquals(30f, NoctuaTransitionTimeline.lerp(10f, 30f, 1f), 1e-5f)
        assertEquals(30f, NoctuaTransitionTimeline.lerp(10f, 30f, 1.5f), 1e-5f)
    }
}
