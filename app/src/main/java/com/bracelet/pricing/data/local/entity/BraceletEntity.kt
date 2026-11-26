package com.bracelet.pricing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity storing top-level bracelet calculation records in table `bracelets`.
 *
 * @property id Auto-incrementing primary key ID.
 * @property title Name of the bracelet design.
 * @property notes Optional client notes or SKU tags.
 * @property createdAt Timestamp of creation.
 * @property updatedAt Timestamp of last update.
 * @property stringStockItemId Optional foreign key referencing a stringing cord [StockItemEntity].
 * @property stringSpoolPrice Full purchase price of the cord spool in Rand.
 * @property stringSpoolLengthMeters Full length of the cord roll in meters.
 * @property stringLengthUsedCm Length of cord used for this bracelet in centimeters.
 * @property includePackaging True if packaging fee is charged.
 * @property packagingCost Applied packaging cost in Rand.
 * @property markupPercent Profit markup percentage applied over total costs.
 * @property roundingMode Selected rounding rule name.
 * @property customRoundValue Custom step value used for custom rounding.
 */
@Entity(tableName = "bracelets")
data class BraceletEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    // Cord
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
    val roundingMode: String = "NEXT_R5",
    val customRoundValue: Int = 5
)
