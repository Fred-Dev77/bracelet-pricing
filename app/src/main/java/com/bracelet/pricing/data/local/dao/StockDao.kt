package com.bracelet.pricing.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bracelet.pricing.data.local.entity.StockItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for inventory stock operations in table `stock_items`.
 */
@Dao
interface StockDao {

    /**
     * Observes all inventory records ordered by category and name.
     *
     * @return [Flow] stream emitting lists of [StockItemEntity].
     */
    @Query("SELECT * FROM stock_items ORDER BY category ASC, name ASC")
    fun getAllStock(): Flow<List<StockItemEntity>>

    /**
     * Observes inventory records filtered by category.
     *
     * @param category String name of the category.
     * @return [Flow] stream emitting filtered lists of [StockItemEntity].
     */
    @Query("SELECT * FROM stock_items WHERE category = :category ORDER BY name ASC")
    fun getStockByCategory(category: String): Flow<List<StockItemEntity>>

    /**
     * Observes an individual stock item by its primary key ID.
     *
     * @param id Primary key ID of the item.
     * @return [Flow] stream emitting the [StockItemEntity] or null.
     */
    @Query("SELECT * FROM stock_items WHERE id = :id")
    fun getStockById(id: Long): Flow<StockItemEntity?>

    /**
     * Fetches an individual stock item once by ID without continuous observation.
     *
     * @param id Primary key ID of the item.
     * @return The [StockItemEntity], or null if not found.
     */
    @Query("SELECT * FROM stock_items WHERE id = :id")
    suspend fun getStockByIdOnce(id: Long): StockItemEntity?

    /**
     * Searches all stock items matching a query string across name, color, material, or shape.
     *
     * @param query Search query text.
     * @return [Flow] stream emitting matching [StockItemEntity] lists.
     */
    @Query("SELECT * FROM stock_items WHERE name LIKE '%' || :query || '%' OR color LIKE '%' || :query || '%' OR materialType LIKE '%' || :query || '%' OR shape LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchStock(query: String): Flow<List<StockItemEntity>>

    /**
     * Searches stock items filtered by category.
     *
     * @param category Category name to filter by.
     * @param query Search query text.
     * @return [Flow] stream emitting matching [StockItemEntity] lists.
     */
    @Query("SELECT * FROM stock_items WHERE category = :category AND (name LIKE '%' || :query || '%' OR color LIKE '%' || :query || '%' OR materialType LIKE '%' || :query || '%' OR shape LIKE '%' || :query || '%') ORDER BY name ASC")
    fun searchStockByCategory(category: String, query: String): Flow<List<StockItemEntity>>

    /**
     * Inserts a stock item entity, replacing any existing item with the same primary key.
     *
     * @param item The [StockItemEntity] to insert.
     * @return Generated primary key ID.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockItem(item: StockItemEntity): Long

    /**
     * Inserts a batch of stock items.
     *
     * @param items List of [StockItemEntity] items.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StockItemEntity>)

    /**
     * Updates an existing stock item entity.
     *
     * @param item The [StockItemEntity] with updated values.
     */
    @Update
    suspend fun updateStockItem(item: StockItemEntity)

    /**
     * Updates the discrete stock quantity for an item.
     *
     * @param id Primary key ID of the item.
     * @param newQuantity New discrete stock count.
     * @param updatedAt Timestamp in milliseconds of the update.
     */
    @Query("UPDATE stock_items SET quantityInStock = :newQuantity, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStockQuantity(id: Long, newQuantity: Int, updatedAt: Long = System.currentTimeMillis())

    /**
     * Atomically decreases discrete stock quantity by a specified amount with a lower bound of 0.
     *
     * @param id Primary key ID of the item.
     * @param amount Units to subtract.
     * @param updatedAt Timestamp of update.
     */
    @Query("UPDATE stock_items SET quantityInStock = CASE WHEN quantityInStock >= :amount THEN quantityInStock - :amount ELSE 0 END, updatedAt = :updatedAt WHERE id = :id")
    suspend fun decreaseStockQuantity(id: Long, amount: Int, updatedAt: Long = System.currentTimeMillis())

    /**
     * Updates both the discrete spool count and the remaining meters on the active spool for stringing cord.
     *
     * @param id Primary key ID of the stringing cord stock item.
     * @param newQuantity Number of unopened spools remaining.
     * @param remainingMeters Physical meters left on the currently active spool.
     * @param updatedAt Timestamp of update.
     */
    @Query("UPDATE stock_items SET quantityInStock = :newQuantity, remainingMetersOnCurrentSpool = :remainingMeters, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateCordSpoolState(id: Long, newQuantity: Int, remainingMeters: Double, updatedAt: Long = System.currentTimeMillis())

    /**
     * Deletes a stock item by its primary key ID.
     *
     * @param id Primary key ID of the item to delete.
     */
    @Query("DELETE FROM stock_items WHERE id = :id")
    suspend fun deleteStockItem(id: Long)

    /**
     * Counts the total number of items stored in inventory.
     *
     * @return Total row count.
     */
    @Query("SELECT COUNT(*) FROM stock_items")
    suspend fun getStockCount(): Int
}
