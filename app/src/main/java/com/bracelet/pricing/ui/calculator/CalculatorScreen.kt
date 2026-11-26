package com.bracelet.pricing.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.ui.calculator.components.BeadSetInputCard
import com.bracelet.pricing.ui.calculator.components.CharmInputCard
import com.bracelet.pricing.ui.calculator.components.PricingStrategyCard
import com.bracelet.pricing.ui.calculator.components.SizingCard
import com.bracelet.pricing.ui.calculator.components.StockPickerBottomSheet
import com.bracelet.pricing.ui.calculator.components.StringCostCard
import com.bracelet.pricing.ui.calculator.components.SummaryStickyBar
import com.bracelet.pricing.ui.components.ShareQuoteSheet
import com.bracelet.pricing.ui.components.verticalFadingEdge
import com.bracelet.pricing.ui.inventory.components.AddEditStockDialog
import com.bracelet.pricing.ui.motion.MotionTokens
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.ShareHelper

/**
 * Main Calculator Screen composable incorporating dynamic scroll parallax, masked fading edges,
 * Hick's Law progressive disclosure for optional Notes/SKU, and sub-300ms tactile flourishes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onScrollOffsetChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val spec = LocalThemeVisualSpec.current
    val listState = rememberLazyListState()

    val scrollPx by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex * 220 + listState.firstVisibleItemScrollOffset).toFloat()
        }
    }
    LaunchedEffect(scrollPx) {
        onScrollOffsetChange(scrollPx)
    }

    var showShareSheet by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showDuplicateChoice by remember { mutableStateOf(false) }
    var pendingDeductAsCopy by remember { mutableStateOf<Boolean?>(null) }
    var notesExpanded by remember(uiState.calculationId) { mutableStateOf(uiState.notes.isNotBlank()) }

    LaunchedEffect(uiState.notes) {
        if (uiState.notes.isNotBlank()) notesExpanded = true
    }

    LaunchedEffect(uiState.saveSuccessMessage, uiState.errorMessage) {
        uiState.saveSuccessMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessage()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessage()
        }
    }

    if (uiState.showStockPicker) {
        StockPickerBottomSheet(
            stockList = uiState.allStockItems,
            initialCategory = uiState.stockPickerCategory,
            onSelectItem = { item -> viewModel.applyStockItem(item) },
            onDismiss = { viewModel.dismissStockPicker() }
        )
    }

    if (uiState.quickAddStockItem != null) {
        AddEditStockDialog(
            initialItem = uiState.quickAddStockItem,
            onSave = { stockItem -> viewModel.saveQuickStockItem(stockItem) },
            onDismiss = { viewModel.dismissQuickAddStockDialog() }
        )
    }

    if (showShareSheet) {
        val snapshot = viewModel.getCurrentCalculationModel()
        ShareQuoteSheet(
            calculation = snapshot,
            onShare = { format -> ShareHelper.shareQuote(context, snapshot, format) },
            onCopy = { format ->
                ShareHelper.copyQuoteToClipboard(context, snapshot, format)
                viewModel.showInfoMessage("${format.title} copied to clipboard")
            },
            onDismiss = { showShareSheet = false }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Start New Bracelet?") },
            text = { Text("This will clear the current calculator inputs. Saved designs in History are kept.") },
            confirmButton = {
                Button(onClick = {
                    showResetConfirm = false
                    notesExpanded = false
                    viewModel.resetNew()
                }) {
                    Text("Clear Form")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDuplicateChoice) {
        AlertDialog(
            onDismissRequest = { showDuplicateChoice = false },
            title = { Text("Duplicate Design") },
            text = {
                Text("Do you want to save a copy as a quote only, or make another bracelet and deduct linked materials from stock?")
            },
            confirmButton = {
                Button(onClick = {
                    showDuplicateChoice = false
                    if (uiState.hasStockExceededWarning) {
                        pendingDeductAsCopy = true
                    } else {
                        viewModel.saveCalculation(saveAsCopy = true, deductStock = true)
                    }
                }) {
                    Text("Make & Deduct")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { showDuplicateChoice = false }) {
                        Text("Cancel")
                    }
                    TextButton(onClick = {
                        showDuplicateChoice = false
                        viewModel.saveCalculation(saveAsCopy = true, deductStock = false)
                    }) {
                        Text("Quote Copy")
                    }
                }
            }
        )
    }

    pendingDeductAsCopy?.let { saveAsCopy ->
        AlertDialog(
            onDismissRequest = { pendingDeductAsCopy = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Not Enough Stock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Some linked materials exceed your current inventory:")
                    uiState.stockExceededDetails.forEach { detail ->
                        Text(
                            text = "• $detail",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text(
                        text = "Deducting anyway will clamp depleted items to 0.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    pendingDeductAsCopy = null
                    viewModel.saveCalculation(saveAsCopy = saveAsCopy, deductStock = true)
                }) {
                    Text("Deduct Anyway")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { pendingDeductAsCopy = null }) {
                        Text("Cancel")
                    }
                    TextButton(onClick = {
                        pendingDeductAsCopy = null
                        viewModel.saveCalculation(saveAsCopy = saveAsCopy, deductStock = false)
                    }) {
                        Text("Save Quote Only")
                    }
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (uiState.calculationId == 0L) "Bracelet Pricing" else "Edit Bracelet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Costing, sizing & Rand rounding",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showShareSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share Quote"
                        )
                    }
                    IconButton(onClick = {
                        if (uiState.hasUnsavedContent) {
                            showResetConfirm = true
                        } else {
                            notesExpanded = false
                            viewModel.resetNew()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Reset Form"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = spec.chromeBarColor
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            SummaryStickyBar(
                summary = uiState.summary,
                isEditingExisting = uiState.calculationId != 0L,
                hasAnyLinkedStock = uiState.hasAnyLinkedStock,
                isSaving = uiState.isSaving,
                saveFlourishTrigger = uiState.saveFlourishTrigger,
                onSaveQuote = { viewModel.saveCalculation(saveAsCopy = false, deductStock = false) },
                onSaveAndDeduct = {
                    if (uiState.hasStockExceededWarning) {
                        pendingDeductAsCopy = false
                    } else {
                        viewModel.saveCalculation(saveAsCopy = false, deductStock = true)
                    }
                },
                onUpdate = { viewModel.saveCalculation(saveAsCopy = false, deductStock = false) },
                onDuplicate = {
                    if (uiState.hasAnyLinkedStock) {
                        showDuplicateChoice = true
                    } else {
                        viewModel.saveCalculation(saveAsCopy = true, deductStock = false)
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalFadingEdge(topFade = 8.dp, bottomFade = 16.dp),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Editing Saved Design Banner
            if (uiState.calculationId != 0L) {
                item(key = "editing_banner") {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = spec.controlShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Editing saved design — Update won't re-deduct stock",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            TextButton(
                                onClick = {
                                    notesExpanded = false
                                    viewModel.resetNew()
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("New", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Bracelet Title & Hick's Law Progressive Notes/SKU Disclosure
            item(key = "title_notes") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = viewModel::onTitleChange,
                        label = { Text("Bracelet Design Name") },
                        placeholder = { Text("e.g. Matte Lava & Rose Quartz Stack") },
                        shape = spec.controlShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!notesExpanded) {
                        AssistChip(
                            onClick = { notesExpanded = true },
                            label = { Text("Add Notes / SKU / Customer", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = notesExpanded,
                        enter = expandVertically(MotionTokens.shortTween()) + fadeIn(MotionTokens.microTween()),
                        exit = shrinkVertically(MotionTokens.shortTween()) + fadeOut(MotionTokens.microTween())
                    ) {
                        OutlinedTextField(
                            value = uiState.notes,
                            onValueChange = viewModel::onNotesChange,
                            label = { Text("Notes / SKU / Customer (Optional)") },
                            placeholder = { Text("e.g. Extra elastic knots, Client: Sarah") },
                            shape = spec.controlShape,
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Sizing Live Result Card
            item(key = "sizing_card") {
                SizingCard(
                    sizing = uiState.sizing,
                    onApplySuggestedCord = viewModel::applySuggestedCordCm
                )
            }

            // Mixed Beads Section
            item(key = "beads_card") {
                BeadSetInputCard(
                    beadSets = uiState.beadSets,
                    allStockItems = uiState.allStockItems,
                    onAddBeadSet = viewModel::addBeadSet,
                    onOpenStockPicker = { index -> viewModel.openStockPickerForBead(index) },
                    onUpdateBeadSet = viewModel::updateBeadSet,
                    onRemoveBeadSet = viewModel::removeBeadSet,
                    onUnlinkStock = viewModel::unlinkBeadStock,
                    onQuickAddToStock = { index -> viewModel.openQuickAddToStockForBead(index) },
                    onLinkStockItem = { index, stockItem -> viewModel.linkStockItemToBead(index, stockItem) }
                )
            }

            // Charms Section
            item(key = "charms_card") {
                CharmInputCard(
                    charms = uiState.charms,
                    allStockItems = uiState.allStockItems,
                    onAddCharm = viewModel::addCharm,
                    onOpenStockPicker = { index -> viewModel.openStockPickerForCharm(index) },
                    onUpdateCharm = viewModel::updateCharm,
                    onRemoveCharm = viewModel::removeCharm,
                    onUnlinkStock = viewModel::unlinkCharmStock,
                    onQuickAddToStock = { index -> viewModel.openQuickAddToStockForCharm(index) },
                    onLinkStockItem = { index, stockItem -> viewModel.linkStockItemToCharm(index, stockItem) }
                )
            }

            // Cord & Packaging Card
            item(key = "string_packaging_card") {
                StringCostCard(
                    spoolPrice = uiState.stringSpoolPriceInput,
                    spoolLengthMeters = uiState.stringSpoolLengthMetersInput,
                    lengthUsedCm = uiState.stringLengthUsedCmInput,
                    calculatedStringCost = uiState.summary?.stringCost ?: 0.0,
                    linkedStockItem = uiState.linkedStringStockItem,
                    suggestedAlternativeSpool = uiState.suggestedAlternativeSpool,
                    includePackaging = uiState.includePackaging,
                    packagingCost = uiState.packagingCostInput,
                    linkedPackagingStockItem = uiState.linkedPackagingStockItem,
                    cordHighlightTrigger = uiState.cordHighlightTrigger,
                    onSpoolPriceChange = viewModel::onSpoolPriceChange,
                    onSpoolLengthChange = viewModel::onSpoolLengthChange,
                    onLengthUsedChange = viewModel::onLengthUsedChange,
                    onOpenStockPicker = viewModel::openStockPickerForString,
                    onUnlinkStringStock = viewModel::unlinkStringStock,
                    onQuickAddToStock = viewModel::openQuickAddToStockForString,
                    onSwitchSpool = viewModel::switchToStringStockItem,
                    onTogglePackaging = viewModel::onTogglePackaging,
                    onPackagingCostChange = viewModel::onPackagingCostChange,
                    onOpenPackagingStockPicker = viewModel::openStockPickerForPackaging,
                    onUnlinkPackagingStock = viewModel::unlinkPackagingStock
                )
            }

            // Pricing & Markup & Rand Rounding Card
            item(key = "pricing_card") {
                PricingStrategyCard(
                    markupPercent = uiState.markupPercent,
                    roundingMode = uiState.roundingMode,
                    customRoundValue = uiState.customRoundValue,
                    unroundedPrice = uiState.summary?.unroundedSellingPrice ?: 0.0,
                    finalPrice = uiState.summary?.finalSellingPrice ?: 0.0,
                    onMarkupChange = viewModel::onMarkupChange,
                    onRoundingModeChange = viewModel::onRoundingModeChange,
                    onCustomRoundValueChange = viewModel::onCustomRoundValueChange
                )
            }
        }
    }
}
