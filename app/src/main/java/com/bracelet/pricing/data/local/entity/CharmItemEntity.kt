package com.bracelet.pricing.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room database entity storing a charm finding line item belonging to a bracelet calculation.
 *
 * Cascades upon parent bracelet deletion.
 *
 * @property id Auto-incrementing primary key ID.
 * @property calculationId Foreign key referencing parent [BraceletEntity.id].
 * @property stockItemId Optional foreign key referencing linked [StockItemEntity.id].
 * @property name Title of the charm.
 * @property finish Metallic/material finish ("Gold", "Silver", "Other").
 * @property unitPrice Purchase price in Rand (R) per individual charm.
 * @property quantityUsed Number of identical charms used on this bracelet.
 */
@Entity(
    tableName = "charm_items",
    foreignKeys = [
        ForeignKey(
            entity = BraceletEntity::class,
            parentColumns = ["id"],
            childColumns = ["calculationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["calculationId"])]
)
data class CharmItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val calculationId: Long,
    val stockItemId: Long? = null,
    val name: String,
    val finish: String = "Gold",
    val unitPrice: Double = 0.0,
    val quantityUsed: Int = 1
)
