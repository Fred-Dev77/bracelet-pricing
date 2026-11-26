package com.bracelet.pricing.domain.usecase

import com.bracelet.pricing.domain.engine.PricingCalculatorEngine
import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CalculationSummary
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode

/**
 * Use case that encapsulates pricing calculation logic by delegating to [PricingCalculatorEngine].
 */
class CalculatePricingUseCase {

    /**
     * Executes pricing calculation for a bracelet design.
     *
     * @param stringSpoolPrice Total purchase price of the cord spool in Rand.
     * @param stringSpoolLengthMeters Full length of the cord spool in meters.
     * @param stringLengthUsedCm Length of cord used for this bracelet in centimeters.
     * @param beadSets List of [BeadSet] components included in the design.
     * @param charms List of [CharmItem] accents included in the design.
     * @param includePackaging True if retail packaging should be charged.
     * @param packagingCost Cost of packaging unit in Rand.
     * @param markupPercent Profit markup percentage (e.g. 100.0 for 100%).
     * @param roundingMode Selected [RoundingMode] rule for cash rounding.
     * @param customRoundValue Custom step interval used when [roundingMode] is [RoundingMode.CUSTOM_N].
     * @return [CalculationSummary] with sub-costs, selling price, profit, and margin percentages.
     */
    operator fun invoke(
        stringSpoolPrice: Double = 0.0,
        stringSpoolLengthMeters: Double = 0.0,
        stringLengthUsedCm: Double = 0.0,
        beadSets: List<BeadSet>,
        charms: List<CharmItem>,
        includePackaging: Boolean = false,
        packagingCost: Double = 0.0,
        markupPercent: Double = 100.0,
        roundingMode: RoundingMode = RoundingMode.NEXT_R5,
        customRoundValue: Int = 5
    ): CalculationSummary {
        return PricingCalculatorEngine.calculate(
            stringSpoolPrice = stringSpoolPrice,
            stringSpoolLengthMeters = stringSpoolLengthMeters,
            stringLengthUsedCm = stringLengthUsedCm,
            beadSets = beadSets,
            charms = charms,
            includePackaging = includePackaging,
            packagingCost = packagingCost,
            markupPercent = markupPercent,
            roundingMode = roundingMode,
            customRoundValue = customRoundValue
        )
    }
}
