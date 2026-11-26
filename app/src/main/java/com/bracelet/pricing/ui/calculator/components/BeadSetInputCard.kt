package com.bracelet.pricing.ui.calculator.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.StagedArcEntrance
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.CurrencyFormatter
import com.bracelet.pricing.util.InputSanitizer
import kotlin.math.abs

/**
 * Composable card managing the dynamic list of [BeadSet] components in the bracelet.
 */
@Composable
fun BeadSetInputCard(
    beadSets: List<BeadSet>,
    allStockItems: List<StockItem>,
    onAddBeadSet: () -> Unit,
    onOpenStockPicker: (Int) -> Unit,
    onUpdateBeadSet: (Int, BeadSet) -> Unit,
    onRemoveBeadSet: (Int) -> Unit,
    onUnlinkStock: (Int) -> Unit,
    onQuickAddToStock: (Int) -> Unit,
    onLinkStockItem: (Int, StockItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalThemeVisualSpec.current
    val stockBtnInteraction = remember { MutableInteractionSource() }
    val addBtnInteraction = remember { MutableInteractionSource() }

    ThemedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header with squishy buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Circle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Beads (${beadSets.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { onOpenStockPicker(-1) },
                        interactionSource = stockBtnInteraction,
                        shape = spec.controlShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .squishyPress(stockBtnInteraction, MotionAction.ADD_ITEM)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = " Stock",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }

                    FilledTonalButton(
                        onClick = onAddBeadSet,
                        interactionSource = addBtnInteraction,
                        shape = spec.controlShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .squishyPress(addBtnInteraction, MotionAction.ADD_ITEM)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = " Add",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            if (beadSets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(spec.innerSurfaceShape(10.dp))
                        .background(spec.surfaceLevel2)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No beads added yet. Tap '+ Add' or 'Stock' to start.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                beadSets.forEachIndexed { index, beadSet ->
                    val matchingStock = if (beadSet.stockItemId == null && beadSet.name.isNotBlank()) {
                        allStockItems.firstOrNull {
                            it.category == StockCategory.BEAD &&
                                it.name.trim().equals(beadSet.name.trim(), ignoreCase = true)
                        }
                    } else null

                    StagedArcEntrance(key = beadSet.id) {
                        SingleBeadSetItem(
                            index = index,
                            beadSet = beadSet,
                            matchingStock = matchingStock,
                            onOpenStockPicker = { onOpenStockPicker(index) },
                            onUpdate = { updated -> onUpdateBeadSet(index, updated) },
                            onRemove = { onRemoveBeadSet(index) },
                            onUnlinkStock = { onUnlinkStock(index) },
                            onQuickAddToStock = { onQuickAddToStock(index) },
                            onLinkStockItem = { matchingStock?.let { onLinkStockItem(index, it) } }
                        )
                    }
                    if (index < beadSets.lastIndex) {
                        HorizontalDivider(color = spec.alphaDividerColor)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SingleBeadSetItem(
    index: Int,
    beadSet: BeadSet,
    matchingStock: StockItem?,
    onOpenStockPicker: () -> Unit,
    onUpdate: (BeadSet) -> Unit,
    onRemove: () -> Unit,
    onUnlinkStock: () -> Unit,
    onQuickAddToStock: () -> Unit,
    onLinkStockItem: () -> Unit
) {
    val commonMmSizes = listOf(4.0, 6.0, 8.0, 10.0, 12.0)

    // Smooth local numeric text buffers keyed by beadSet.id
    var packPriceText by remember(beadSet.id) {
        mutableStateOf(CurrencyFormatter.formatInputNumber(beadSet.packPrice))
    }
    var packQtyText by remember(beadSet.id) {
        mutableStateOf(if (beadSet.packQuantity > 0) beadSet.packQuantity.toString() else "")
    }
    var usedQtyText by remember(beadSet.id) {
        mutableStateOf(if (beadSet.quantityUsed > 0) beadSet.quantityUsed.toString() else "")
    }

    LaunchedEffect(beadSet.packPrice, beadSet.stockItemId) {
        val parsed = packPriceText.toDoubleOrNull() ?: 0.0
        if (abs(parsed - beadSet.packPrice) > 1e-6) {
            packPriceText = CurrencyFormatter.formatInputNumber(beadSet.packPrice)
        }
    }
    LaunchedEffect(beadSet.packQuantity, beadSet.stockItemId) {
        if (!(packQtyText.isEmpty() && beadSet.packQuantity == 1) && packQtyText.toIntOrNull() != beadSet.packQuantity) {
            packQtyText = beadSet.packQuantity.toString()
        }
    }
    LaunchedEffect(beadSet.quantityUsed, beadSet.stockItemId) {
        if (!(usedQtyText.isEmpty() && beadSet.quantityUsed == 0) && usedQtyText.toIntOrNull() != beadSet.quantityUsed) {
            usedQtyText = if (beadSet.quantityUsed == 0) "" else beadSet.quantityUsed.toString()
        }
    }

    val spec = LocalThemeVisualSpec.current

    Surface(
        color = spec.surfaceLevel2,
        shape = spec.innerSurfaceShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Item Header with Fitts's Law >= 44dp non-overlapping targets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = beadSet.name.ifBlank { "Bead #${index + 1}" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (beadSet.stockItemId != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = spec.badgeShape
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = "Linked to stock",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Stock",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (beadSet.stockItemId != null) {
                        IconButton(
                            onClick = onUnlinkStock,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Unlink from stock",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenStockPicker,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = "Pick from stock",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Remove bead set",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bead Name
            OutlinedTextField(
                value = beadSet.name,
                onValueChange = { onUpdate(beadSet.copy(name = it)) },
                label = { Text("Bead Name") },
                placeholder = { Text("e.g. 8mm Matte Lava Stone") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Bead Size Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Size:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically).padding(end = 4.dp)
                )
                commonMmSizes.forEach { size ->
                    val selected = beadSet.sizeMm == size
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdate(beadSet.copy(sizeMm = size)) },
                        label = { Text("${size.toInt()}mm", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // 3-Column Numeric Row: Pack Price | Pack Qty | Used Qty
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = packPriceText,
                    onValueChange = { raw ->
                        val sanitized = sanitizeDecimal(raw)
                        packPriceText = sanitized
                        onUpdate(beadSet.copy(packPrice = sanitized.toDoubleOrNull() ?: 0.0))
                    },
                    label = { Text("Pack (R)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = packQtyText,
                    onValueChange = { raw ->
                        val sanitized = raw.filter { it.isDigit() }
                        packQtyText = sanitized
                        onUpdate(beadSet.copy(packQuantity = maxOf(1, sanitized.toIntOrNull() ?: 1)))
                    },
                    label = { Text("Pack Qty") },
                    placeholder = { Text("1") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = usedQtyText,
                    onValueChange = { raw ->
                        val sanitized = raw.filter { it.isDigit() }
                        usedQtyText = sanitized
                        onUpdate(beadSet.copy(quantityUsed = maxOf(0, sanitized.toIntOrNull() ?: 0)))
                    },
                    label = { Text("Used") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Smart Stock Inventory Prompt / Status
            if (beadSet.stockItemId == null && beadSet.name.isNotBlank()) {
                if (matchingStock != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(spec.badgeShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Found in Stock (${matchingStock.quantityInStock} pcs)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onLinkStockItem,
                            shape = spec.badgeShape,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 34.dp)
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(13.dp))
                            Text(" Link", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(spec.badgeShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Not in stock inventory",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = onQuickAddToStock,
                            shape = spec.badgeShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 34.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp))
                            Text(
                                " Add to Stock",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Live Stock & Subtotal footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (beadSet.availableStock != null) {
                    if (beadSet.hasStockWarning) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Only ${beadSet.availableStock} in stock!",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Text(
                            text = "In Stock: ${beadSet.availableStock} pcs • ${CurrencyFormatter.formatRand(beadSet.unitCost)}/pc",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = "Unit: ${CurrencyFormatter.formatRand(beadSet.unitCost)}/pc",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Subtotal: ${CurrencyFormatter.formatRand(beadSet.subtotalCost)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun sanitizeDecimal(raw: String): String = InputSanitizer.sanitizeDecimal(raw)
