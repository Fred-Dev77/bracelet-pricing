package com.bracelet.pricing.data.repository

import com.bracelet.pricing.data.local.dao.StockDao
import com.bracelet.pricing.data.local.entity.StockItemEntity
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository mediating between the local Room [StockDao] and domain models for inventory management.
 *
 * Handles entity mapping, stock deductions, partial string spool tracking, and search filtering.
 *
 * @property dao Room DAO for stock database operations.
 */
class StockRepository(private val dao: StockDao) {

    /**
     * Observes all inventory stock items as domain models.
     *
     * @return [Flow] stream emitting lists of [StockItem].
     */
    fun getAllStock(): Flow<List<StockItem>> {
        return dao.getAllStock().map { list ->
            list.map { it.toDomainModel() }
        }
    }

    /**
     * Observes inventory stock items filtered by [StockCategory].
     *
     * @param category Target category, or [StockCategory.ALL] for all items.
     * @return [Flow] stream emitting filtered lists of [StockItem].
     */
    fun getStockByCategory(category: StockCategory): Flow<List<StockItem>> {
        return if (category == StockCategory.ALL) {
            getAllStock()
        } else {
            dao.getStockByCategory(category.name).map { list ->
                list.map { it.toDomainModel() }
            }
        }
    }

    /**
     * Searches inventory stock items matching the query text within a given category.
     *
     * @param query Search query text.
     * @param category Target category, defaulting to [StockCategory.ALL].
     * @return [Flow] stream emitting matching [StockItem] lists.
     */
    fun searchStock(query: String, category: StockCategory = StockCategory.ALL): Flow<List<StockItem>> {
        return if (category == StockCategory.ALL) {
            dao.searchStock(query).map { list -> list.map { it.toDomainModel() } }
        } else {
            dao.searchStockByCategory(category.name, query).map { list -> list.map { it.toDomainModel() } }
        }
    }

    /**
     * Observes an individual stock item by its primary key ID.
     *
     * @param id Primary key ID of the item.
     * @return [Flow] stream emitting the [StockItem], or null.
     */
    fun getStockItemById(id: Long): Flow<StockItem?> {
        return dao.getStockById(id).map { it?.toDomainModel() }
    }

    /**
     * Fetches an individual stock item once by its ID without continuous observation.
     *
     * @param id Primary key ID of the item.
     * @return The [StockItem] domain model, or null if not found.
     */
    suspend fun getStockItemByIdOnce(id: Long): StockItem? {
        return dao.getStockByIdOnce(id)?.toDomainModel()
    }

    /**
     * Saves or updates a stock item in the database.
     *
     * @param item The [StockItem] domain model to persist.
     * @return The primary key ID of the persisted record.
     */
    suspend fun saveStockItem(item: StockItem): Long {
        val entity = item.toEntity()
        return if (entity.id == 0L) {
            dao.insertStockItem(entity)
        } else {
            dao.updateStockItem(entity)
            entity.id
        }
    }

    /**
     * Explicitly sets the discrete stock quantity for an item.
     *
     * @param id Primary key ID of the item.
     * @param newQuantity Target non-negative quantity.
     */
    suspend fun updateStockQuantity(id: Long, newQuantity: Int) {
        dao.updateStockQuantity(id, maxOf(0, newQuantity))
    }

    /**
     * Decreases the discrete stock unit count of an item.
     *
     * @param id Primary key ID of the item.
     * @param amount Units to subtract.
     */
    suspend fun decreaseStockQuantity(id: Long, amount: Int) {
        dao.decreaseStockQuantity(id, maxOf(0, amount))
    }

    /**
     * Deducts partial stringing cord usage in centimeters from a cord spool stock item,
     * tracking remaining meters on the active spool and opening new spools upon rollover.
     *
     * @param id Primary key ID of the stringing cord stock item.
     * @param usedCm Length of cord in centimeters consumed by the bracelet.
     */
    suspend fun deductCordUsage(id: Long, usedCm: Double) {
        val entity = dao.getStockByIdOnce(id) ?: return
        if (entity.quantityInStock <= 0 || usedCm <= 0.0) return

        val spoolLen = entity.spoolLengthMeters
        if (spoolLen <= 0.0) return

        var remainingQty = entity.quantityInStock
        var remainingOnActive = if (entity.remainingMetersOnCurrentSpool > 0.0) {
            entity.remainingMetersOnCurrentSpool
        } else {
            spoolLen
        }
        var toDeductMeters = usedCm / 100.0

        while (toDeductMeters > 1e-6 && remainingQty > 0) {
            if (remainingOnActive > toDeductMeters + 1e-6) {
                remainingOnActive -= toDeductMeters
                toDeductMeters = 0.0
            } else {
                toDeductMeters -= remainingOnActive
                remainingQty -= 1
                remainingOnActive = if (remainingQty > 0) spoolLen else 0.0
            }
        }

        val roundedRemaining = kotlin.math.round(maxOf(0.0, remainingOnActive) * 1000.0) / 1000.0
        dao.updateCordSpoolState(id, maxOf(0, remainingQty), roundedRemaining)
    }

    /**
     * Deletes a stock item by its primary key ID.
     *
     * @param id Primary key ID of the item to delete.
     */
    suspend fun deleteStockItem(id: Long) {
        dao.deleteStockItem(id)
    }

    private fun StockItemEntity.toDomainModel(): StockItem {
        val cat = try {
            StockCategory.valueOf(category)
        } catch (_: Exception) {
            StockCategory.BEAD
        }
        return StockItem(
            id = id,
            category = cat,
            name = name,
            color = color,
            finish = finish,
            materialType = materialType,
            shape = shape,
            sizeMm = sizeMm,
            quantityInStock = quantityInStock,
            packPrice = packPrice,
            packQuantity = packQuantity,
            unitCost = unitCost,
            notes = notes,
            spoolLengthMeters = spoolLengthMeters,
            remainingMetersOnCurrentSpool = remainingMetersOnCurrentSpool,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun StockItem.toEntity(): StockItemEntity {
        return StockItemEntity(
            id = id,
            category = category.name,
            name = if (category == StockCategory.STRING && name.isBlank()) displayName else name,
            color = color,
            finish = finish,
            materialType = materialType,
            shape = shape,
            sizeMm = sizeMm,
            quantityInStock = quantityInStock,
            packPrice = packPrice,
            packQuantity = packQuantity,
            unitCost = calculatedUnitCost,
            notes = notes,
            spoolLengthMeters = spoolLengthMeters,
            remainingMetersOnCurrentSpool = remainingMetersOnCurrentSpool,
            createdAt = if (id == 0L) System.currentTimeMillis() else createdAt,
            updatedAt = System.currentTimeMillis()
        )
    }
}
