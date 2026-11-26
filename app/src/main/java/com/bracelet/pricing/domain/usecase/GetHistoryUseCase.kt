package com.bracelet.pricing.domain.usecase

import com.bracelet.pricing.data.repository.BraceletRepository
import com.bracelet.pricing.domain.model.BraceletCalculation
import kotlinx.coroutines.flow.Flow

/**
 * Use case managing retrieval of saved historical bracelet calculations.
 *
 * @property repository The underlying [BraceletRepository] data source.
 */
class GetHistoryUseCase(
    private val repository: BraceletRepository
) {
    /**
     * Observes all saved bracelet designs ordered by latest update timestamp.
     *
     * @return [Flow] stream emitting lists of [BraceletCalculation] domain models.
     */
    operator fun invoke(): Flow<List<BraceletCalculation>> = repository.getAllCalculations()

    /**
     * Searches saved calculations filtering by design name or notes.
     *
     * @param query Search query string.
     * @return [Flow] stream emitting matching [BraceletCalculation] lists.
     */
    fun search(query: String): Flow<List<BraceletCalculation>> = repository.searchCalculations(query)

    /**
     * Observes an individual calculation by its primary key ID.
     *
     * @param id Primary key ID of the bracelet calculation.
     * @return [Flow] stream emitting the calculation or null if not found.
     */
    fun getById(id: Long): Flow<BraceletCalculation?> = repository.getCalculationById(id)

    /**
     * Retrieves an individual calculation once asynchronously without continuous observation.
     *
     * @param id Primary key ID of the bracelet calculation.
     * @return The [BraceletCalculation] domain model, or null if not found.
     */
    suspend fun getByIdOnce(id: Long): BraceletCalculation? = repository.getCalculationByIdOnce(id)

    /**
     * Deletes a saved calculation from the database.
     *
     * @param id Primary key ID of the calculation to delete.
     */
    suspend fun delete(id: Long) = repository.deleteCalculation(id)
}
