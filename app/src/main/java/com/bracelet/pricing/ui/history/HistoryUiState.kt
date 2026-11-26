package com.bracelet.pricing.ui.history

import com.bracelet.pricing.domain.model.BraceletCalculation

/**
 * Available sort orders for the Calculation History list.
 */
enum class HistorySortOrder(val label: String) {
    NEWEST("Newest"),
    PRICE_HIGH("Highest Price"),
    NAME_ASC("A–Z")
}

/**
 * Immutable UI state for the Calculation History screen.
 */
data class HistoryUiState(
    val calculations: List<BraceletCalculation> = emptyList(),
    val searchQuery: String = "",
    val sortOrder: HistorySortOrder = HistorySortOrder.NEWEST,
    val pendingDeleteItem: BraceletCalculation? = null,
    val shareTarget: BraceletCalculation? = null,
    val userMessage: String? = null
)
