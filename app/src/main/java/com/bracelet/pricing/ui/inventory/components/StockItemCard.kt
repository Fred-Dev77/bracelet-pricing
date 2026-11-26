package com.bracelet.pricing.ui.inventory.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.motion.AnimatedMetricText
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.LocalExtendedColors
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.CurrencyFormatter

/**
 * Composable card rendering an individual inventory item row with Fitts's Law >= 44dp
 * non-overlapping stepper/action buttons, concentric badges, and frequency-aware squishy press.
 */
@Composable
fun StockItemCard(
    item: StockItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalExtendedColors.current
    val spec = LocalThemeVisualSpec.current
    val decInteraction = remember { MutableInteractionSource() }
    val incInteraction = remember { MutableInteractionSource() }

    val categoryColor = when (item.category) {
        StockCategory.BEAD -> MaterialTheme.colorScheme.primary
        StockCategory.CHARM -> extendedColors.roseGold
        StockCategory.STRING -> extendedColors.emeraldAccent
        StockCategory.PACKAGING -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outline
    }

    ThemedCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onEdit
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header Row: Category Badge + Title + Non-overlapping >=44dp Actions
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
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(categoryColor)
                    )
                    Text(
                        text = item.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Specs Row per category
            val specsList = buildList {
                when (item.category) {
                    StockCategory.BEAD -> {
                        add("${CurrencyFormatter.formatInputNumber(item.sizeMm)}mm")
                        if (item.shape.isNotBlank()) add(item.shape)
                        if (item.materialType.isNotBlank()) add(item.materialType)
                        if (item.color.isNotBlank()) add(item.color)
                    }
                    StockCategory.CHARM -> {
                        add(item.finish)
                    }
                    StockCategory.STRING -> {
                        val remainingM = CurrencyFormatter.formatMeters(item.remainingMetersOnCurrentSpool)
                        val fullM = "${CurrencyFormatter.formatInputNumber(item.spoolLengthMeters)}m"
                        add("$remainingM / $fullM left on active roll")
                    }
                    StockCategory.PACKAGING -> {
                        if (item.notes.isNotBlank()) add(item.notes)
                    }
                    StockCategory.ALL -> {}
                }
            }

            if (specsList.isNotEmpty()) {
                Text(
                    text = specsList.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = spec.alphaDividerColor)

            // Footer Row: Fitts's Law Stepper (+/-) & Unit Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedIconButton(
                        onClick = onDecrement,
                        enabled = item.quantityInStock > 0,
                        interactionSource = decInteraction,
                        modifier = Modifier
                            .size(42.dp)
                            .squishyPress(decInteraction, MotionAction.STEPPER_TAP, enabled = item.quantityInStock > 0),
                        shape = spec.badgeShape
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                    }

                    val unitLabel = if (item.category == StockCategory.STRING) {
                        if (item.quantityInStock == 1) "spool" else "spools"
                    } else {
                        "in stock"
                    }
                    Surface(
                        color = when {
                            item.isOutOfStock -> MaterialTheme.colorScheme.errorContainer
                            item.isLowStock -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> spec.surfaceLevel2
                        },
                        shape = spec.badgeShape
                    ) {
                        AnimatedMetricText(
                            text = if (item.isOutOfStock) "Out of stock" else "${item.quantityInStock} $unitLabel",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                item.isOutOfStock -> MaterialTheme.colorScheme.onErrorContainer
                                item.isLowStock -> MaterialTheme.colorScheme.onTertiaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    OutlinedIconButton(
                        onClick = onIncrement,
                        interactionSource = incInteraction,
                        modifier = Modifier
                            .size(42.dp)
                            .squishyPress(incInteraction, MotionAction.STEPPER_TAP),
                        shape = spec.badgeShape
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    val unitSuffix = when (item.category) {
                        StockCategory.STRING -> "/spool"
                        StockCategory.PACKAGING -> "/unit"
                        StockCategory.CHARM -> "/charm"
                        else -> "/bead"
                    }
                    Text(
                        text = "${CurrencyFormatter.formatRand(item.calculatedUnitCost)}$unitSuffix",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (item.packPrice > 0 && item.packQuantity > 1 && item.category != StockCategory.STRING && item.category != StockCategory.PACKAGING) {
                        Text(
                            text = "${CurrencyFormatter.formatRand(item.packPrice)} / ${item.packQuantity}pcs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
