package com.bracelet.pricing.domain.usecase

import com.bracelet.pricing.data.repository.BraceletRepository
import com.bracelet.pricing.domain.model.BraceletCalculation

/**
 * Use case that saves a bracelet calculation to history and optionally deducts inventory components
 * (beads, charms, and stringing cord spool length) from the stock database.
 *
 * @property repository The underlying [BraceletRepository] instance.
 */
class SaveAndDeductStockUseCase(
    private val repository: BraceletRepository
) {
    /**
     * Persists the given [BraceletCalculation] and optionally updates inventory counts.
     *
     * @param calculation The [BraceletCalculation] domain model to save.
     * @param deductStock True if used beads, charms, and cord length should be deducted from stock.
     * @return [Result] wrapping the newly generated or existing calculation ID on success, or an exception on failure.
     */
    suspend operator fun invoke(
        calculation: BraceletCalculation,
        deductStock: Boolean = true
    ): Result<Long> {
        return try {
            val savedId = repository.saveCalculation(calculation, deductStock = deductStock)
            Result.success(savedId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
