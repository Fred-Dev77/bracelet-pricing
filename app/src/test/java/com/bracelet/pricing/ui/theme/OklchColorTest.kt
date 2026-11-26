package com.bracelet.pricing.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying perceptual OKLCH ↔ sRGB color conversions, dark-mode lightness elevation,
 * and OKLCH gradient interpolation in [OklchColor].
 */
class OklchColorTest {

    @Test
    fun testOklchRoundTripAccuracy() {
        val samples = listOf(
            Color(0xFF7C3AED), // Amethyst
            Color(0xFF059669), // Emerald
            Color(0xFFD63384), // Pastel Pink
            Color(0xFFD4AF37), // Champagne Gold
            Color(0xFF1E293B)  // Dark Slate
        )
        samples.forEach { original ->
            val ok = OklchColor.fromColor(original)
            val reconstructed = OklchColor.toColor(ok.l, ok.c, ok.h, ok.alpha)
            assertEquals(original.red, reconstructed.red, 0.015f)
            assertEquals(original.green, reconstructed.green, 0.015f)
            assertEquals(original.blue, reconstructed.blue, 0.015f)
        }
    }

    @Test
    fun testDarkModeLightnessElevationMonotonicity() {
        val base = OklchColor.toColor(0.18f, 0.024f, 260f)
        val level1 = OklchColor.shiftLightness(base, +0.055f)
        val level2 = OklchColor.shiftLightness(base, +0.105f)

        val l0 = OklchColor.fromColor(base).l
        val l1 = OklchColor.fromColor(level1).l
        val l2 = OklchColor.fromColor(level2).l

        assertTrue("Level 1 must be perceptually lighter than Level 0", l1 > l0 + 0.03f)
        assertTrue("Level 2 must be perceptually lighter than Level 1", l2 > l1 + 0.03f)
    }

    @Test
    fun testOklchGradientStopsPreserveEndpointsAndSampleSmoothly() {
        val from = Color(0xFF7C3AED)
        val to = Color(0xFF059669)
        val stops = OklchColor.sampleGradientStops(listOf(from, to), stepsPerSegment = 6)

        assertEquals(7, stops.size)
        assertEquals(from.red, stops.first().red, 0.01f)
        assertEquals(to.green, stops.last().green, 0.01f)
        // Midpoint should retain healthy chroma (avoiding muddy grey sRGB collapse)
        val midChroma = OklchColor.fromColor(stops[3]).c
        assertTrue("OKLCH midpoint should stay vibrant (chroma=$midChroma)", midChroma > 0.08f)
    }
}
