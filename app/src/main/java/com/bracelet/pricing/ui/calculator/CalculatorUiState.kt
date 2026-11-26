package com.bracelet.pricing.ui.calculator

import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CalculationSummary
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode
import com.bracelet.pricing.domain.model.SizingResult
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.util.CurrencyFormatter

/**
 * Immutable state model holding all reactive state for the Bracelet Calculator Screen.
 */
data class CalculatorUiState(
    val calculationId: Long = 0,
    val title: String = "",
    val notes: String = "",
    // String cord
    val stringStockItemId: Long? = null,
    val stringSpoolPriceInput: String = "",
    val stringSpoolLengthMetersInput: String = "",
    val stringLengthUsedCmInput: String = "",
    // Packaging
    val packagingStockItemId: Long? = null,
    val includePackaging: Boolean = false,
    val packagingCostInput: String = "",
    // Bead sets & Charms
    val beadSets: List<BeadSet> = emptyList(),
    val charms: List<CharmItem> = emptyList(),
    // Markup & Rounding
    val markupPercent: Double = 100.0,
    val roundingMode: RoundingMode = RoundingMode.NEXT_R5,
    val customRoundValue: Int = 5,
    // Calculated outcomes
    val summary: CalculationSummary? = null,
    val sizing: SizingResult? = null,
    // Stock Picker BottomSheet
    val showStockPicker: Boolean = false,
    val stockPickerTargetIndex: Int = -1,
    val stockPickerCategory: StockCategory = StockCategory.BEAD,
    val allStockItems: List<StockItem> = emptyList(),
    // Quick Add to Stock Dialog from Calculator
    val quickAddStockItem: StockItem? = null,
    val quickAddTargetBeadIndex: Int = -1,
    val quickAddTargetCharmIndex: Int = -1,
    val quickAddTargetString: Boolean = false,
    // Transient UI events
    val isSaving: Boolean = false,
    val saveFlourishTrigger: Int = 0,
    val cordHighlightTrigger: Int = 0,
    val saveSuccessMessage: String? = null,
    val errorMessage: String? = null
) {
    /**
     * Resolves the linked stringing cord [StockItem] from [allStockItems] using [stringStockItemId].
     */
    val linkedStringStockItem: StockItem?
        get() = stringStockItemId?.let { sId -> allStockItems.firstOrNull { it.id == sId } }

    /**
     * Resolves the linked packaging [StockItem] from [allStockItems] using [packagingStockItemId].
     */
    val linkedPackagingStockItem: StockItem?
        get() = packagingStockItemId?.let { pId -> allStockItems.firstOrNull { it.id == pId } }

    /**
     * True if at least one component (bead, charm, cord, or active packaging) is linked to inventory stock.
     */
    val hasAnyLinkedStock: Boolean
        get() = beadSets.any { it.stockItemId != null && it.quantityUsed > 0 } ||
            charms.any { it.stockItemId != null && it.quantityUsed > 0 } ||
            (stringStockItemId != null && (stringLengthUsedCmInput.toDoubleOrNull() ?: 0.0) > 0.0) ||
            (includePackaging && packagingStockItemId != null)

    /**
     * True if the form contains user-entered data that would be lost on Reset.
     */
    val hasUnsavedContent: Boolean
        get() = title.isNotBlank() ||
            notes.isNotBlank() ||
            beadSets.isNotEmpty() ||
            charms.isNotEmpty() ||
            stringSpoolPriceInput.isNotBlank() ||
            stringLengthUsedCmInput.isNotBlank() ||
            (includePackaging && packagingCostInput.isNotBlank())

    /**
     * Finds an alternative stringing cord spool in inventory with sufficient length if the current spool stock is insufficient.
     */
    val suggestedAlternativeSpool: StockItem?
        get() {
            val neededM = (stringLengthUsedCmInput.toDoubleOrNull() ?: 0.0) / 100.0
            if (neededM <= 0.0) return null
            return allStockItems.firstOrNull { item ->
                item.category == StockCategory.STRING &&
                    item.id != stringStockItemId &&
                    item.totalAvailableMeters >= neededM
            }
        }

    /**
     * Human-readable list of linked stock items whose required quantity exceeds available inventory.
     */
    val stockExceededDetails: List<String>
        get() = buildList {
            beadSets.forEach { bead ->
                if (bead.hasStockWarning) {
                    val label = bead.name.ifBlank { "Linked bead" }
                    add("$label: need ${bead.quantityUsed}, only ${bead.availableStock} in stock")
                }
            }
            charms.forEach { charm ->
                if (charm.hasStockWarning) {
                    val label = charm.name.ifBlank { "Linked charm" }
                    add("$label: need ${charm.quantityUsed}, only ${charm.availableStock} in stock")
                }
            }
            val cordNeededM = (stringLengthUsedCmInput.toDoubleOrNull() ?: 0.0) / 100.0
            linkedStringStockItem?.let { cord ->
                if (cordNeededM > 0.0 && cord.totalAvailableMeters < cordNeededM) {
                    add("${cord.displayName}: need ${CurrencyFormatter.formatMeters(cordNeededM)}, only ${CurrencyFormatter.formatMeters(cord.totalAvailableMeters)} total")
                }
            }
            if (includePackaging) {
                linkedPackagingStockItem?.let { pkg ->
                    if (pkg.quantityInStock < 1) {
                        add("${pkg.displayName}: out of stock (0 available)")
                    }
                }
            }
        }

    /**
     * True if any linked bead, charm, cord, or packaging quantity exceeds available inventory stock.
     */
    val hasStockExceededWarning: Boolean
        get() = stockExceededDetails.isNotEmpty()
}
