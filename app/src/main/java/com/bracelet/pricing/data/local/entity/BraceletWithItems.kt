package com.bracelet.pricing.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Room database relation object linking a parent [BraceletEntity] with all child [BeadItemEntity]
 * and [CharmItemEntity] rows using 1-to-many relationships.
 *
 * @property bracelet The parent bracelet header entity.
 * @property beadItems List of child bead components belonging to this bracelet.
 * @property charmItems List of child charm components belonging to this bracelet.
 */
data class BraceletWithItems(
    @Embedded
    val bracelet: BraceletEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "calculationId"
    )
    val beadItems: List<BeadItemEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "calculationId"
    )
    val charmItems: List<CharmItemEntity>
)
