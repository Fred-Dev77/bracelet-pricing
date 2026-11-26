package com.bracelet.pricing.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Postel's Law forgiving numeric sanitization and multi-token search matching.
 */
class InputSanitizerTest {

    @Test
    fun testSanitizeDecimalHandlesCurrencyUnitsAndCommas() {
        assertEquals("45.50", InputSanitizer.sanitizeDecimal("R 45,50"))
        assertEquals("1250.75", InputSanitizer.sanitizeDecimal("R 1,250.75"))
        assertEquals("25", InputSanitizer.sanitizeDecimal("25 cm"))
        assertEquals("8.5", InputSanitizer.sanitizeDecimal(" 8.5mm "))
        assertEquals("0.8", InputSanitizer.sanitizeDecimal("0,8m"))
        assertEquals("", InputSanitizer.sanitizeDecimal("abc"))
    }

    @Test
    fun testSanitizeIntegerStripsUnits() {
        assertEquals("48", InputSanitizer.sanitizeInteger("48 pcs"))
        assertEquals("20", InputSanitizer.sanitizeInteger(" 20 beads "))
    }

    @Test
    fun testForgivingMultiTokenSearch() {
        assertTrue(
            InputSanitizer.matchesForgivingQuery(
                "8mm lava black",
                "Matte Lava Stone",
                "Matte Black",
                "8mm",
                "Natural Stone"
            )
        )
        assertFalse(
            InputSanitizer.matchesForgivingQuery(
                "10mm lava",
                "Matte Lava Stone",
                "8mm"
            )
        )
        assertTrue(InputSanitizer.matchesForgivingQuery("   ", "Anything"))
    }
}
