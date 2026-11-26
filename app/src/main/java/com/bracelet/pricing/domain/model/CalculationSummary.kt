package com.bracelet.pricing.domain.model

/**
 * Immutable financial summary containing the detailed cost breakdown, markup calculations,
 * and profit margins for a single bracelet design.
 *
 * All financial amounts are measured in South African Rand (R).
 *
 * @property beadsCost Sum of costs of all threaded beads in the bracelet.
 * @property charmsCost Sum of costs of all decorative charms and pendants attached.
 * @property stringCost Pro-rated cost of the stringing cord used based on spool length ratio.
 * @property packagingCost Applied cost of retail packaging (pouches, backing cards, boxes).
 * @property totalMaterialCost Sum of raw materials: `beadsCost + charmsCost + stringCost + packagingCost`.
 * @property totalCost Total direct cost of goods sold (COGS).
 * @property markupPercent Configured markup percentage applied over total cost (e.g. 100.0 for 100% markup).
 * @property unroundedSellingPrice Exact calculated selling price before applying Rand rounding rules.
 * @property roundingMode Selected [RoundingMode] used to round the selling price to practical cash intervals.
 * @property finalSellingPrice Final recommended retail selling price in Rand after rounding.
 * @property profit Net gross profit in Rand: `finalSellingPrice - totalCost`.
 * @property profitMarginPercent Profit margin percentage relative to selling price: `(profit / finalSellingPrice) * 100`.
 */
data class CalculationSummary(
    val beadsCost: Double,
    val charmsCost: Double,
    val stringCost: Double,
    val packagingCost: Double,
    val totalMaterialCost: Double,
    val totalCost: Double,
    val markupPercent: Double,
    val unroundedSellingPrice: Double,
    val roundingMode: RoundingMode,
    val finalSellingPrice: Double,
    val profit: Double,
    val profitMarginPercent: Double
) {
    /**
     * Percentage of final selling price attributable to bead costs.
     */
    val beadsCostPercent: Double
        get() = if (finalSellingPrice > 0.0) (beadsCost / finalSellingPrice) * 100.0 else 0.0

    /**
     * Percentage of final selling price attributable to charm costs.
     */
    val charmsCostPercent: Double
        get() = if (finalSellingPrice > 0.0) (charmsCost / finalSellingPrice) * 100.0 else 0.0

    /**
     * Percentage of final selling price attributable to cord and packaging extras.
     */
    val extrasCostPercent: Double
        get() = if (finalSellingPrice > 0.0) ((stringCost + packagingCost) / finalSellingPrice) * 100.0 else 0.0

    /**
     * Percentage of final selling price representing net profit.
     */
    val profitPercent: Double
        get() = if (finalSellingPrice > 0.0) (profit / finalSellingPrice) * 100.0 else 0.0
}
