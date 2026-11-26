package com.bracelet.pricing.domain.usecase

import com.bracelet.pricing.data.repository.StockRepository
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import kotlinx.coroutines.flow.Flow

/**
 * Use cases managing inventory stock queries, insertions, quantity adjustments, and partial cord deductions.
 *
 * @property repository The underlying [StockRepository] instance.
 */
class StockUseCases(
    private val repository: StockRepository
) {
    /**
     * Observes all inventory items across all categories.
     *
     * @return [Flow] stream emitting lists of [StockItem] domain models.
     */
    fun getAllStock(): Flow<List<StockItem>> = repository.getAllStock()

    /**
     * Observes inventory items filtered by category.
     *
     * @param category The [StockCategory] to filter by.
     * @return [Flow] stream emitting filtered lists of [StockItem].
     */
    fun getStockByCategory(category: StockCategory): Flow<List<StockItem>> =
        repository.getStockByCategory(category)

    /**
     * Searches inventory items matching the query text within a given category.
     *
     * @param query Search keyword string.
     * @param category Filter category, defaulting to [StockCategory.ALL].
     * @return [Flow] stream emitting matching [StockItem] lists.
     */
    fun searchStock(query: String, category: StockCategory = StockCategory.ALL): Flow<List<StockItem>> =
        repository.searchStock(query, category)

    /**
     * Fetches an inventory item by its primary key ID once without continuous observation.
     *
     * @param id Primary key ID of the stock item.
     * @return The matching [StockItem], or null if not found.
     */
    suspend fun getStockByIdOnce(id: Long): StockItem? = repository.getStockItemByIdOnce(id)

    /**
     * Saves or updates an inventory item.
     *
     * @param item The [StockItem] domain model to save.
     * @return [Result] wrapping the inserted or updated item ID, or validation failure.
     */
    suspend fun saveStockItem(item: StockItem): Result<Long> {
        return try {
            if (item.name.isBlank()) {
                Result.failure(IllegalArgumentException("Item name cannot be empty"))
            } else {
                val id = repository.saveStockItem(item)
                Result.success(id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sets an explicit stock count for an inventory item.
     *
     * @param id Primary key ID of the stock item.
     * @param newQuantity Target non-negative stock count.
     * @return [Result] indicating success or failure.
     */
    suspend fun updateStockQuantity(id: Long, newQuantity: Int): Result<Unit> {
        return try {
            repository.updateStockQuantity(id, newQuantity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Decreases the discrete stock unit count of an inventory item.
     *
     * @param id Primary key ID of the stock item.
     * @param amount Non-negative number of units to deduct.
     * @return [Result] indicating success or failure.
     */
    suspend fun decreaseStockQuantity(id: Long, amount: Int): Result<Unit> {
        return try {
            repository.decreaseStockQuantity(id, amount)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deducts partial stringing cord usage in centimeters from a cord spool stock item,
     * handling multi-spool rollovers and remaining meters tracking.
     *
     * @param id Primary key ID of the stringing cord stock item.
     * @param usedCm Length of cord in centimeters consumed by the bracelet.
     * @return [Result] indicating success or failure.
     */
    suspend fun deductCordUsage(id: Long, usedCm: Double): Result<Unit> {
        return try {
            repository.deductCordUsage(id, usedCm)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes an inventory item by ID.
     *
     * @param id Primary key ID of the item to delete.
     * @return [Result] indicating success or failure.
     */
    suspend fun deleteStockItem(id: Long): Result<Unit> {
        return try {
            repository.deleteStockItem(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
