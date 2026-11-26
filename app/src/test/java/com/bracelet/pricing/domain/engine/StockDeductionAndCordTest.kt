package com.bracelet.pricing.domain.engine

import com.bracelet.pricing.data.local.dao.StockDao
import com.bracelet.pricing.data.local.entity.StockItemEntity
import com.bracelet.pricing.data.repository.StockRepository
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Stringing Cord partial length tracking, multi-spool rollover math
 * against the real [StockRepository.deductCordUsage] implementation, and [StockItem] domain properties.
 */
class StockDeductionAndCordTest {

    private class FakeStockDao(initial: List<StockItemEntity> = emptyList()) : StockDao {
        private val items = initial.associateBy { it.id }.toMutableMap()

        override fun getAllStock(): Flow<List<StockItemEntity>> = flowOf(items.values.toList())
        override fun getStockByCategory(category: String): Flow<List<StockItemEntity>> =
            flowOf(items.values.filter { it.category == category })
        override fun getStockById(id: Long): Flow<StockItemEntity?> = flowOf(items[id])
        override suspend fun getStockByIdOnce(id: Long): StockItemEntity? = items[id]
        override fun searchStock(query: String): Flow<List<StockItemEntity>> = flowOf(items.values.toList())
        override fun searchStockByCategory(category: String, query: String): Flow<List<StockItemEntity>> =
            flowOf(items.values.filter { it.category == category })
        override suspend fun insertStockItem(item: StockItemEntity): Long {
            val id = if (item.id == 0L) (items.keys.maxOrNull() ?: 0L) + 1L else item.id
            items[id] = item.copy(id = id)
            return id
        }
        override suspend fun insertAll(items: List<StockItemEntity>) {
            items.forEach { insertStockItem(it) }
        }
        override suspend fun updateStockItem(item: StockItemEntity) {
            items[item.id] = item
        }
        override suspend fun updateStockQuantity(id: Long, newQuantity: Int, updatedAt: Long) {
            items[id]?.let { items[id] = it.copy(quantityInStock = newQuantity, updatedAt = updatedAt) }
        }
        override suspend fun decreaseStockQuantity(id: Long, amount: Int, updatedAt: Long) {
            items[id]?.let {
                items[id] = it.copy(quantityInStock = maxOf(0, it.quantityInStock - amount), updatedAt = updatedAt)
            }
        }
        override suspend fun updateCordSpoolState(id: Long, newQuantity: Int, remainingMeters: Double, updatedAt: Long) {
            items[id]?.let {
                items[id] = it.copy(
                    quantityInStock = newQuantity,
                    remainingMetersOnCurrentSpool = remainingMeters,
                    updatedAt = updatedAt
                )
            }
        }
        override suspend fun deleteStockItem(id: Long) {
            items.remove(id)
        }
        override suspend fun getStockCount(): Int = items.size
    }

    @Test
    fun testPartialCordDeductionViaRepository() = runTest {
        val dao = FakeStockDao(
            listOf(
                StockItemEntity(
                    id = 1L,
                    category = StockCategory.STRING.name,
                    name = "5m Spool",
                    spoolLengthMeters = 5.0,
                    remainingMetersOnCurrentSpool = 5.0,
                    quantityInStock = 1,
                    packPrice = 35.0
                )
            )
        )
        val repo = StockRepository(dao)

        repo.deductCordUsage(1L, 20.0)

        val updated = dao.getStockByIdOnce(1L)!!
        assertEquals(1, updated.quantityInStock)
        assertEquals(4.8, updated.remainingMetersOnCurrentSpool, 0.0001)
    }

    @Test
    fun testMultiSpoolRolloverAcrossMultipleSpools() = runTest {
        val dao = FakeStockDao(
            listOf(
                StockItemEntity(
                    id = 1L,
                    category = StockCategory.STRING.name,
                    name = "5m Spool",
                    spoolLengthMeters = 5.0,
                    remainingMetersOnCurrentSpool = 5.0,
                    quantityInStock = 3
                )
            )
        )
        val repo = StockRepository(dao)

        // Consume 11.20m (1120cm) across 3x 5m spools -> 2 spools depleted, 1 spool left with 3.80m
        repo.deductCordUsage(1L, 1120.0)

        val updated = dao.getStockByIdOnce(1L)!!
        assertEquals(1, updated.quantityInStock)
        assertEquals(3.8, updated.remainingMetersOnCurrentSpool, 0.0001)
    }

