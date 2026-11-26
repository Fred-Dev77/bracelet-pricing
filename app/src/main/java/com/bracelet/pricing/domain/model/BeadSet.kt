package com.bracelet.pricing.domain.model

import java.util.UUID

/**
 * Domain model representing a type or grouping of beads incorporated into a specific bracelet design.
 *
 * Tracks individual bead unit costs derived from bulk pack purchase prices, the quantity of beads used,
 * and optional linkage to an inventory [StockItem] for stock level tracking and auto-deduction.
 *
 * @property id Unique local identifier (UUID) for stable Compose LazyColumn keying and UI state tracking.
 * @property stockItemId Optional foreign key referencing an inventory [StockItem]. Null if unlisted.
 * @property name User-facing title of the bead (e.g. "8mm Matte Black Lava Stone").
 * @property color Color description or mineral pattern (e.g. "Matte Black", "Rose Quartz").
 * @property materialType Raw material classification (e.g. [BeadMaterial.NATURAL_STONE]).
 * @property shape Physical shape profile (e.g. [BeadShape.ROUND]).
 * @property sizeMm Bead diameter in millimeters (used in linear bracelet sizing calculations).
 * @property packPrice Purchase cost in South African Rand (R) for the full pack or strand.
 * @property packQuantity Total number of discrete beads supplied in the full pack.
 * @property quantityUsed Number of beads from this set used in constructing this bracelet.
 * @property availableStock Live count of beads in stock from the linked inventory item, or null if unlinked.
 */
data class BeadSet(
    val id: String = UUID.randomUUID().toString(),
    val stockItemId: Long? = null,
    val name: String = "",
    val color: String = "",
    val materialType: String = BeadMaterial.NATURAL_STONE.displayName,
    val shape: String = BeadShape.ROUND.displayName,
    val sizeMm: Double = 8.0,
    val packPrice: Double = 0.0,
    val packQuantity: Int = 1,
    val quantityUsed: Int = 0,
    val availableStock: Int? = null
) {
    /**
     * Calculated unit cost in Rand per individual bead: `packPrice / packQuantity`.
     * Returns 0.0 if [packQuantity] <= 0 or [packPrice] <= 0.
     */
    val unitCost: Double
        get() = if (packQuantity > 0) packPrice / packQuantity else 0.0

    /**
     * Total cost contribution in Rand for this bead set in the bracelet: `unitCost * quantityUsed`.
     */
    val subtotalCost: Double
        get() = unitCost * quantityUsed

    /**
     * Linear length contribution in millimeters to the bracelet circumference: `sizeMm * quantityUsed`.
     */
    val lengthContributionMm: Double
        get() = sizeMm * quantityUsed

    /**
     * True if the quantity of beads requested exceeds the available quantity in linked stock.
     */
    val hasStockWarning: Boolean
        get() = availableStock != null && quantityUsed > availableStock
}
