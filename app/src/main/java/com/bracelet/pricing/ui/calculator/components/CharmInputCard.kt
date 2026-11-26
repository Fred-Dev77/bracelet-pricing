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
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.StagedArcEntrance
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.LocalExtendedColors
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.CurrencyFormatter
import com.bracelet.pricing.util.InputSanitizer
import kotlin.math.abs

/**
 * Composable card managing the list of [CharmItem] accents in the bracelet design.
 */
@Composable
fun CharmInputCard(
    charms: List<CharmItem>,
    allStockItems: List<StockItem>,
    onAddCharm: () -> Unit,
    onOpenStockPicker: (Int) -> Unit,
    onUpdateCharm: (Int, CharmItem) -> Unit,
    onRemoveCharm: (Int) -> Unit,
    onUnlinkStock: (Int) -> Unit,
    onQuickAddToStock: (Int) -> Unit,
    onLinkStockItem: (Int, StockItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalExtendedColors.current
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
            // Header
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
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = extendedColors.roseGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Charms (${charms.size})",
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
                        Text(" Stock", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onAddCharm,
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
                        Text(" Add", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }

            if (charms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(spec.innerSurfaceShape(10.dp))
                        .background(spec.surfaceLevel2)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No charms added (Optional).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                charms.forEachIndexed { index, charm ->
                    val matchingStock = if (charm.stockItemId == null && charm.name.isNotBlank()) {
                        allStockItems.firstOrNull {
                            it.category == StockCategory.CHARM &&
                                it.name.trim().equals(charm.name.trim(), ignoreCase = true)
                        }
                    } else null

                    StagedArcEntrance(key = charm.id) {
                        SingleCharmItem(
                            index = index,
                            charm = charm,
                            matchingStock = matchingStock,
                            onOpenStockPicker = { onOpenStockPicker(index) },
                            onUpdate = { updated -> onUpdateCharm(index, updated) },
                            onRemove = { onRemoveCharm(index) },
                            onUnlinkStock = { onUnlinkStock(index) },
                            onQuickAddToStock = { onQuickAddToStock(index) },
                            onLinkStockItem = { matchingStock?.let { onLinkStockItem(index, it) } }
                        )
                    }
                    if (index < charms.lastIndex) {
                        HorizontalDivider(color = spec.alphaDividerColor)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SingleCharmItem(
    index: Int,
    charm: CharmItem,
    matchingStock: StockItem?,
    onOpenStockPicker: () -> Unit,
    onUpdate: (CharmItem) -> Unit,
    onRemove: () -> Unit,
    onUnlinkStock: () -> Unit,
    onQuickAddToStock: () -> Unit,
    onLinkStockItem: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current

    var unitPriceText by remember(charm.id) {
        mutableStateOf(CurrencyFormatter.formatInputNumber(charm.unitPrice))
    }
    var usedQtyText by remember(charm.id) {
        mutableStateOf(if (charm.quantityUsed > 0) charm.quantityUsed.toString() else "")
    }

    LaunchedEffect(charm.unitPrice, charm.stockItemId) {
        val parsed = unitPriceText.toDoubleOrNull() ?: 0.0
        if (abs(parsed - charm.unitPrice) > 1e-6) {
            unitPriceText = CurrencyFormatter.formatInputNumber(charm.unitPrice)
        }
    }
    LaunchedEffect(charm.quantityUsed, charm.stockItemId) {
        if (!(usedQtyText.isEmpty() && charm.quantityUsed == 0) && usedQtyText.toIntOrNull() != charm.quantityUsed) {
            usedQtyText = if (charm.quantityUsed == 0) "" else charm.quantityUsed.toString()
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
            // Header with Fitts's Law >= 44dp touch targets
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
                            .background(extendedColors.roseGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = MaterialTheme.colorScheme.onTertiary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = charm.name.ifBlank { "Charm #${index + 1}" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (charm.stockItemId != null) {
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
                    if (charm.stockItemId != null) {
                        IconButton(onClick = onUnlinkStock, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Unlink from stock",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(onClick = onOpenStockPicker, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = "Pick from stock",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onRemove, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Remove charm",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Charm Name
            OutlinedTextField(
                value = charm.name,
                onValueChange = { onUpdate(charm.copy(name = it)) },
                label = { Text("Charm Name") },
                placeholder = { Text("e.g. Star Charm, Heart Pendant") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Finish Selector
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Finish:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                listOf("Gold", "Silver", "Other").forEach { f ->
                    FilterChip(
                        selected = charm.finish.equals(f, ignoreCase = true),
                        onClick = { onUpdate(charm.copy(finish = f)) },
                        label = { Text(f, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Price & Used Qty row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = unitPriceText,
                    onValueChange = { raw ->
                        val sanitized = sanitizeDecimal(raw)
                        unitPriceText = sanitized
                        onUpdate(charm.copy(unitPrice = sanitized.toDoubleOrNull() ?: 0.0))
                    },
                    label = { Text("Price Each (R)") },
                    placeholder = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = usedQtyText,
                    onValueChange = { raw ->
                        val sanitized = raw.filter { it.isDigit() }
                        usedQtyText = sanitized
                        onUpdate(charm.copy(quantityUsed = maxOf(0, sanitized.toIntOrNull() ?: 0)))
                    },
                    label = { Text("Qty Used") },
                    placeholder = { Text("1") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Smart Stock Inventory Prompt / Status
            if (charm.stockItemId == null && charm.name.isNotBlank()) {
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
                if (charm.availableStock != null) {
                    if (charm.hasStockWarning) {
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
                                text = "Only ${charm.availableStock} in stock!",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Text(
                            text = "In Stock: ${charm.availableStock} pcs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = "Unit: ${CurrencyFormatter.formatRand(charm.unitPrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Subtotal: ${CurrencyFormatter.formatRand(charm.subtotalCost)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun sanitizeDecimal(raw: String): String = InputSanitizer.sanitizeDecimal(raw)
