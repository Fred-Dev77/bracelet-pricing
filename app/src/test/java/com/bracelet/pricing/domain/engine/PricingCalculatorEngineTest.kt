package com.bracelet.pricing.domain.engine

import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests verifying financial calculations in [PricingCalculatorEngine].
 *
 * Covers:
 * - Stringing cord ratio formula calculations
 * - Bead and charm subtotal aggregation
 * - Packaging fee inclusion and toggling
 * - Markup multiplier application
 * - All cash [RoundingMode] rules (NONE, NEXT_R1, NEXT_R5, NEXT_R10, CUSTOM_N)
 * - Safe boundary guards against negative inputs and division by zero
 */
class PricingCalculatorEngineTest {

    /**
     * Verifies that stringing cord cost is accurately pro-rated by linear length used over full spool capacity:
     *
     * $$\text{Cord Cost} = \frac{\text{R}45.00}{10.0\text{m} \times 100\text{cm/m}} \times 30\text{cm} = \text{R}1.35$$
     */
    @Test
    fun testStringCostByLengthRatio() {
        val stringCost = PricingCalculatorEngine.calculateStringCost(
            spoolPrice = 45.0,
            spoolLengthMeters = 10.0,
            lengthUsedCm = 30.0
        )
        assertEquals(1.35, stringCost, 0.001)
    }

    /**
     * Verifies that safe fallback values (0.0 cost) are returned when zero spool length or zero usage is provided,
     * preventing `NaN` or `Infinity` exceptions.
     */
    @Test
    fun testStringCostZeroGuards() {
        val zeroLenCost = PricingCalculatorEngine.calculateStringCost(
            spoolPrice = 45.0,
            spoolLengthMeters = 0.0,
            lengthUsedCm = 30.0
        )
        assertEquals(0.0, zeroLenCost, 0.001)

        val zeroUsageCost = PricingCalculatorEngine.calculateStringCost(
            spoolPrice = 45.0,
            spoolLengthMeters = 10.0,
            lengthUsedCm = 0.0
        )
        assertEquals(0.0, zeroUsageCost, 0.001)
    }

    /**
     * Verifies full multi-component pricing including mixed beads, charms, cord, packaging, and 100% markup.
     */
    @Test
    fun testBasicCostCalculationWithStockAndLength() {
        val beadSets = listOf(
            // Pack of 50 beads costs R50 -> R1.00/bead, 10 beads used = R10.00
            BeadSet(packPrice = 50.0, packQuantity = 50, quantityUsed = 10),
            // Pack of 100 beads costs R60 -> R0.60/bead, 10 beads used = R6.00
            BeadSet(packPrice = 60.0, packQuantity = 100, quantityUsed = 10)
        )
        val charms = listOf(
            CharmItem(unitPrice = 15.0, quantityUsed = 1)
        )
        val packagingCost = 3.50

        val summary = PricingCalculatorEngine.calculate(
            stringSpoolPrice = 45.0,
            stringSpoolLengthMeters = 10.0,
            stringLengthUsedCm = 30.0,
            beadSets = beadSets,
            charms = charms,
            includePackaging = true,
            packagingCost = packagingCost,
            markupPercent = 100.0,
            roundingMode = RoundingMode.NONE
        )

        // String cost: 1.35
        assertEquals(1.35, summary.stringCost, 0.001)
        // Total beads cost: 10.0 + 6.0 = 16.00
        assertEquals(16.0, summary.beadsCost, 0.001)
        // Total charms cost: 15.00
        assertEquals(15.0, summary.charmsCost, 0.001)
        // Total material cost: 1.35 + 16.0 + 15.0 + 3.50 = 35.85
        assertEquals(35.85, summary.totalMaterialCost, 0.001)
        assertEquals(35.85, summary.totalCost, 0.001)
        // Markup 100%: 35.85 * 2.0 = 71.70
        assertEquals(71.70, summary.unroundedSellingPrice, 0.001)
        assertEquals(71.70, summary.finalSellingPrice, 0.001)
        // Profit: 71.70 - 35.85 = 35.85 (50% margin)
        assertEquals(35.85, summary.profit, 0.001)
        assertEquals(50.0, summary.profitMarginPercent, 0.001)
    }

    /**
     * Verifies that when the packaging switch is disabled, packaging cost is omitted (R0.00).
     */
    @Test
    fun testPackagingToggleOff() {
        val beadSets = listOf(
            BeadSet(packPrice = 50.0, packQuantity = 50, quantityUsed = 10)
        )

        val summary = PricingCalculatorEngine.calculate(
            stringSpoolPrice = 45.0,
            stringSpoolLengthMeters = 10.0,
            stringLengthUsedCm = 30.0,
            beadSets = beadSets,
            charms = emptyList(),
            includePackaging = false,
            packagingCost = 3.50,
            markupPercent = 100.0,
            roundingMode = RoundingMode.NONE
        )

        assertEquals(0.0, summary.packagingCost, 0.001)
        // Beads 10.00 + Cord 1.35 = 11.35
        assertEquals(11.35, summary.totalCost, 0.001)
    }

    /**
     * Verifies ceiling snapping behaviors across all supported [RoundingMode] strategies.
     */
    @Test
    fun testRoundingModes() {
        val rawPrice = 34.20

        val exact = PricingCalculatorEngine.applyRounding(rawPrice, RoundingMode.NONE)
        assertEquals(34.20, exact, 0.001)

        val nextR1 = PricingCalculatorEngine.applyRounding(rawPrice, RoundingMode.NEXT_R1)
        assertEquals(35.0, nextR1, 0.001)

        val nextR5 = PricingCalculatorEngine.applyRounding(rawPrice, RoundingMode.NEXT_R5)
        assertEquals(35.0, nextR5, 0.001)

        val nextR10 = PricingCalculatorEngine.applyRounding(rawPrice, RoundingMode.NEXT_R10)
        assertEquals(40.0, nextR10, 0.001)

        val customR20 = PricingCalculatorEngine.applyRounding(rawPrice, RoundingMode.CUSTOM_N, customStep = 20)
        assertEquals(40.0, customR20, 0.001)

        val customR50 = PricingCalculatorEngine.applyRounding(rawPrice, RoundingMode.CUSTOM_N, customStep = 50)
        assertEquals(50.0, customR50, 0.001)
    }

    /**
     * Verifies that non-positive prices round safely to 0.0 without errors.
     */
    @Test
    fun testRoundingZeroPrice() {
        val zeroRounded = PricingCalculatorEngine.applyRounding(0.0, RoundingMode.NEXT_R5)
        assertEquals(0.0, zeroRounded, 0.001)

        val negativeRounded = PricingCalculatorEngine.applyRounding(-10.0, RoundingMode.NEXT_R10)
        assertEquals(0.0, negativeRounded, 0.001)
    }
}
