package com.bracelet.pricing.ui.motion

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying:
 * - All UI motion tokens remain strictly under 300ms
 * - Frequency-of-use adaptive attenuation monotonically tones down repeated actions
 * - Quadratic Bezier arc motion travels along a true non-linear arc
 */
class MotionTokensAndFrequencyTest {

    @Test
    fun testAllUiMotionDurationsStrictlyUnder300Ms() {
        assertTrue(MotionTokens.ANTICIPATION_MS < 300)
        assertTrue(MotionTokens.MICRO_MS < 300)
        assertTrue(MotionTokens.SHORT_MS < 300)
        assertTrue(MotionTokens.MEDIUM_MS < 300)
        assertTrue(MotionTokens.FLOURISH_MS < 300)
        assertTrue(MotionTokens.MAX_UI_DURATION_MS < 300)
        assertTrue(MotionTokens.scaledDuration(MotionTokens.FLOURISH_MS, 1f) < 300)
    }

    @Test
    fun testFrequencyOfUseAttenuatesRepeatedActionsInAdaptiveMode() {
        var now = 10_000L
        val tracker = MotionFrequencyTracker(clockMs = { now })

        val first = tracker.recordAndGetIntensity(MotionAction.STEPPER_TAP, MotionPreference.ADAPTIVE)
        now += 200L
        val second = tracker.recordAndGetIntensity(MotionAction.STEPPER_TAP, MotionPreference.ADAPTIVE)
        now += 200L
        val third = tracker.recordAndGetIntensity(MotionAction.STEPPER_TAP, MotionPreference.ADAPTIVE)
        now += 200L
        val fourth = tracker.recordAndGetIntensity(MotionAction.STEPPER_TAP, MotionPreference.ADAPTIVE)

        assertTrue("Repeated use must smoothly reduce motion intensity ($first -> $second)", second < first)
        assertTrue("Further rapid burst must keep reducing intensity ($second -> $third)", third < second)
        assertTrue("Fourth rapid tap must stay <= third and >= floor", fourth <= third && fourth >= MotionFrequencyTracker.MIN_ADAPTIVE_INTENSITY)
    }

    @Test
    fun testReducedAndSystemScaleZeroOverrideMotion() {
        val tracker = MotionFrequencyTracker()
        assertEquals(
            MotionFrequencyTracker.REDUCED_INTENSITY,
            tracker.recordAndGetIntensity(MotionAction.SAVE_DESIGN, MotionPreference.REDUCED),
            0.0001f
        )
        assertEquals(
            MotionFrequencyTracker.REDUCED_INTENSITY,
            tracker.recordAndGetIntensity(MotionAction.SAVE_DESIGN, MotionPreference.EXPRESSIVE, systemAnimatorScale = 0f),
            0.0001f
        )
    }

    @Test
    fun testArcMotionCurvesAwayFromStraightLine() {
        val start = Offset(0f, 0f)
        val control = Offset(50f, -40f)
        val end = Offset(100f, 0f)

        assertEquals(start, ArcMotion.quadraticBezier(start, control, end, 0f))
        assertEquals(end, ArcMotion.quadraticBezier(start, control, end, 1f))

        val mid = ArcMotion.quadraticBezier(start, control, end, 0.5f)
        assertEquals(50f, mid.x, 0.01f)
        assertEquals(-20f, mid.y, 0.01f) // Curved vertically off the straight line y = 0!
    }
}
