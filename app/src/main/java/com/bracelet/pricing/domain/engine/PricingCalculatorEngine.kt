package com.bracelet.pricing.domain.engine

import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CalculationSummary
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode
import kotlin.math.ceil

/**
 * Pure computational engine responsible for all financial bill-of-materials and pricing calculations.
 *
 * Implements deterministic formulas with safe boundary checks (zero division and NaN protection):
 *
 * 1. **String Cost Ratio**:
 *    $$\text{String Cost} = \frac{\text{Spool Price}}{\text{Spool Length (m)} \times 100} \times \text{Length Used (cm)}$$
 *
 * 2. **Material Total Cost**:
 *    $$\text{Total Cost} = \text{Beads Subtotal} + \text{Charms Subtotal} + \text{String Cost} + \text{Packaging Cost}$$
 *
 * 3. **Unrounded Selling Price**:
 *    $$\text{Unrounded Price} = \text{Total Cost} \times \left(1 + \frac{\text{Markup \%}}{100}\right)$$
 *
 * 4. **Retail Cash Rounding**:
 *    Ceiling snapping according to the selected [RoundingMode].
 */
object PricingCalculatorEngine {

    /**
     * Calculates the pro-rated cost in Rand of stringing cord consumed by a single bracelet.
     *
     * @param spoolPrice Purchase price in Rand for the entire cord roll (e.g. R45.00).
     * @param spoolLengthMeters Total physical length in meters of the full spool (e.g. 10.0m).
     * @param lengthUsedCm Length in centimeters of cord used per bracelet (e.g. 20.0cm, 30.0cm).
     * @return Pro-rated cord cost in Rand, or 0.0 if inputs are invalid or zero.
     */
    fun calculateStringCost(
        spoolPrice: Double,
        spoolLengthMeters: Double,
        lengthUsedCm: Double
    ): Double {
        if (spoolLengthMeters <= 0.0 || spoolPrice <= 0.0 || lengthUsedCm <= 0.0) {
            return 0.0
        }
        val totalCmOnSpool = spoolLengthMeters * 100.0
        return (spoolPrice / totalCmOnSpool) * lengthUsedCm
    }

    /**
     * Executes the comprehensive pricing calculation for a bracelet design.
     *
     * @param stringSpoolPrice Total purchase price of the cord spool in Rand.
     * @param stringSpoolLengthMeters Full length of the cord spool in meters.
     * @param stringLengthUsedCm Length of cord used for this bracelet in centimeters.
     * @param beadSets List of [BeadSet] components included in the bracelet.
     * @param charms List of [CharmItem] accents included in the bracelet.
     * @param includePackaging Flag indicating whether retail packaging should be charged.
     * @param packagingCost Cost of packaging unit in Rand (applied only if [includePackaging] is true).
     * @param markupPercent Desired profit markup percentage (e.g. 100.0 for 100% markup).
     * @param roundingMode Selected [RoundingMode] rule for cash rounding.
     * @param customRoundValue Custom step interval used when [roundingMode] is [RoundingMode.CUSTOM_N].
     * @return Complete [CalculationSummary] with sub-costs, selling price, profit, and margins.
     */
    fun calculate(
        stringSpoolPrice: Double,
        stringSpoolLengthMeters: Double,
        stringLengthUsedCm: Double,
        beadSets: List<BeadSet>,
        charms: List<CharmItem>,
        includePackaging: Boolean,
        packagingCost: Double,
        markupPercent: Double,
        roundingMode: RoundingMode,
        customRoundValue: Int = 5
    ): CalculationSummary {
        val calculatedStringCost = calculateStringCost(
            spoolPrice = stringSpoolPrice,
            spoolLengthMeters = stringSpoolLengthMeters,
            lengthUsedCm = stringLengthUsedCm
        )

        val beadsCost = beadSets.sumOf { it.subtotalCost }
        val charmsCost = charms.sumOf { it.subtotalCost }
        val actualPackagingCost = if (includePackaging) maxOf(0.0, packagingCost) else 0.0

        val totalMaterialCost = beadsCost + charmsCost + calculatedStringCost + actualPackagingCost
        val totalCost = totalMaterialCost

        val markupMultiplier = 1.0 + (maxOf(0.0, markupPercent) / 100.0)
        val unroundedSellingPrice = totalCost * markupMultiplier

        val finalSellingPrice = applyRounding(unroundedSellingPrice, roundingMode, customRoundValue)
        val profit = finalSellingPrice - totalCost
        val profitMarginPercent = if (finalSellingPrice > 0.0) {
            (profit / finalSellingPrice) * 100.0
        } else {
            0.0
        }

        return CalculationSummary(
            beadsCost = beadsCost,
            charmsCost = charmsCost,
            stringCost = calculatedStringCost,
            packagingCost = actualPackagingCost,
            totalMaterialCost = totalMaterialCost,
            totalCost = totalCost,
            markupPercent = markupPercent,
            unroundedSellingPrice = unroundedSellingPrice,
            roundingMode = roundingMode,
            finalSellingPrice = finalSellingPrice,
            profit = profit,
            profitMarginPercent = profitMarginPercent
        )
    }

    /**
     * Applies mathematical rounding rules to a raw selling price.
     *
     * @param price Raw unrounded price in Rand.
     * @param mode Selected [RoundingMode] rule.
     * @param customStep Custom integer step used when [mode] is [RoundingMode.CUSTOM_N].
     * @return Rounded retail price in Rand. Returns 0.0 if [price] is non-positive.
     */
    fun applyRounding(
        price: Double,
        mode: RoundingMode,
        customStep: Int = 5
    ): Double {
        if (price <= 0.0) return 0.0

        return when (mode) {
            RoundingMode.NONE -> price
            RoundingMode.NEXT_R1 -> ceil(price)
            RoundingMode.NEXT_R5 -> {
                val step = 5.0
                ceil(price / step) * step
            }
            RoundingMode.NEXT_R10 -> {
                val step = 10.0
                ceil(price / step) * step
            }
            RoundingMode.CUSTOM_N -> {
                val step = maxOf(1, customStep).toDouble()
                ceil(price / step) * step
            }
        }
    }
}
