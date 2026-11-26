package com.bracelet.pricing.ui.calculator.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.MotionTokens
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.LocalExtendedColors
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.CurrencyFormatter

/**
 * Composable card displaying stringing cord spool parameters, retail packaging toggle,
 * linked inventory stock indicators, multi-spool rollover info, insufficient cord warnings,
 * and packaging stock linking.
 */
@Composable
fun StringCostCard(
    spoolPrice: String,
    spoolLengthMeters: String,
    lengthUsedCm: String,
    calculatedStringCost: Double,
    linkedStockItem: StockItem? = null,
    suggestedAlternativeSpool: StockItem? = null,
    includePackaging: Boolean,
    packagingCost: String,
    linkedPackagingStockItem: StockItem? = null,
    cordHighlightTrigger: Int = 0,
    onSpoolPriceChange: (String) -> Unit,
    onSpoolLengthChange: (String) -> Unit,
    onLengthUsedChange: (String) -> Unit,
    onOpenStockPicker: () -> Unit,
    onUnlinkStringStock: () -> Unit,
    onQuickAddToStock: () -> Unit,
    onSwitchSpool: (StockItem) -> Unit,
    onTogglePackaging: (Boolean) -> Unit,
    onPackagingCostChange: (String) -> Unit,
    onOpenPackagingStockPicker: () -> Unit,
    onUnlinkPackagingStock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalExtendedColors.current
    val spec = LocalThemeVisualSpec.current
    val cordStockInteraction = remember { MutableInteractionSource() }
    val pkgStockInteraction = remember { MutableInteractionSource() }
    val cordPulse = remember { Animatable(1f) }

    LaunchedEffect(cordHighlightTrigger) {
        if (cordHighlightTrigger > 0) {
            cordPulse.snapTo(1.06f)
            cordPulse.animateTo(1f, MotionTokens.squishSpring(0.85f))
        }
    }

    val usedCm = lengthUsedCm.toDoubleOrNull() ?: 0.0
    val usedMeters = usedCm / 100.0
    val isInsufficientTotalCord = linkedStockItem != null &&
        usedMeters > 0 &&
        linkedStockItem.totalAvailableMeters < usedMeters
    val willOpenNextSpool = linkedStockItem != null &&
        usedMeters > 0 &&
        !isInsufficientTotalCord &&
        linkedStockItem.remainingMetersOnCurrentSpool < usedMeters

    ThemedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header with Stock Picker Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stringing Cord & Packaging",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                FilledTonalButton(
                    onClick = onOpenStockPicker,
                    interactionSource = cordStockInteraction,
                    shape = spec.controlShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .squishyPress(cordStockInteraction, MotionAction.ADD_ITEM)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = "Pick String from Stock",
                        modifier = Modifier.size(15.dp)
                    )
                    Text(" Stock", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }

            // Linked Spool Status Banner
            if (linkedStockItem != null) {
                val remainingStr = CurrencyFormatter.formatMeters(linkedStockItem.remainingMetersOnCurrentSpool)
                val fullLenStr = "${CurrencyFormatter.formatInputNumber(linkedStockItem.spoolLengthMeters)}m"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(spec.badgeShape)
                        .background(extendedColors.emeraldAccent.copy(alpha = 0.14f))
                        .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Linked: ${linkedStockItem.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$remainingStr / $fullLenStr on active roll • ${linkedStockItem.quantityInStock} spool${if (linkedStockItem.quantityInStock == 1) "" else "s"} in stock",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onUnlinkStringStock, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Unlink string spool",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else if (spoolPrice.isNotBlank() && spoolLengthMeters.isNotBlank()) {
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

            // Multi-spool Rollover Info Banner
            if (willOpenNextSpool) {
                val activeSpool = linkedStockItem!!
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(spec.badgeShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    val remainingM = CurrencyFormatter.formatMeters(activeSpool.remainingMetersOnCurrentSpool)
                    Text(
                        text = "Active spool has $remainingM left — deducting will automatically open your next spool (${CurrencyFormatter.formatMeters(activeSpool.totalAvailableMeters)} total available).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Insufficient Total Cord Warning
            if (isInsufficientTotalCord) {
                val activeSpool = linkedStockItem!!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(spec.badgeShape)
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f))
                        .padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        val totalM = CurrencyFormatter.formatMeters(activeSpool.totalAvailableMeters)
                        Text(
                            text = "Not enough cord in stock! Only $totalM total available (${usedCm.toInt()}cm required).",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Smart Alternative Spool Recommendation
            if (isInsufficientTotalCord && suggestedAlternativeSpool != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(spec.badgeShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val availM = CurrencyFormatter.formatMeters(suggestedAlternativeSpool.totalAvailableMeters)
                    Text(
                        text = "Suggestion: Use ${suggestedAlternativeSpool.displayName} ($availM available)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = { onSwitchSpool(suggestedAlternativeSpool) },
                        shape = spec.badgeShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 34.dp)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(13.dp))
                        Text(" Switch", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            // Cord Inputs: Spool Price (R), Spool Length (m), Used Length (cm)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = spoolPrice,
                    onValueChange = onSpoolPriceChange,
                    label = { Text("Spool (R)") },
                    placeholder = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = spoolLengthMeters,
                    onValueChange = onSpoolLengthChange,
                    label = { Text("Spool (m)") },
                    placeholder = { Text("10") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = lengthUsedCm,
                    onValueChange = onLengthUsedChange,
                    label = { Text("Used (cm)") },
                    placeholder = { Text("30") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = cordPulse.value
                            scaleY = cordPulse.value
                        }
                )
            }

            // Cord Cost Subtotal
            Text(
                text = "Cord Cost: ${CurrencyFormatter.formatRand(calculatedStringCost)} / bracelet",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = spec.alphaDividerColor)

            // Packaging Fee Switch Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Include Packaging & Extras",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Pouch, backing card, or box fee",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = includePackaging,
                    onCheckedChange = onTogglePackaging
                )
            }

            if (includePackaging) {
                if (linkedPackagingStockItem != null) {
                    val outOfStock = linkedPackagingStockItem.quantityInStock < 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(spec.badgeShape)
                            .background(
                                if (outOfStock) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                                else extendedColors.emeraldAccent.copy(alpha = 0.14f)
                            )
                            .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (outOfStock) {
                                "${linkedPackagingStockItem.displayName} — Out of stock!"
                            } else {
                                "Linked: ${linkedPackagingStockItem.displayName} (${linkedPackagingStockItem.quantityInStock} in stock)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (outOfStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onUnlinkPackagingStock, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Unlink packaging",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = packagingCost,
                        onValueChange = onPackagingCostChange,
                        label = { Text("Packaging Cost (R)") },
                        placeholder = { Text("3.50") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    FilledTonalButton(
                        onClick = onOpenPackagingStockPicker,
                        interactionSource = pkgStockInteraction,
                        shape = spec.controlShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .squishyPress(pkgStockInteraction, MotionAction.ADD_ITEM)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = "Pick packaging from stock",
                            modifier = Modifier.size(16.dp)
                        )
                        Text(" Stock", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
    }
}
