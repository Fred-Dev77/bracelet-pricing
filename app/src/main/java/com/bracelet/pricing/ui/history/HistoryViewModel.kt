package com.bracelet.pricing.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bracelet.pricing.domain.model.BraceletCalculation
import com.bracelet.pricing.domain.usecase.GetHistoryUseCase
import com.bracelet.pricing.util.InputSanitizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing forgiving multi-token search, sorting, share sheet, and safe deletions for the History Screen.
 */
class HistoryViewModel(
    private val getHistoryUseCase: GetHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private var allCalculations: List<BraceletCalculation> = emptyList()

    init {
        viewModelScope.launch {
            getHistoryUseCase().collect { results ->
                allCalculations = results
                _uiState.update { state ->
                    state.copy(calculations = filterAndSort(results, state.searchQuery, state.sortOrder))
                }
            }
        }
    }

    private fun filterAndSort(
        items: List<BraceletCalculation>,
        query: String,
        order: HistorySortOrder
    ): List<BraceletCalculation> {
        val filtered = if (query.isBlank()) {
            items
        } else {
            items.filter { calc ->
                val beadSummary = calc.beadSets.joinToString(" ") { "${it.name} ${it.sizeMm.toInt()}mm ${it.color}" }
                val charmSummary = calc.charms.joinToString(" ") { "${it.name} ${it.finish}" }
                val fitLabel = calc.sizing?.wristFit?.displayName.orEmpty()
                InputSanitizer.matchesForgivingQuery(
                    query,
                    calc.title,
                    calc.notes,
                    beadSummary,
                    charmSummary,
                    fitLabel
                )
            }
        }
        return when (order) {
            HistorySortOrder.NEWEST -> filtered.sortedByDescending { it.updatedAt }
            HistorySortOrder.PRICE_HIGH -> filtered.sortedByDescending { it.summary?.finalSellingPrice ?: 0.0 }
            HistorySortOrder.NAME_ASC -> filtered.sortedBy { it.title.lowercase() }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = newQuery,
                calculations = filterAndSort(allCalculations, newQuery, state.sortOrder)
            )
        }
    }

    fun onSortOrderChange(order: HistorySortOrder) {
        _uiState.update { state ->
            state.copy(
                sortOrder = order,
                calculations = filterAndSort(allCalculations, state.searchQuery, order)
            )
        }
    }

    fun openShareSheet(calculation: BraceletCalculation) {
        _uiState.update { it.copy(shareTarget = calculation) }
    }

    fun dismissShareSheet() {
        _uiState.update { it.copy(shareTarget = null) }
    }

    fun requestDeleteCalculation(calculation: BraceletCalculation) {
        _uiState.update { it.copy(pendingDeleteItem = calculation) }
    }

    fun cancelDeleteCalculation() {
        _uiState.update { it.copy(pendingDeleteItem = null) }
    }

    fun confirmDeleteCalculation() {
        val target = _uiState.value.pendingDeleteItem ?: return
        _uiState.update { it.copy(pendingDeleteItem = null) }
        viewModelScope.launch {
            try {
                getHistoryUseCase.delete(target.id)
                _uiState.update { it.copy(userMessage = "Deleted \"${target.title.ifBlank { "Untitled Bracelet" }}\"") }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to delete: ${e.localizedMessage}") }
            }
        }
    }

    fun showInfoMessage(message: String) {
        _uiState.update { it.copy(userMessage = message) }
    }

    fun dismissUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}

/**
 * Factory for creating [HistoryViewModel] instances.
 */
class HistoryViewModelFactory(
    private val getHistoryUseCase: GetHistoryUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            return HistoryViewModel(getHistoryUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
