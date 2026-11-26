package com.bracelet.pricing.domain.model

/**
 * Domain entity representing an individual inventory item stored in the stock database.
 *
 * Supports four distinct categories:
 * - [StockCategory.BEAD]: Defined by diameter ([sizeMm]), pack quantity, and material/shape specs.
 * - [StockCategory.CHARM]: Defined by item name, [finish] ("Gold", "Silver", "Other"), and pack dimensions.
 * - [StockCategory.STRING]: Defined by [spoolLengthMeters], spool price, and active roll [remainingMetersOnCurrentSpool].
 * - [StockCategory.PACKAGING]: Defined by name, unit packaging cost, and stock count.
 *
 * @property id Unique primary key in the local database (0 for unpersisted items).
 * @property category The [StockCategory] classification of the inventory item.
 * @property name User-provided title of the item (e.g. "8mm Matte Lava Stone").
 * @property color Color description or stone pattern (used primarily for Beads).
 * @property finish Metallic/material finish selection for Charms ("Gold", "Silver", "Other").
 * @property materialType Raw material type for Beads (e.g. "Natural Stone", "Glass", "Wood").
 * @property shape Geometric shape of the bead (e.g. "Round", "Rondelle", "Heishi").
 * @property sizeMm Diameter of the bead in millimeters (used in linear bracelet sizing calculations).
 * @property quantityInStock Count of full unopened packs/spools/units available in inventory.
 * @property packPrice Purchase cost in South African Rand (R) for the whole pack or spool.
 * @property packQuantity Total number of discrete items per pack (for Beads and Charms).
 * @property unitCost Calculated or manual cost per individual unit/bead/charm in Rand (R).
 * @property notes Optional supplier notes, SKU identifiers, or reordering information.
 * @property spoolLengthMeters Total physical length capacity of a full string spool in meters (e.g. 5.0m, 10.0m).
 * @property remainingMetersOnCurrentSpool Remaining physical length in meters on the currently active/opened spool.
 * @property createdAt Timestamp in milliseconds when the record was initially created.
 * @property updatedAt Timestamp in milliseconds of the last modification.
 */
data class StockItem(
    val id: Long = 0,
    val category: StockCategory = StockCategory.BEAD,
    val name: String = "",
    val color: String = "",
    val finish: String = "Gold",
    val materialType: String = BeadMaterial.NATURAL_STONE.displayName,
    val shape: String = BeadShape.ROUND.displayName,
    val sizeMm: Double = 8.0,
    val quantityInStock: Int = 0,
    val packPrice: Double = 0.0,
    val packQuantity: Int = 1,
    val unitCost: Double = 0.0,
    val notes: String = "",
    val spoolLengthMeters: Double = 10.0,
    val remainingMetersOnCurrentSpool: Double = spoolLengthMeters,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Human-readable display title tailored to the item category.
     *
     * For [StockCategory.STRING], returns [name] if customized, otherwise defaults to the spool length (e.g. "5m Spool").
     * For all other categories, returns [name] with a fallback to "Unnamed [category]".
     */
    val displayName: String
        get() = if (category == StockCategory.STRING) {
            val meters = if (spoolLengthMeters % 1.0 == 0.0) spoolLengthMeters.toInt().toString() else spoolLengthMeters.toString()
            name.ifBlank { "${meters}m Spool" }
        } else {
            name.ifBlank { "Unnamed ${category.displayName}" }
        }

    /**
     * Total physical meters of cord currently available across all in-stock spools including the opened roll.
     *
     * Calculated as: `remainingMetersOnCurrentSpool + ((quantityInStock - 1) * spoolLengthMeters)`.
     */
    val totalAvailableMeters: Double
        get() = if (quantityInStock <= 0) {
            0.0
        } else {
            val remainingOnOpen = if (remainingMetersOnCurrentSpool > 0.0) remainingMetersOnCurrentSpool else spoolLengthMeters
            val fullUnopenedSpools = maxOf(0, quantityInStock - 1)
            remainingOnOpen + (fullUnopenedSpools * spoolLengthMeters)
        }

    /**
     * Calculates the unit cost in Rand (R) based on category rules:
     * - [StockCategory.STRING]: Direct price per full spool.
     * - [StockCategory.PACKAGING]: Direct price per packaging unit.
     * - [StockCategory.BEAD] / [StockCategory.CHARM]: Pack price divided by pack quantity (falling back to [unitCost]).
     */
    val calculatedUnitCost: Double
        get() = when (category) {
            StockCategory.STRING, StockCategory.PACKAGING -> if (packPrice > 0.0) packPrice else unitCost
            else -> if (packPrice > 0.0 && packQuantity > 0) packPrice / packQuantity else maxOf(0.0, unitCost)
        }

    /**
     * Indicates whether the item has reached a category-specific low stock threshold requiring reordering
     * (strictly non-zero; 0 stock is classified under [isOutOfStock]):
     * - Beads: 1 to 20 pcs
     * - Charms: 1 to 3 pcs
     * - Stringing Cord: 1 spool
     * - Packaging: 1 to 5 units
     */
    val isLowStock: Boolean
        get() = when (category) {
            StockCategory.BEAD -> quantityInStock in 1..20
            StockCategory.CHARM -> quantityInStock in 1..3
            StockCategory.STRING -> quantityInStock == 1
            StockCategory.PACKAGING -> quantityInStock in 1..5
            else -> quantityInStock in 1..5
        }

    /**
     * Indicates whether inventory has completely depleted (0 or negative count).
     */
    val isOutOfStock: Boolean
        get() = quantityInStock <= 0
}
