package com.bracelet.pricing.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room database entity storing a bead component line item belonging to a bracelet calculation.
 *
 * Indexed by `calculationId` and cascading upon parent bracelet deletion.
 *
 * @property id Auto-incrementing primary key ID.
 * @property calculationId Foreign key referencing parent [BraceletEntity.id].
 * @property stockItemId Optional foreign key referencing linked [StockItemEntity.id].
 * @property name Title of the bead.
 * @property color Color description or mineral pattern.
 * @property materialType Bead material classification.
 * @property shape Bead shape classification.
 * @property sizeMm Bead diameter in millimeters.
 * @property packPrice Purchase cost in Rand (R) for the full pack.
 * @property packQuantity Total number of beads per pack.
 * @property quantityUsed Number of beads used in this bracelet.
 */
@Entity(
    tableName = "bead_items",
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
data class BeadItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val calculationId: Long,
    val stockItemId: Long? = null,
    val name: String,
    val color: String = "",
    val materialType: String = "",
    val shape: String = "",
    val sizeMm: Double = 8.0,
    val packPrice: Double = 0.0,
    val packQuantity: Int = 1,
    val quantityUsed: Int = 0
)
