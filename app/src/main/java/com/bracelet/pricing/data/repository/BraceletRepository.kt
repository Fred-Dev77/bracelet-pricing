package com.bracelet.pricing.data.repository

import com.bracelet.pricing.data.local.dao.BraceletHistoryDao
import com.bracelet.pricing.data.local.dao.StockDao
import com.bracelet.pricing.data.local.entity.BeadItemEntity
import com.bracelet.pricing.data.local.entity.BraceletEntity
import com.bracelet.pricing.data.local.entity.BraceletWithItems
import com.bracelet.pricing.data.local.entity.CharmItemEntity
import com.bracelet.pricing.domain.engine.BraceletSizingEngine
import com.bracelet.pricing.domain.engine.PricingCalculatorEngine
import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.BraceletCalculation
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository responsible for persisting and retrieving bracelet design calculations,
 * and orchestrating automated stock deductions (beads, charms, and partial string cord usage).
 *
 * @property dao Room DAO for historical bracelet records.
 * @property stockDao Optional Room DAO for deducting inventory components.
 * @property stockRepository Optional [StockRepository] for complex cord partial deductions.
 */
class BraceletRepository(
    private val dao: BraceletHistoryDao,
    private val stockDao: StockDao? = null,
    private val stockRepository: StockRepository? = null
) {

    /**
     * Observes all saved bracelet designs as domain models ordered by latest update.
     *
     * @return [Flow] stream emitting lists of [BraceletCalculation].
     */
    fun getAllCalculations(): Flow<List<BraceletCalculation>> {
        return dao.getAllBracelets().map { list ->
            list.map { it.toDomainModel() }
        }
    }

    /**
     * Searches saved calculations by title or notes.
     *
     * @param query Search query text.
     * @return [Flow] stream emitting matching [BraceletCalculation] lists.
     */
    fun searchCalculations(query: String): Flow<List<BraceletCalculation>> {
        return dao.searchBracelets(query).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    /**
     * Observes an individual calculation by its primary key ID.
     *
     * @param id Primary key ID.
     * @return [Flow] stream emitting the [BraceletCalculation], or null.
     */
    fun getCalculationById(id: Long): Flow<BraceletCalculation?> {
        return dao.getBraceletById(id).map { it?.toDomainModel() }
    }

    /**
     * Fetches an individual calculation once by ID.
     *
     * @param id Primary key ID.
     * @return The [BraceletCalculation] domain model, or null if not found.
     */
    suspend fun getCalculationByIdOnce(id: Long): BraceletCalculation? {
        return dao.getBraceletByIdOnce(id)?.toDomainModel()
    }

    /**
     * Persists a full bracelet calculation and optionally deducts used beads, charms, and cord from stock.
     *
     * @param calculation The [BraceletCalculation] to save.
     * @param deductStock True if used items should be subtracted from inventory.
     * @return Primary key ID of the persisted record.
     */
    suspend fun saveCalculation(calculation: BraceletCalculation, deductStock: Boolean = false): Long {
        val summary = calculation.summary ?: PricingCalculatorEngine.calculate(
            stringSpoolPrice = calculation.stringSpoolPrice,
            stringSpoolLengthMeters = calculation.stringSpoolLengthMeters,
            stringLengthUsedCm = calculation.stringLengthUsedCm,
            beadSets = calculation.beadSets,
            charms = calculation.charms,
            includePackaging = calculation.includePackaging,
            packagingCost = calculation.packagingCost,
            markupPercent = calculation.markupPercent,
            roundingMode = calculation.roundingMode,
            customRoundValue = calculation.customRoundValue
        )

        val sizing = calculation.sizing ?: BraceletSizingEngine.calculateSizing(
            beadSets = calculation.beadSets,
            charms = calculation.charms
        )

        val entity = BraceletEntity(
            id = calculation.id,
            title = calculation.title.ifBlank { "Untitled Bracelet" },
            notes = calculation.notes,
            createdAt = if (calculation.id == 0L) System.currentTimeMillis() else calculation.createdAt,
            updatedAt = System.currentTimeMillis(),
            stringStockItemId = calculation.stringStockItemId,
            stringSpoolPrice = calculation.stringSpoolPrice,
            stringSpoolLengthMeters = calculation.stringSpoolLengthMeters,
            stringLengthUsedCm = calculation.stringLengthUsedCm,
            packagingStockItemId = calculation.packagingStockItemId,
            includePackaging = calculation.includePackaging,
            packagingCost = maxOf(0.0, calculation.packagingCost),
            markupPercent = summary.markupPercent,
            roundingMode = summary.roundingMode.name,
            customRoundValue = calculation.customRoundValue
        )

        val beadEntities = calculation.beadSets.map { bead ->
            BeadItemEntity(
                id = 0,
                calculationId = calculation.id,
                stockItemId = bead.stockItemId,
                name = bead.name,
                color = bead.color,
                materialType = bead.materialType,
                shape = bead.shape,
                sizeMm = bead.sizeMm,
                packPrice = bead.packPrice,
                packQuantity = bead.packQuantity,
                quantityUsed = bead.quantityUsed
            )
        }

        val charmEntities = calculation.charms.map { charm ->
            CharmItemEntity(
                id = 0,
                calculationId = calculation.id,
                stockItemId = charm.stockItemId,
                name = charm.name,
                finish = charm.finish,
                unitPrice = charm.unitPrice,
                quantityUsed = charm.quantityUsed
            )
        }

        val savedId = dao.saveFullCalculation(entity, beadEntities, charmEntities)

        // If requested, deduct used items from inventory stock
        if (deductStock) {
            // 1. Deduct beads, charms, and packaging
            if (stockDao != null) {
                for (bead in calculation.beadSets) {
                    bead.stockItemId?.let { sId ->
                        if (bead.quantityUsed > 0) {
                            stockDao.decreaseStockQuantity(sId, bead.quantityUsed)
                        }
                    }
                }
                for (charm in calculation.charms) {
                    charm.stockItemId?.let { sId ->
                        if (charm.quantityUsed > 0) {
                            stockDao.decreaseStockQuantity(sId, charm.quantityUsed)
                        }
                    }
                }
                if (calculation.includePackaging) {
                    calculation.packagingStockItemId?.let { pkgId ->
                        stockDao.decreaseStockQuantity(pkgId, 1)
                    }
                }
            }

            // 2. Deduct stringing cord partial usage in centimeters
            if (stockRepository != null && calculation.stringStockItemId != null && calculation.stringLengthUsedCm > 0) {
                stockRepository.deductCordUsage(calculation.stringStockItemId, calculation.stringLengthUsedCm)
            }
        }

        return savedId
    }

    /**
     * Deletes a saved bracelet calculation by ID.
     *
     * @param id Primary key ID to delete.
     */
    suspend fun deleteCalculation(id: Long) {
        dao.deleteBraceletById(id)
    }

    private fun BraceletWithItems.toDomainModel(): BraceletCalculation {
        val beads = beadItems.map { b ->
            BeadSet(
                id = b.id.toString(),
                stockItemId = b.stockItemId,
                name = b.name,
                color = b.color,
                materialType = b.materialType,
                shape = b.shape,
                sizeMm = b.sizeMm,
                packPrice = b.packPrice,
                packQuantity = b.packQuantity,
                quantityUsed = b.quantityUsed
            )
        }

        val charms = charmItems.map { c ->
            CharmItem(
                id = c.id.toString(),
                stockItemId = c.stockItemId,
                name = c.name,
                finish = c.finish,
                unitPrice = c.unitPrice,
                quantityUsed = c.quantityUsed
            )
        }

        val roundingMode = try {
            RoundingMode.valueOf(bracelet.roundingMode)
        } catch (_: Exception) {
            RoundingMode.NONE
        }

        val summary = PricingCalculatorEngine.calculate(
            stringSpoolPrice = bracelet.stringSpoolPrice,
            stringSpoolLengthMeters = bracelet.stringSpoolLengthMeters,
            stringLengthUsedCm = bracelet.stringLengthUsedCm,
            beadSets = beads,
            charms = charms,
            includePackaging = bracelet.includePackaging,
            packagingCost = bracelet.packagingCost,
            markupPercent = bracelet.markupPercent,
            roundingMode = roundingMode,
            customRoundValue = bracelet.customRoundValue
        )

        val sizing = BraceletSizingEngine.calculateSizing(
            beadSets = beads,
            charms = charms
        )

        return BraceletCalculation(
            id = bracelet.id,
            title = bracelet.title,
            notes = bracelet.notes,
            createdAt = bracelet.createdAt,
            updatedAt = bracelet.updatedAt,
            stringStockItemId = bracelet.stringStockItemId,
            stringSpoolPrice = bracelet.stringSpoolPrice,
            stringSpoolLengthMeters = bracelet.stringSpoolLengthMeters,
            stringLengthUsedCm = bracelet.stringLengthUsedCm,
            packagingStockItemId = bracelet.packagingStockItemId,
            includePackaging = bracelet.includePackaging,
            packagingCost = bracelet.packagingCost,
            markupPercent = bracelet.markupPercent,
            roundingMode = roundingMode,
            customRoundValue = bracelet.customRoundValue,
            beadSets = beads,
            charms = charms,
            summary = summary,
            sizing = sizing
        )
    }
}
