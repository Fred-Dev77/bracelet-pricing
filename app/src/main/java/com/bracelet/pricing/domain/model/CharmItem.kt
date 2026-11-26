package com.bracelet.pricing.domain.model

import java.util.UUID

/**
 * Domain model representing an accent charm, pendant, or decorative finding attached to a bracelet.
 *
 * Charms contribute to the financial bill of materials without adding linear threaded length to the string circumference.
 *
 * @property id Unique local identifier (UUID) for stable Compose LazyColumn keying.
 * @property stockItemId Optional foreign key referencing an inventory [StockItem]. Null if unlisted.
 * @property name Title of the charm (e.g. "Silver Star Charm", "Heart Pendant").
 * @property finish Metallic or material finish selection ("Gold", "Silver", "Other").
 * @property unitPrice Purchase price in South African Rand (R) per individual charm.
 * @property quantityUsed Number of identical charms used on this bracelet.
 * @property availableStock Live count of charms in stock from the linked inventory item, or null if unlinked.
 */
data class CharmItem(
    val id: String = UUID.randomUUID().toString(),
    val stockItemId: Long? = null,
    val name: String = "Charm",
    val finish: String = "Gold",
    val unitPrice: Double = 0.0,
    val quantityUsed: Int = 1,
    val availableStock: Int? = null
) {
    /**
     * Total cost contribution in Rand for this charm item: `unitPrice * quantityUsed`.
     */
    val subtotalCost: Double
        get() = unitPrice * quantityUsed

    /**
     * True if the quantity of charms requested exceeds the available quantity in linked stock.
     */
    val hasStockWarning: Boolean
        get() = availableStock != null && quantityUsed > availableStock
}