    @Test
    fun testZeroStockCordSpoolDoesNotResetToFullLength() = runTest {
        val dao = FakeStockDao(
            listOf(
                StockItemEntity(
                    id = 1L,
                    category = StockCategory.STRING.name,
                    name = "5m Spool",
                    spoolLengthMeters = 5.0,
                    remainingMetersOnCurrentSpool = 0.0,
                    quantityInStock = 0
                )
            )
        )
        val repo = StockRepository(dao)

        repo.deductCordUsage(1L, 30.0)

        val updated = dao.getStockByIdOnce(1L)!!
        assertEquals(0, updated.quantityInStock)
        assertEquals(0.0, updated.remainingMetersOnCurrentSpool, 0.0001)
    }

    @Test
    fun testExactDepletionSetsZeroSpoolsAndZeroMeters() = runTest {
        val dao = FakeStockDao(
            listOf(
                StockItemEntity(
                    id = 1L,
                    category = StockCategory.STRING.name,
                    name = "5m Spool",
                    spoolLengthMeters = 5.0,
                    remainingMetersOnCurrentSpool = 0.30,
                    quantityInStock = 1
                )
            )
        )
        val repo = StockRepository(dao)

        repo.deductCordUsage(1L, 30.0)

        val updated = dao.getStockByIdOnce(1L)!!
        assertEquals(0, updated.quantityInStock)
        assertEquals(0.0, updated.remainingMetersOnCurrentSpool, 0.0001)
    }

    @Test
    fun testTotalAvailableMetersCalculation() {
        val stockItem = StockItem(
            category = StockCategory.STRING,
            spoolLengthMeters = 10.0,
            remainingMetersOnCurrentSpool = 6.50,
            quantityInStock = 3
        )
        assertEquals(26.50, stockItem.totalAvailableMeters, 0.001)
    }

    @Test
    fun testStockItemCustomCordNameAndLowStockFlags() {
        val defaultNamedCord = StockItem(
            category = StockCategory.STRING,
            name = "",
            spoolLengthMeters = 5.0,
            quantityInStock = 0
        )
        assertEquals("5m Spool", defaultNamedCord.displayName)
        assertTrue(defaultNamedCord.isOutOfStock)
        assertFalse("0-stock cord must not also be flagged as lowStock", defaultNamedCord.isLowStock)

        val customNamedCord = StockItem(
            category = StockCategory.STRING,
            name = "0.8mm Clear Elastic",
            spoolLengthMeters = 10.0,
            quantityInStock = 1
        )
        assertEquals("0.8mm Clear Elastic", customNamedCord.displayName)
        assertFalse(customNamedCord.isOutOfStock)
        assertTrue(customNamedCord.isLowStock)
    }

    @Test
    fun testStockItemCalculatedUnitCostRecalculatesWhenPackPriceChanges() {
        val editedBead = StockItem(
            category = StockCategory.BEAD,
            name = "Lava Stone",
            packPrice = 60.0,
            packQuantity = 30,
            unitCost = 1.0 // stale previous unitCost
        )
        assertEquals(2.0, editedBead.calculatedUnitCost, 0.0001)
    }

    @Test
    fun testAlternativeSpoolRecommendation() {
        val currentSpool = StockItem(
            id = 1L,
            category = StockCategory.STRING,
            spoolLengthMeters = 5.0,
            remainingMetersOnCurrentSpool = 0.05,
            quantityInStock = 1
        )

        val alternativeSpool = StockItem(
            id = 2L,
            category = StockCategory.STRING,
            spoolLengthMeters = 10.0,
            remainingMetersOnCurrentSpool = 10.0,
            quantityInStock = 1
        )

        val allInventory = listOf(currentSpool, alternativeSpool)
        val neededM = 0.25

        val suggested = allInventory.firstOrNull { item ->
            item.category == StockCategory.STRING &&
                item.id != currentSpool.id &&
                item.totalAvailableMeters >= neededM
        }

        assertNotNull("Expected alternative 10m spool to be found", suggested)
        assertEquals(2L, suggested!!.id)
        assertEquals("10m Spool", suggested.displayName)
    }
}
