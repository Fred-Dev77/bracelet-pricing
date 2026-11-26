package com.bracelet.pricing.domain.model

/**
 * Domain entity representing a complete bracelet design calculation, including its bill of materials,
 * stringing cord specs, retail packaging settings, pricing strategy, and precomputed financial/sizing outcomes.
 *
 * @property id Unique primary key in the history database (0 for unpersisted calculations).
 * @property title User-assigned name for the bracelet design (e.g. "Matte Lava & Quartz Stack").
 * @property notes Optional client names, SKU tags, or custom design instructions.
 * @property createdAt Timestamp in milliseconds when the calculation was originally created.
 * @property updatedAt Timestamp in milliseconds of the last modification.
 * @property stringStockItemId Optional foreign key referencing an inventory [StockItem] for the stringing cord spool.
 * @property stringSpoolPrice Total purchase price in Rand (R) for the full spool of stringing cord.
 * @property stringSpoolLengthMeters Total physical length in meters of the full cord spool (e.g. 5.0m, 10.0m).
 * @property stringLengthUsedCm Linear length in centimeters of cord used per bracelet (e.g. 20.0cm, 30.0cm).
 * @property includePackaging True if retail packaging (pouches, backing cards) should be factored into pricing.
 * @property packagingCost Applied cost of retail packaging in Rand (R).
 * @property markupPercent Configured profit markup percentage (e.g. 100.0 for 100% markup).
 * @property roundingMode Selected [RoundingMode] rule for retail cash rounding.
 * @property customRoundValue Custom step interval used when [roundingMode] is [RoundingMode.CUSTOM_N].
 * @property beadSets List of [BeadSet] components incorporated into the bracelet design.
 * @property charms List of [CharmItem] decorative accents attached to the bracelet.
 * @property summary Cached [CalculationSummary] containing financial totals, markup, and profit margins.
 * @property sizing Cached [SizingResult] containing metric linear circumference and component counts.
 */
data class BraceletCalculation(
    val id: Long = 0,
    val title: String = "Untitled Bracelet",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    // Cord properties
    val stringStockItemId: Long? = null,
    val stringSpoolPrice: Double = 0.0,
    val stringSpoolLengthMeters: Double = 0.0,
    val stringLengthUsedCm: Double = 0.0,
    // Packaging
    val packagingStockItemId: Long? = null,
    val includePackaging: Boolean = false,
    val packagingCost: Double = 0.0,
    // Pricing Strategy
    val markupPercent: Double = 100.0,
    val roundingMode: RoundingMode = RoundingMode.NEXT_R5,
    val customRoundValue: Int = 5,
    // Items
    val beadSets: List<BeadSet> = emptyList(),
    val charms: List<CharmItem> = emptyList(),
    // Computed cached outcomes
    val summary: CalculationSummary? = null,
    val sizing: SizingResult? = null
)
