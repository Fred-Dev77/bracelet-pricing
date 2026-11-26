package com.bracelet.pricing.ui.theme

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests verifying concentric corner radius math in [ConcentricGeometry].
 */
class ConcentricGeometryTest {

    @Test
    fun testConcentricRadiusSubtractsPadding() {
        assertEquals(14.dp, ConcentricGeometry.innerRadius(outerRadius = 24.dp, padding = 10.dp))
        assertEquals(10.dp, ConcentricGeometry.innerRadius(outerRadius = 18.dp, padding = 8.dp))
    }

    @Test
    fun testZeroOuterRadiusPreservedForPixelArt() {
        assertEquals(0.dp, ConcentricGeometry.innerRadius(outerRadius = 0.dp, padding = 10.dp))
    }

    @Test
    fun testSmallOuterRadiusClampsSafely() {
        assertEquals(4.dp, ConcentricGeometry.innerRadius(outerRadius = 8.dp, padding = 10.dp))
        assertEquals(3.dp, ConcentricGeometry.innerRadius(outerRadius = 3.dp, padding = 10.dp))
    }
}
