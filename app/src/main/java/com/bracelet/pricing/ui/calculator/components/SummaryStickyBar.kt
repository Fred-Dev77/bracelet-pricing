package com.bracelet.pricing.ui.calculator.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.CalculationSummary
import com.bracelet.pricing.ui.motion.AnimatedMetricText
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.SaveFlourishBadge
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.CardRenderStyle
import com.bracelet.pricing.ui.theme.LocalExtendedColors
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.CurrencyFormatter

/**
 * Sticky bottom bar displaying animated financial totals, OKLCH cost distribution bar,
 * Fitts's Law 48dp thumb-zone CTAs with squishy press impact, and curved-arc save flourish.
 */
@Composable
fun SummaryStickyBar(
    summary: CalculationSummary?,
    isEditingExisting: Boolean,
    hasAnyLinkedStock: Boolean,
    isSaving: Boolean,
    saveFlourishTrigger: Int = 0,
    onSaveQuote: () -> Unit,
    onSaveAndDeduct: () -> Unit,
    onUpdate: () -> Unit,
    onDuplicate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalExtendedColors.current
    val spec = LocalThemeVisualSpec.current
    val topRadius = if (spec.cardStyle == CardRenderStyle.PIXEL_ART) 0.dp else spec.cardCornerRadius.coerceAtMost(20.dp)
    val barShape = RoundedCornerShape(topStart = topRadius, topEnd = topRadius)
    val borderWidth = if (spec.cardStyle == CardRenderStyle.NEO_BRUTALISM || spec.cardStyle == CardRenderStyle.PIXEL_ART) 2.dp else 1.dp

    val primaryInteraction = remember { MutableInteractionSource() }
    val secondaryInteraction = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = spec.chromeBarColor,
        shape = barShape,
        border = BorderStroke(borderWidth, spec.chromeBarBorderColor),
        shadowElevation = if (spec.cardElevation > 0.dp) 6.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CostDistributionBar(summary = summary)

            // Price & Profit Row with AnimatedMetricText + SaveFlourishBadge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Cost: ${CurrencyFormatter.formatRand(summary?.totalCost ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AnimatedMetricText(
                        text = "Profit: +${CurrencyFormatter.formatRand(summary?.profit ?: 0.0)} (${(summary?.profitMarginPercent ?: 0.0).toInt()}%)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = extendedColors.profitGreen
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SaveFlourishBadge(triggerKey = saveFlourishTrigger)

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Retail Price",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedMetricText(
                            text = CurrencyFormatter.formatRand(summary?.finalSellingPrice ?: 0.0),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Fitts's Law >= 48dp Thumb-Zone Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isEditingExisting) {
                    FilledTonalButton(
                        onClick = onDuplicate,
                        enabled = !isSaving,
                        interactionSource = secondaryInteraction,
                        shape = spec.controlShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .squishyPress(secondaryInteraction, MotionAction.SAVE_DESIGN, enabled = !isSaving)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Duplicate",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onUpdate,
                        enabled = !isSaving,
                        interactionSource = primaryInteraction,
                        shape = spec.controlShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                            .squishyPress(primaryInteraction, MotionAction.SAVE_DESIGN, enabled = !isSaving)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Update",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (hasAnyLinkedStock) {
                    FilledTonalButton(
                        onClick = onSaveQuote,
                        enabled = !isSaving,
                        interactionSource = secondaryInteraction,
                        shape = spec.controlShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .squishyPress(secondaryInteraction, MotionAction.SAVE_DESIGN, enabled = !isSaving)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Save Quote",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onSaveAndDeduct,
                        enabled = !isSaving,
                        interactionSource = primaryInteraction,
                        shape = spec.controlShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .squishyPress(primaryInteraction, MotionAction.SAVE_DESIGN, enabled = !isSaving)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Save & Deduct",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Button(
                        onClick = onSaveQuote,
                        enabled = !isSaving,
                        interactionSource = primaryInteraction,
                        shape = spec.controlShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .squishyPress(primaryInteraction, MotionAction.SAVE_DESIGN, enabled = !isSaving)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Save Quote to History",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
