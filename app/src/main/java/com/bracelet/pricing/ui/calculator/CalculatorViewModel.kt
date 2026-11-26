package com.bracelet.pricing.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.BraceletCalculation
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.RoundingMode
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.domain.usecase.CalculatePricingUseCase
import com.bracelet.pricing.domain.usecase.CalculateSizingUseCase
import com.bracelet.pricing.domain.usecase.GetHistoryUseCase
import com.bracelet.pricing.domain.usecase.SaveAndDeductStockUseCase
import com.bracelet.pricing.domain.usecase.StockUseCases
import com.bracelet.pricing.util.CurrencyFormatter
import com.bracelet.pricing.util.InputSanitizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing reactive UI state, calculations, stock linking, and background persistence
 * for the Bracelet Calculator Screen.
 */
class CalculatorViewModel(
    private val calculatePricingUseCase: CalculatePricingUseCase,
    private val calculateSizingUseCase: CalculateSizingUseCase,
    private val saveAndDeductStockUseCase: SaveAndDeductStockUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val stockUseCases: StockUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())

    /**
     * Observable stream of [CalculatorUiState] consumed by Compose UI.
     */
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        observeStock()
        recalculate()
    }

    /**
     * Continuously observes inventory changes to keep stock warning badges and counts updated in real time.
     */
    private fun observeStock() {
        viewModelScope.launch {
            stockUseCases.getAllStock().collect { stockList ->
                _uiState.update { state ->
                    val updatedBeads = state.beadSets.map { bead ->
                        val matching = stockList.firstOrNull { it.id == bead.stockItemId }
                        if (matching != null) {
                            bead.copy(availableStock = matching.quantityInStock)
                        } else if (bead.stockItemId != null) {
                            bead.copy(availableStock = null)
                        } else bead
                    }
                    val updatedCharms = state.charms.map { charm ->
                        val matching = stockList.firstOrNull { it.id == charm.stockItemId }
                        if (matching != null) {
                            charm.copy(availableStock = matching.quantityInStock)
                        } else if (charm.stockItemId != null) {
                            charm.copy(availableStock = null)
                        } else charm
                    }
                    state.copy(
                        allStockItems = stockList,
                        beadSets = updatedBeads,
                        charms = updatedCharms
                    )
                }
            }
        }
    }

    /**
     * Loads a historical calculation record into the calculator by primary key ID.
     */
    fun loadCalculation(id: Long) {
        viewModelScope.launch {
            val calc = getHistoryUseCase.getByIdOnce(id)
            if (calc != null) {
                _uiState.update { state ->
                    val stockList = state.allStockItems
                    val hydratedBeads = calc.beadSets.map { bead ->
                        val matching = stockList.firstOrNull { it.id == bead.stockItemId }
                        if (matching != null) bead.copy(availableStock = matching.quantityInStock) else bead
                    }
                    val hydratedCharms = calc.charms.map { charm ->
                        val matching = stockList.firstOrNull { it.id == charm.stockItemId }
                        if (matching != null) charm.copy(availableStock = matching.quantityInStock) else charm
                    }
                    state.copy(
                        calculationId = calc.id,
                        title = calc.title,
                        notes = calc.notes,
                        stringStockItemId = calc.stringStockItemId,
                        stringSpoolPriceInput = CurrencyFormatter.formatInputNumber(calc.stringSpoolPrice),
                        stringSpoolLengthMetersInput = CurrencyFormatter.formatInputNumber(calc.stringSpoolLengthMeters),
                        stringLengthUsedCmInput = CurrencyFormatter.formatInputNumber(calc.stringLengthUsedCm),
                        packagingStockItemId = calc.packagingStockItemId,
                        includePackaging = calc.includePackaging,
                        packagingCostInput = CurrencyFormatter.formatInputNumber(calc.packagingCost),
                        beadSets = hydratedBeads,
                        charms = hydratedCharms,
                        markupPercent = calc.markupPercent,
                        roundingMode = calc.roundingMode,
                        customRoundValue = calc.customRoundValue
                    )
                }
                recalculate()
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
    }

    fun onNotesChange(newNotes: String) {
        _uiState.update { it.copy(notes = newNotes) }
    }

    fun onSpoolPriceChange(price: String) {
        _uiState.update { it.copy(stringSpoolPriceInput = sanitizeDecimalInput(price)) }
        recalculate()
    }

    fun onSpoolLengthChange(lengthM: String) {
        _uiState.update { it.copy(stringSpoolLengthMetersInput = sanitizeDecimalInput(lengthM)) }
        recalculate()
    }

    fun onLengthUsedChange(lengthCm: String) {
        _uiState.update { it.copy(stringLengthUsedCmInput = sanitizeDecimalInput(lengthCm)) }
        recalculate()
    }

    fun applySuggestedCordCm(suggestedCm: Double) {
        if (suggestedCm > 0.0) {
            _uiState.update {
                it.copy(
                    stringLengthUsedCmInput = CurrencyFormatter.formatInputNumber(suggestedCm),
                    cordHighlightTrigger = it.cordHighlightTrigger + 1
                )
            }
            recalculate()
        }
    }

    fun onTogglePackaging(include: Boolean) {
        _uiState.update { it.copy(includePackaging = include) }
        recalculate()
    }

    fun onPackagingCostChange(cost: String) {
        _uiState.update { it.copy(packagingCostInput = sanitizeDecimalInput(cost)) }
        recalculate()
    }

    fun addBeadSet() {
        _uiState.update { state ->
            val updated = state.beadSets.toMutableList().apply {
                add(BeadSet(name = "", sizeMm = 8.0, packPrice = 0.0, packQuantity = 1, quantityUsed = 0))
            }
            state.copy(beadSets = updated)
        }
        recalculate()
    }

    fun updateBeadSet(index: Int, updated: BeadSet) {
        _uiState.update { state ->
            if (index in state.beadSets.indices) {
                val list = state.beadSets.toMutableList().apply { this[index] = updated }
                state.copy(beadSets = list)
            } else state
        }
        recalculate()
    }

    fun unlinkBeadStock(index: Int) {
        _uiState.update { state ->
            if (index in state.beadSets.indices) {
                val list = state.beadSets.toMutableList()
                list[index] = list[index].copy(stockItemId = null, availableStock = null)
                state.copy(beadSets = list)
            } else state
        }
    }

    fun removeBeadSet(index: Int) {
        _uiState.update { state ->
            val list = state.beadSets.toMutableList()
            if (index in list.indices) {
                list.removeAt(index)
            }
            state.copy(beadSets = list)
        }
        recalculate()
    }

    fun addCharm() {
        _uiState.update { state ->
            val updated = state.charms.toMutableList().apply {
                add(CharmItem(name = "", finish = "Gold", unitPrice = 0.0, quantityUsed = 1))
            }
            state.copy(charms = updated)
        }
        recalculate()
    }

    fun updateCharm(index: Int, updated: CharmItem) {
        _uiState.update { state ->
            if (index in state.charms.indices) {
                val list = state.charms.toMutableList().apply { this[index] = updated }
                state.copy(charms = list)
            } else state
        }
        recalculate()
    }

    fun unlinkCharmStock(index: Int) {
        _uiState.update { state ->
            if (index in state.charms.indices) {
                val list = state.charms.toMutableList()
                list[index] = list[index].copy(stockItemId = null, availableStock = null)
                state.copy(charms = list)
            } else state
        }
    }

    fun removeCharm(index: Int) {
        _uiState.update { state ->
            val list = state.charms.toMutableList()
            if (index in list.indices) {
                list.removeAt(index)
            }
            state.copy(charms = list)
        }
        recalculate()
    }

    fun openStockPickerForBead(index: Int) {
        _uiState.update {
            it.copy(
                showStockPicker = true,
                stockPickerTargetIndex = index,
                stockPickerCategory = StockCategory.BEAD
            )
        }
    }

    fun openStockPickerForCharm(index: Int) {
        _uiState.update {
            it.copy(
                showStockPicker = true,
                stockPickerTargetIndex = index,
                stockPickerCategory = StockCategory.CHARM
            )
        }
    }

    fun openStockPickerForString() {
        _uiState.update {
            it.copy(
                showStockPicker = true,
                stockPickerTargetIndex = -1,
                stockPickerCategory = StockCategory.STRING
            )
        }
    }

    fun openStockPickerForPackaging() {
        _uiState.update {
            it.copy(
                showStockPicker = true,
                stockPickerTargetIndex = -1,
                stockPickerCategory = StockCategory.PACKAGING
            )
        }
    }

    fun unlinkStringStock() {
        _uiState.update { it.copy(stringStockItemId = null) }
    }

    fun unlinkPackagingStock() {
        _uiState.update { it.copy(packagingStockItemId = null) }
    }

    fun dismissStockPicker() {
        _uiState.update { it.copy(showStockPicker = false) }
    }

    fun applyStockItem(stockItem: StockItem) {
        val state = _uiState.value
        val targetIndex = state.stockPickerTargetIndex

        when (stockItem.category) {
            StockCategory.BEAD -> {
                val newBead = BeadSet(
                    stockItemId = stockItem.id,
                    name = stockItem.name,
                    color = stockItem.color,
                    materialType = stockItem.materialType,
                    shape = stockItem.shape,
                    sizeMm = stockItem.sizeMm,
                    packPrice = stockItem.packPrice,
                    packQuantity = maxOf(1, stockItem.packQuantity),
                    quantityUsed = if (stockItem.quantityInStock >= 12) 12 else maxOf(1, stockItem.quantityInStock),
                    availableStock = stockItem.quantityInStock
                )
                if (targetIndex in state.beadSets.indices) {
                    updateBeadSet(targetIndex, newBead)
                } else {
                    _uiState.update { it.copy(beadSets = it.beadSets + newBead) }
                    recalculate()
                }
            }
            StockCategory.CHARM -> {
                val newCharm = CharmItem(
                    stockItemId = stockItem.id,
                    name = stockItem.name,
                    finish = stockItem.finish,
                    unitPrice = stockItem.calculatedUnitCost,
                    quantityUsed = 1,
                    availableStock = stockItem.quantityInStock
                )
                if (targetIndex in state.charms.indices) {
                    updateCharm(targetIndex, newCharm)
                } else {
                    _uiState.update { it.copy(charms = it.charms + newCharm) }
                    recalculate()
                }
            }
            StockCategory.STRING -> {
                switchToStringStockItem(stockItem)
            }
            StockCategory.PACKAGING -> {
                _uiState.update {
                    it.copy(
                        packagingStockItemId = stockItem.id,
                        includePackaging = true,
                        packagingCostInput = CurrencyFormatter.formatInputNumber(stockItem.calculatedUnitCost)
                    )
                }
                recalculate()
            }
            StockCategory.ALL -> {}
        }
        dismissStockPicker()
    }

    fun switchToStringStockItem(stockItem: StockItem) {
        _uiState.update {
            it.copy(
                stringStockItemId = stockItem.id,
                stringSpoolLengthMetersInput = CurrencyFormatter.formatInputNumber(stockItem.spoolLengthMeters),
                stringSpoolPriceInput = CurrencyFormatter.formatInputNumber(stockItem.packPrice)
            )
        }
        recalculate()
    }

    fun openQuickAddToStockForBead(index: Int) {
        val state = _uiState.value
        if (index in state.beadSets.indices) {
            val bead = state.beadSets[index]
            val prefilled = StockItem(
                category = StockCategory.BEAD,
                name = bead.name,
                color = bead.color,
                materialType = bead.materialType,
                shape = bead.shape,
                sizeMm = bead.sizeMm,
                packPrice = bead.packPrice,
                packQuantity = maxOf(1, bead.packQuantity),
                quantityInStock = maxOf(1, bead.packQuantity)
            )
            _uiState.update {
                it.copy(
                    quickAddStockItem = prefilled,
                    quickAddTargetBeadIndex = index,
                    quickAddTargetCharmIndex = -1,
                    quickAddTargetString = false
                )
            }
        }
    }

    fun openQuickAddToStockForCharm(index: Int) {
        val state = _uiState.value
        if (index in state.charms.indices) {
            val charm = state.charms[index]
            val prefilled = StockItem(
                category = StockCategory.CHARM,
                name = charm.name,
                finish = charm.finish,
                packPrice = charm.unitPrice,
                packQuantity = 1,
                quantityInStock = 5
            )
            _uiState.update {
                it.copy(
                    quickAddStockItem = prefilled,
                    quickAddTargetBeadIndex = -1,
                    quickAddTargetCharmIndex = index,
                    quickAddTargetString = false
                )
            }
        }
    }

    fun openQuickAddToStockForString() {
        val state = _uiState.value
        val spoolLen = state.stringSpoolLengthMetersInput.toDoubleOrNull() ?: 10.0
        val price = state.stringSpoolPriceInput.toDoubleOrNull() ?: 0.0
        val prefilled = StockItem(
            category = StockCategory.STRING,
            spoolLengthMeters = spoolLen,
            remainingMetersOnCurrentSpool = spoolLen,
            packPrice = price,
            quantityInStock = 1
        )
        _uiState.update {
            it.copy(
                quickAddStockItem = prefilled,
                quickAddTargetBeadIndex = -1,
                quickAddTargetCharmIndex = -1,
                quickAddTargetString = true
            )
        }
    }

    fun dismissQuickAddStockDialog() {
        _uiState.update {
            it.copy(
                quickAddStockItem = null,
                quickAddTargetBeadIndex = -1,
                quickAddTargetCharmIndex = -1,
                quickAddTargetString = false
            )
        }
    }

    fun saveQuickStockItem(stockItem: StockItem) {
        viewModelScope.launch {
            val result = stockUseCases.saveStockItem(stockItem)
            result.fold(
                onSuccess = { savedId ->
                    val state = _uiState.value
                    if (state.quickAddTargetString) {
                        switchToStringStockItem(stockItem.copy(id = savedId))
                    } else if (state.quickAddTargetBeadIndex in state.beadSets.indices) {
                        val bead = state.beadSets[state.quickAddTargetBeadIndex]
                        val updated = bead.copy(
                            stockItemId = savedId,
                            name = stockItem.name,
                            color = stockItem.color,
                            materialType = stockItem.materialType,
                            shape = stockItem.shape,
                            sizeMm = stockItem.sizeMm,
                            packPrice = stockItem.packPrice,
                            packQuantity = stockItem.packQuantity,
                            availableStock = stockItem.quantityInStock
                        )
                        updateBeadSet(state.quickAddTargetBeadIndex, updated)
                    } else if (state.quickAddTargetCharmIndex in state.charms.indices) {
                        val charm = state.charms[state.quickAddTargetCharmIndex]
                        val updated = charm.copy(
                            stockItemId = savedId,
                            name = stockItem.name,
                            finish = stockItem.finish,
                            unitPrice = stockItem.calculatedUnitCost,
                            availableStock = stockItem.quantityInStock
                        )
                        updateCharm(state.quickAddTargetCharmIndex, updated)
                    }
                    dismissQuickAddStockDialog()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = "Failed to save stock: ${err.localizedMessage}") }
                }
            )
        }
    }

    fun linkStockItemToBead(beadIndex: Int, stockItem: StockItem) {
        val state = _uiState.value
        if (beadIndex in state.beadSets.indices) {
            val bead = state.beadSets[beadIndex]
            val updated = bead.copy(
                stockItemId = stockItem.id,
                name = stockItem.name,
                color = stockItem.color,
                materialType = stockItem.materialType,
                shape = stockItem.shape,
                sizeMm = stockItem.sizeMm,
                packPrice = stockItem.packPrice,
                packQuantity = stockItem.packQuantity,
                availableStock = stockItem.quantityInStock
            )
            updateBeadSet(beadIndex, updated)
        }
    }

    fun linkStockItemToCharm(charmIndex: Int, stockItem: StockItem) {
        val state = _uiState.value
        if (charmIndex in state.charms.indices) {
            val charm = state.charms[charmIndex]
            val updated = charm.copy(
                stockItemId = stockItem.id,
                name = stockItem.name,
                finish = stockItem.finish,
                unitPrice = stockItem.calculatedUnitCost,
                availableStock = stockItem.quantityInStock
            )
            updateCharm(charmIndex, updated)
        }
    }

    fun onMarkupChange(markup: Double) {
        _uiState.update { it.copy(markupPercent = maxOf(0.0, markup)) }
        recalculate()
    }

    fun onRoundingModeChange(mode: RoundingMode) {
        _uiState.update { it.copy(roundingMode = mode) }
        recalculate()
    }

    fun onCustomRoundValueChange(value: Int) {
        _uiState.update { it.copy(customRoundValue = maxOf(1, value)) }
        recalculate()
    }

    private fun recalculate() {
        val state = _uiState.value
        val spoolPrice = state.stringSpoolPriceInput.toDoubleOrNull() ?: 0.0
        val spoolLengthM = state.stringSpoolLengthMetersInput.toDoubleOrNull() ?: 0.0
        val lengthUsedCm = state.stringLengthUsedCmInput.toDoubleOrNull() ?: 0.0
        val packagingCost = state.packagingCostInput.toDoubleOrNull() ?: 0.0

        val summary = calculatePricingUseCase(
            stringSpoolPrice = spoolPrice,
            stringSpoolLengthMeters = spoolLengthM,
            stringLengthUsedCm = lengthUsedCm,
            beadSets = state.beadSets,
            charms = state.charms,
            includePackaging = state.includePackaging,
            packagingCost = packagingCost,
            markupPercent = state.markupPercent,
            roundingMode = state.roundingMode,
            customRoundValue = state.customRoundValue
        )

        val sizing = calculateSizingUseCase(
            beadSets = state.beadSets,
            charms = state.charms
        )

        _uiState.update { it.copy(summary = summary, sizing = sizing) }
    }

    /**
     * Persists the current bracelet design to database history, optionally deducting inventory stock.
     */
    fun saveCalculation(saveAsCopy: Boolean = false, deductStock: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val state = _uiState.value
                val spoolPrice = state.stringSpoolPriceInput.toDoubleOrNull() ?: 0.0
                val spoolLengthM = state.stringSpoolLengthMetersInput.toDoubleOrNull() ?: 0.0
                val lengthUsedCm = state.stringLengthUsedCmInput.toDoubleOrNull() ?: 0.0
                val packagingCost = state.packagingCostInput.toDoubleOrNull() ?: 0.0

                val targetId = if (saveAsCopy) 0L else state.calculationId
                val targetTitle = if (saveAsCopy && state.title.isNotBlank()) "${state.title} (Copy)" else state.title

                val domainModel = BraceletCalculation(
                    id = targetId,
                    title = targetTitle.ifBlank { "Bracelet Calc" },
                    notes = state.notes,
                    stringStockItemId = state.stringStockItemId,
                    stringSpoolPrice = spoolPrice,
                    stringSpoolLengthMeters = spoolLengthM,
                    stringLengthUsedCm = lengthUsedCm,
                    packagingStockItemId = state.packagingStockItemId,
                    includePackaging = state.includePackaging,
                    packagingCost = packagingCost,
                    markupPercent = state.markupPercent,
                    roundingMode = state.roundingMode,
                    customRoundValue = state.customRoundValue,
                    beadSets = state.beadSets,
                    charms = state.charms,
                    summary = state.summary,
                    sizing = state.sizing
                )

                val result = saveAndDeductStockUseCase(domainModel, deductStock = deductStock)
                result.fold(
                    onSuccess = { savedId ->
                        val stockSummary = if (deductStock) buildDeductionSummary(state, lengthUsedCm) else ""
                        val baseMsg = when {
                            saveAsCopy -> "Saved duplicate to history"
                            targetId == 0L -> "Saved to history"
                            else -> "Updated design"
                        }
                        _uiState.update {
                            it.copy(
                                calculationId = savedId,
                                title = targetTitle.ifBlank { "Bracelet Calc" },
                                isSaving = false,
                                saveFlourishTrigger = it.saveFlourishTrigger + 1,
                                saveSuccessMessage = if (stockSummary.isNotBlank()) "$baseMsg ($stockSummary)" else "$baseMsg!"
                            )
                        }
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(isSaving = false, errorMessage = "Error saving: ${err.localizedMessage}")
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, errorMessage = "Error saving: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun buildDeductionSummary(state: CalculatorUiState, lengthUsedCm: Double): String {
        val parts = buildList {
            val beads = state.beadSets.filter { it.stockItemId != null }.sumOf { it.quantityUsed }
            if (beads > 0) add("$beads beads")
            val charms = state.charms.filter { it.stockItemId != null }.sumOf { it.quantityUsed }
            if (charms > 0) add("$charms charm${if (charms > 1) "s" else ""}")
            if (state.stringStockItemId != null && lengthUsedCm > 0.0) {
                add("${CurrencyFormatter.formatInputNumber(lengthUsedCm)}cm cord")
            }
            if (state.includePackaging && state.packagingStockItemId != null) {
                add("1 packaging")
            }
        }
        return if (parts.isEmpty()) "" else "Deducted ${parts.joinToString(", ")}"
    }

    fun getCurrentCalculationModel(): BraceletCalculation {
        val state = _uiState.value
        val spoolPrice = state.stringSpoolPriceInput.toDoubleOrNull() ?: 0.0
        val spoolLengthM = state.stringSpoolLengthMetersInput.toDoubleOrNull() ?: 0.0
        val lengthUsedCm = state.stringLengthUsedCmInput.toDoubleOrNull() ?: 0.0
        val packagingCost = state.packagingCostInput.toDoubleOrNull() ?: 0.0

        return BraceletCalculation(
            id = state.calculationId,
            title = state.title.ifBlank { "Bracelet Design" },
            notes = state.notes,
            stringStockItemId = state.stringStockItemId,
            stringSpoolPrice = spoolPrice,
            stringSpoolLengthMeters = spoolLengthM,
            stringLengthUsedCm = lengthUsedCm,
            packagingStockItemId = state.packagingStockItemId,
            includePackaging = state.includePackaging,
            packagingCost = packagingCost,
            markupPercent = state.markupPercent,
            roundingMode = state.roundingMode,
            customRoundValue = state.customRoundValue,
            beadSets = state.beadSets,
            charms = state.charms,
            summary = state.summary,
            sizing = state.sizing
        )
    }

    fun showInfoMessage(message: String) {
        _uiState.update { it.copy(saveSuccessMessage = message) }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(saveSuccessMessage = null, errorMessage = null) }
    }

    fun resetNew() {
        _uiState.update {
            CalculatorUiState(
                calculationId = 0,
                title = "",
                notes = "",
                stringStockItemId = null,
                stringSpoolPriceInput = "",
                stringSpoolLengthMetersInput = "",
                stringLengthUsedCmInput = "",
                packagingStockItemId = null,
                includePackaging = false,
                packagingCostInput = "",
                beadSets = emptyList(),
                charms = emptyList(),
                markupPercent = 100.0,
                roundingMode = RoundingMode.NEXT_R5,
                customRoundValue = 5,
                allStockItems = it.allStockItems
            )
        }
        recalculate()
    }

    private fun sanitizeDecimalInput(raw: String): String = InputSanitizer.sanitizeDecimal(raw)
}

/**
 * ViewModel factory for instantiating [CalculatorViewModel] with required dependencies.
 */
class CalculatorViewModelFactory(
    private val calculatePricingUseCase: CalculatePricingUseCase,
    private val calculateSizingUseCase: CalculateSizingUseCase,
    private val saveAndDeductStockUseCase: SaveAndDeductStockUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val stockUseCases: StockUseCases
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            return CalculatorViewModel(
                calculatePricingUseCase,
                calculateSizingUseCase,
                saveAndDeductStockUseCase,
                getHistoryUseCase,
                stockUseCases
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
