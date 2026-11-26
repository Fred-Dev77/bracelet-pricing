package com.bracelet.pricing.util

import com.bracelet.pricing.domain.engine.BraceletSizingEngine
import com.bracelet.pricing.domain.engine.PricingCalculatorEngine
import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.BraceletCalculation
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying [ShareHelper] text generation for [ShareFormat.CUSTOMER_QUOTE]
 * and [ShareFormat.INTERNAL_SPEC_SHEET].
 */
class ShareHelperTest {

    private fun sampleCalculation(): BraceletCalculation {
        val beads = listOf(
            BeadSet(name = "Matte Lava Stone", sizeMm = 8.0, packPrice = 45.0, packQuantity = 48, quantityUsed = 22)
        )
        val charms = listOf(
            CharmItem(name = "Star Charm", finish = "Gold", unitPrice = 15.0, quantityUsed = 1)
        )
        val summary = PricingCalculatorEngine.calculate(
            stringSpoolPrice = 35.0,
            stringSpoolLengthMeters = 5.0,
            stringLengthUsedCm = 28.0,
            beadSets = beads,
            charms = charms,
            includePackaging = true,
            packagingCost = 3.50,
            markupPercent = 100.0,
            roundingMode = RoundingMode.NEXT_R5
        )
        val sizing = BraceletSizingEngine.calculateSizing(beads, charms)
        return BraceletCalculation(
            title = "Midnight Lava Stack",
            notes = "Client: Sarah (SKU-104)",
            includePackaging = true,
            packagingCost = 3.50,
            stringLengthUsedCm = 28.0,
            beadSets = beads,
            charms = charms,
            summary = summary,
            sizing = sizing
        )
    }

    @Test
    fun testCustomerQuoteHidesInternalCostAndProfit() {
        val calc = sampleCalculation()
        val text = ShareHelper.generateQuoteText(calc, ShareFormat.CUSTOMER_QUOTE)

        assertTrue(text.contains("Midnight Lava Stack"))
        assertTrue(text.contains("17.6 cm"))
        assertTrue(text.contains("Medium"))
        assertTrue(text.contains("Matte Lava Stone"))
        assertTrue(text.contains("Star Charm"))
        assertTrue(text.contains("R 85.00"))

        assertFalse("Customer quote must not expose Cost to Make", text.contains("Cost to Make"))
        assertFalse("Customer quote must not expose Profit", text.contains("Profit"))
        assertFalse("Customer quote must not expose Markup", text.contains("Markup"))
        assertFalse("Customer quote must not expose internal notes", text.contains("SKU-104"))
    }

    @Test
    fun testInternalSpecSheetIncludesCostMarkupAndProfit() {
        val calc = sampleCalculation()
        val text = ShareHelper.generateQuoteText(calc, ShareFormat.INTERNAL_SPEC_SHEET)

        assertTrue(text.contains("Internal Spec Sheet"))
        assertTrue(text.contains("SKU-104"))
        assertTrue(text.contains("Cost to Make"))
        assertTrue(text.contains("Markup"))
        assertTrue(text.contains("Retail Selling Price"))
        assertTrue(text.contains("Profit"))
    }
}
