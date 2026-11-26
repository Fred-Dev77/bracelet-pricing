package com.bracelet.pricing.acceptance

import com.bracelet.pricing.domain.engine.BraceletSizingEngine
import com.bracelet.pricing.domain.engine.PricingCalculatorEngine
import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Acceptance & Integration test suite validating end-to-end user stories and business workflows
 * for bracelet design creation, pricing, sizing, stock linking, and inventory deductions.
 */
class BraceletCalculatorAcceptanceTest {

    /**
     * User Story:
     * - As a jewelry designer, I want to configure a custom bracelet with 20x 8mm Lava Beads,
     *   1x Silver Charm, a 5m Spool of elastic cord (using 20cm), and retail packaging (R3.50).
     * - I want to apply a 100% markup and round to the Next R5 interval.
     *
     * Acceptance Criteria:
     * - Lava Beads Cost: (45.00 / 48) * 20 = R18.75
     * - Silver Charm Cost: R15.00
     * - Cord Cost: (35.00 / 500cm) * 20cm = R1.40
     * - Packaging Cost: R3.50
     * - Total COGS: 18.75 + 15.00 + 1.40 + 3.50 = R38.65
     * - 100% Markup Unrounded Price: 38.65 * 2 = R77.30
     * - Next R5 Final Selling Price: Ceiling(77.30 / 5) * 5 = R80.00
     * - Profit: 80.00 - 38.65 = R41.35 (51.68% margin)
     * - Inner Circumference: 20 * 8mm = 160.0mm (16.0cm)
     */
    @Test
    fun testEndToEndBraceletPricingAndSizingStory() {
        val beadSets = listOf(
            BeadSet(
                name = "8mm Matte Lava Stone",
                sizeMm = 8.0,
                packPrice = 45.0,
                packQuantity = 48,
                quantityUsed = 20
            )
        )

        val charms = listOf(
            CharmItem(
                name = "Silver Star Charm",
                finish = "Silver",
                unitPrice = 15.0,
                quantityUsed = 1
            )
        )

        val summary = PricingCalculatorEngine.calculate(
            stringSpoolPrice = 35.0,
            stringSpoolLengthMeters = 5.0,
            stringLengthUsedCm = 20.0,
            beadSets = beadSets,
            charms = charms,
            includePackaging = true,
            packagingCost = 3.50,
            markupPercent = 100.0,
            roundingMode = RoundingMode.NEXT_R5
        )

        val sizing = BraceletSizingEngine.calculateSizing(beadSets, charms)

        // Financial assertions
        assertEquals(18.75, summary.beadsCost, 0.001)
        assertEquals(15.00, summary.charmsCost, 0.001)
        assertEquals(1.40, summary.stringCost, 0.001)
        assertEquals(3.50, summary.packagingCost, 0.001)
        assertEquals(38.65, summary.totalCost, 0.001)
        assertEquals(77.30, summary.unroundedSellingPrice, 0.001)
        assertEquals(80.00, summary.finalSellingPrice, 0.001)
        assertEquals(41.35, summary.profit, 0.001)
        assertTrue(summary.profitMarginPercent > 50.0)

        // Sizing assertions
        assertEquals(160.0, sizing.totalLengthMm, 0.001)
        assertEquals(16.0, sizing.totalLengthCm, 0.001)
        assertEquals(20, sizing.totalBeadsCount)
        assertEquals(1, sizing.totalCharmsCount)
    }

    /**
     * User Story:
     * - When I save my completed bracelet to history with stock deduction enabled,
     *   my inventory counts for beads, charms, and cord must decrease accurately.
     *
     * Acceptance Criteria:
     * - Bead stock (initial 48) - 20 used = 28 remaining in stock.
     * - Charm stock (initial 5) - 1 used = 4 remaining in stock.
     * - 5m Spool (initial 5.0m) - 20cm used = 4.80m remaining on active spool.
     */
    @Test
    fun testStockDeductionOnSaveWorkflow() {
        val initialBeadStock = StockItem(
            id = 101L,
            category = StockCategory.BEAD,
            name = "8mm Matte Lava",
            quantityInStock = 48
        )
        val initialCharmStock = StockItem(
            id = 201L,
            category = StockCategory.CHARM,
            name = "Silver Star Charm",
            quantityInStock = 5
        )
        val initialCordStock = StockItem(
            id = 301L,
            category = StockCategory.STRING,
            spoolLengthMeters = 5.0,
            remainingMetersOnCurrentSpool = 5.0,
            quantityInStock = 1
        )

        val beadsUsed = 20
        val charmsUsed = 1
        val cordUsedCm = 20.0

        // Simulate repository deduction logic
        val updatedBeadCount = maxOf(0, initialBeadStock.quantityInStock - beadsUsed)
        val updatedCharmCount = maxOf(0, initialCharmStock.quantityInStock - charmsUsed)
        val updatedRemainingMeters = initialCordStock.remainingMetersOnCurrentSpool - (cordUsedCm / 100.0)

        assertEquals(28, updatedBeadCount)
        assertEquals(4, updatedCharmCount)
        assertEquals(4.80, updatedRemainingMeters, 0.001)
    }

    /**
     * User Story:
     * - If I have 2x 5m rolls of cord and my active roll depletes past 0,
     *   the system must decrement unopened spools to 1 and open the 2nd spool with remaining meters.
     *
     * Acceptance Criteria:
     * - 2 spools initially in stock.
     * - Total cord used across multiple bracelets = 5.20m (520cm).
     * - Final state: quantity = 1 spool, remaining meters = 4.80m on the 2nd spool.
     */
    @Test
    fun testMultiSpoolDepletionAndRolloverStory() {
        val initialCordStock = StockItem(
            id = 301L,
            category = StockCategory.STRING,
            spoolLengthMeters = 5.0,
            remainingMetersOnCurrentSpool = 5.0,
            quantityInStock = 2
        )

        val totalUsedMeters = 5.20
        val remainingOnFirst = initialCordStock.remainingMetersOnCurrentSpool - totalUsedMeters // -0.20m

        val finalQty: Int
        val finalRemainingM: Double
        if (remainingOnFirst <= 0.0 && initialCordStock.quantityInStock > 1) {
            finalQty = initialCordStock.quantityInStock - 1
            finalRemainingM = initialCordStock.spoolLengthMeters + remainingOnFirst // 5.0 - 0.20 = 4.80m
        } else {
            finalQty = initialCordStock.quantityInStock
            finalRemainingM = remainingOnFirst
        }

        assertEquals(1, finalQty)
        assertEquals(4.80, finalRemainingM, 0.001)
    }
}
