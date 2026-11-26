package com.bracelet.pricing.ui.inventory

import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem

/**
 * Immutable UI state for the Stock Inventory screen.
 */
data class InventoryUiState(
    val allStockItems: List<StockItem> = emptyList(),
    val filteredItems: List<StockItem> = emptyList(),
    val selectedCategory: StockCategory = StockCategory.ALL,
    val searchQuery: String = "",
    val lowStockOnly: Boolean = false,
    val isDialogOpen: Boolean = false,
    val currentEditItem: StockItem? = null,
    val pendingDeleteItem: StockItem? = null,
    val userMessage: String? = null
) {
    val totalStockCount: Int
        get() = filteredItems.sumOf { it.quantityInStock }

    val totalStockValue: Double
        get() = filteredItems.sumOf { it.calculatedUnitCost * it.quantityInStock }

    val lowOrOutOfStockCount: Int
        get() = allStockItems.count { it.isLowStock || it.isOutOfStock }
}
