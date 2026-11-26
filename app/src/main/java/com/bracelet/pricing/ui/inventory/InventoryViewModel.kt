package com.bracelet.pricing.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.domain.usecase.StockUseCases
import com.bracelet.pricing.util.CurrencyFormatter
import com.bracelet.pricing.util.InputSanitizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing inventory stock search, category & low-stock filtering,
 * quantity adjustments, delete confirmation, and dialog state for the Stock Inventory Screen.
 */
class InventoryViewModel(
    private val stockUseCases: StockUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            stockUseCases.getAllStock().collect { items ->
                _uiState.update { state ->
                    state.copy(
                        allStockItems = items,
                        filteredItems = applyFilters(items, state.selectedCategory, state.searchQuery, state.lowStockOnly)
                    )
                }
            }
        }
    }

    private fun applyFilters(
        items: List<StockItem>,
        category: StockCategory,
        query: String,
        lowStockOnly: Boolean
    ): List<StockItem> {
        return items.filter { item ->
            val matchesCategory = category == StockCategory.ALL || item.category == category
            val matchesLowStock = !lowStockOnly || item.isLowStock || item.isOutOfStock
            val matchesQuery = InputSanitizer.matchesForgivingQuery(
                query,
                item.displayName,
                item.name,
                item.color,
                item.materialType,
                item.shape,
                "${CurrencyFormatter.formatInputNumber(item.sizeMm)}mm",
                item.finish,
                item.notes
            )
            matchesCategory && matchesLowStock && matchesQuery
        }
    }

    fun onCategorySelected(category: StockCategory) {
        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                filteredItems = applyFilters(state.allStockItems, category, state.searchQuery, state.lowStockOnly)
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredItems = applyFilters(state.allStockItems, state.selectedCategory, query, state.lowStockOnly)
            )
        }
    }

    fun onToggleLowStockOnly() {
        _uiState.update { state ->
            val next = !state.lowStockOnly
            state.copy(
                lowStockOnly = next,
                filteredItems = applyFilters(state.allStockItems, state.selectedCategory, state.searchQuery, next)
            )
        }
    }

    fun openAddDialog() {
        _uiState.update { it.copy(isDialogOpen = true, currentEditItem = null) }
    }

    fun openEditDialog(item: StockItem) {
        _uiState.update { it.copy(isDialogOpen = true, currentEditItem = item) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(isDialogOpen = false, currentEditItem = null) }
    }

    fun saveStockItem(item: StockItem) {
        viewModelScope.launch {
            val result = stockUseCases.saveStockItem(item)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isDialogOpen = false,
                            currentEditItem = null,
                            userMessage = "Stock item saved!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(userMessage = "Failed to save: ${err.localizedMessage}") }
                }
            )
        }
    }

    fun incrementStock(item: StockItem) {
        viewModelScope.launch {
            stockUseCases.updateStockQuantity(item.id, item.quantityInStock + 1)
        }
    }

    fun decrementStock(item: StockItem) {
        viewModelScope.launch {
            if (item.quantityInStock > 0) {
                stockUseCases.updateStockQuantity(item.id, item.quantityInStock - 1)
            }
        }
    }

    fun requestDeleteStockItem(item: StockItem) {
        _uiState.update { it.copy(pendingDeleteItem = item) }
    }

    fun cancelDeleteStockItem() {
        _uiState.update { it.copy(pendingDeleteItem = null) }
    }

    fun confirmDeleteStockItem() {
        val target = _uiState.value.pendingDeleteItem ?: return
        _uiState.update { it.copy(pendingDeleteItem = null) }
        viewModelScope.launch {
            val result = stockUseCases.deleteStockItem(target.id)
            result.fold(
                onSuccess = { _uiState.update { it.copy(userMessage = "Removed \"${target.displayName}\"") } },
                onFailure = { err -> _uiState.update { it.copy(userMessage = "Error deleting: ${err.localizedMessage}") } }
            )
        }
    }

    fun dismissUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}

/**
 * Factory for creating [InventoryViewModel] instances.
 */
class InventoryViewModelFactory(
    private val stockUseCases: StockUseCases
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InventoryViewModel::class.java)) {
            return InventoryViewModel(stockUseCases) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
