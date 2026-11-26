package com.bracelet.pricing.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

/**
 * Unit tests verifying monetary currency formatting (Rand), length formatting (cm/mm),
 * clean numeric input formatting, and locale independence in [CurrencyFormatter].
 */
class CurrencyFormatterTest {

    @Test
    fun testFormatRand() {
        assertEquals("R 45.00", CurrencyFormatter.formatRand(45.0))
        assertEquals("R 1,250.50", CurrencyFormatter.formatRand(1250.50))
        assertEquals("R 0.00", CurrencyFormatter.formatRand(0.0))
    }

    @Test
    fun testFormatCompactRand() {
        assertEquals("R 45", CurrencyFormatter.formatCompactRand(45.0))
        assertEquals("R 1,250", CurrencyFormatter.formatCompactRand(1250.0))
        assertEquals("R 0", CurrencyFormatter.formatCompactRand(0.0))
    }

    @Test
    fun testFormatCm() {
        assertEquals("17.6 cm", CurrencyFormatter.formatCm(17.6))
        assertEquals("0.0 cm", CurrencyFormatter.formatCm(0.0))
    }

    @Test
    fun testFormatMm() {
        assertEquals("176.0 mm", CurrencyFormatter.formatMm(176.0))
        assertEquals("8.0 mm", CurrencyFormatter.formatMm(8.0))
    }

    @Test
    fun testFormatInputNumber() {
        assertEquals("", CurrencyFormatter.formatInputNumber(0.0))
        assertEquals("10", CurrencyFormatter.formatInputNumber(10.0))
        assertEquals("3.5", CurrencyFormatter.formatInputNumber(3.5))
        assertEquals("45.75", CurrencyFormatter.formatInputNumber(45.75))
    }

    @Test
    fun testLocaleDeterministicFormatting() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.FRANCE)
            assertEquals("R 1,250.50", CurrencyFormatter.formatRand(1250.50))
            assertEquals("17.6 cm", CurrencyFormatter.formatCm(17.6))
            assertEquals("4.80m", CurrencyFormatter.formatMeters(4.8))
        } finally {
            Locale.setDefault(original)
        }
    }
}
