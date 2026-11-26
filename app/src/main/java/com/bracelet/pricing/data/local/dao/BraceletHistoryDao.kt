package com.bracelet.pricing.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.bracelet.pricing.data.local.entity.BeadItemEntity
import com.bracelet.pricing.data.local.entity.BraceletEntity
import com.bracelet.pricing.data.local.entity.BraceletWithItems
import com.bracelet.pricing.data.local.entity.CharmItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) managing historical bracelet calculation records in table `bracelets`.
 */
@Dao
interface BraceletHistoryDao {

    /**
     * Observes all saved bracelet designs with their child bead and charm line items, ordered by latest update.
     *
     * @return [Flow] stream emitting lists of [BraceletWithItems] relations.
     */
    @Transaction
    @Query("SELECT * FROM bracelets ORDER BY updatedAt DESC")
    fun getAllBracelets(): Flow<List<BraceletWithItems>>

    /**
     * Observes an individual bracelet calculation by its primary key ID.
     *
     * @param id Primary key ID of the bracelet.
     * @return [Flow] stream emitting the [BraceletWithItems] relation, or null.
     */
    @Transaction
    @Query("SELECT * FROM bracelets WHERE id = :id")
    fun getBraceletById(id: Long): Flow<BraceletWithItems?>

    /**
     * Fetches an individual bracelet calculation once asynchronously by ID.
     *
     * @param id Primary key ID of the bracelet.
     * @return The [BraceletWithItems] relation, or null if not found.
     */
    @Transaction
    @Query("SELECT * FROM bracelets WHERE id = :id")
    suspend fun getBraceletByIdOnce(id: Long): BraceletWithItems?

    /**
     * Searches saved calculations filtering by design name or notes.
     *
     * @param query Search query text.
     * @return [Flow] stream emitting matching [BraceletWithItems] lists.
     */
    @Transaction
    @Query("SELECT * FROM bracelets WHERE title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchBracelets(query: String): Flow<List<BraceletWithItems>>

    /**
     * Inserts a parent bracelet record.
     *
     * @param bracelet The [BraceletEntity] to insert.
     * @return Generated primary key ID.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBracelet(bracelet: BraceletEntity): Long

    /**
     * Updates an existing parent bracelet record.
     *
     * @param bracelet The [BraceletEntity] with updated fields.
     */
    @Update
    suspend fun updateBracelet(bracelet: BraceletEntity)

    /**
     * Inserts a list of child bead line items.
     *
     * @param items List of [BeadItemEntity] line items.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeadItems(items: List<BeadItemEntity>)

    /**
     * Inserts a list of child charm line items.
     *
     * @param items List of [CharmItemEntity] line items.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharmItems(items: List<CharmItemEntity>)

    /**
     * Deletes all child bead line items associated with a given calculation ID.
     *
     * @param calculationId Parent bracelet calculation ID.
     */
    @Query("DELETE FROM bead_items WHERE calculationId = :calculationId")
    suspend fun deleteBeadsForCalculation(calculationId: Long)

    /**
     * Deletes all child charm line items associated with a given calculation ID.
     *
     * @param calculationId Parent bracelet calculation ID.
     */
    @Query("DELETE FROM charm_items WHERE calculationId = :calculationId")
    suspend fun deleteCharmsForCalculation(calculationId: Long)

    /**
     * Deletes a parent bracelet entity.
     *
     * @param bracelet The [BraceletEntity] to delete.
     */
    @Delete
    suspend fun deleteBracelet(bracelet: BraceletEntity)

    /**
     * Deletes a bracelet calculation by its primary key ID (cascading to beads and charms).
     *
     * @param id Primary key ID to delete.
     */
    @Query("DELETE FROM bracelets WHERE id = :id")
    suspend fun deleteBraceletById(id: Long)

    /**
     * Transactionally saves a complete calculation including parent header and child items.
     *
     * @param bracelet Parent [BraceletEntity].
     * @param beads List of child [BeadItemEntity] components.
     * @param charms List of child [CharmItemEntity] components.
     * @return The persisted calculation ID.
     */
    @Transaction
    suspend fun saveFullCalculation(
        bracelet: BraceletEntity,
        beads: List<BeadItemEntity>,
        charms: List<CharmItemEntity>
    ): Long {
        val calcId = if (bracelet.id == 0L) {
            insertBracelet(bracelet)
        } else {
            updateBracelet(bracelet)
            deleteBeadsForCalculation(bracelet.id)
            deleteCharmsForCalculation(bracelet.id)
            bracelet.id
        }

        if (beads.isNotEmpty()) {
            val mappedBeads = beads.map { it.copy(id = 0, calculationId = calcId) }
            insertBeadItems(mappedBeads)
        }

        if (charms.isNotEmpty()) {
            val mappedCharms = charms.map { it.copy(id = 0, calculationId = calcId) }
            insertCharmItems(mappedCharms)
        }

        return calcId
    }
}
