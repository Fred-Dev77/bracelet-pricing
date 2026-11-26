package com.bracelet.pricing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity storing raw inventory records in table `stock_items`.
 *
 * @property id Auto-incrementing primary key ID.
 * @property category Category string matching [com.bracelet.pricing.domain.model.StockCategory] name.
 * @property name Title of the item.
 * @property color Color description or mineral pattern.
 * @property finish Metallic/material finish selection for Charms ("Gold", "Silver", "Other").
 * @property materialType Bead material classification.
 * @property shape Bead shape classification.
 * @property sizeMm Bead diameter in millimeters.
 * @property quantityInStock Count of full unopened packs/spools/units in stock.
 * @property packPrice Purchase cost in Rand (R) for the full pack or spool.
 * @property packQuantity Number of discrete units per pack.
 * @property unitCost Cost in Rand per individual unit.
 * @property notes Supplier SKU, notes, or vendor details.
 * @property spoolLengthMeters Total physical length in meters of a full string spool.
 * @property remainingMetersOnCurrentSpool Remaining length in meters on the active opened spool.
 * @property createdAt Timestamp in milliseconds of initial creation.
 * @property updatedAt Timestamp in milliseconds of latest modification.
 */
@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String,
    val name: String,
    val color: String = "",
    val finish: String = "Gold",
    val materialType: String = "",
    val shape: String = "",
    val sizeMm: Double = 8.0,
    val quantityInStock: Int = 0,
    val packPrice: Double = 0.0,
    val packQuantity: Int = 1,
    val unitCost: Double = 0.0,
    val notes: String = "",
    val spoolLengthMeters: Double = 10.0,
    val remainingMetersOnCurrentSpool: Double = 10.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
