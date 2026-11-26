package com.bracelet.pricing.ui.calculator.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.SizingResult
import com.bracelet.pricing.domain.model.WristFit
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.motion.AnimatedMetricText
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.CurrencyFormatter

/**
 * Composable card displaying the live animated metric inner circumference (cm and mm),
 * concentric wrist fit badge, component tallies, and squishy 1-tap suggested cutting cord button.
 */
@Composable
fun SizingCard(
    sizing: SizingResult?,
    onApplySuggestedCord: ((Double) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val spec = LocalThemeVisualSpec.current
    val wristFit = sizing?.wristFit ?: WristFit.EMPTY
    val suggestedCordCm = sizing?.suggestedCordCm ?: 0.0
    val cordBtnInteraction = remember { MutableInteractionSource() }

    ThemedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Straighten,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Estimated Bracelet Length",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimatedMetricText(
                                text = CurrencyFormatter.formatCm(sizing?.totalLengthCm ?: 0.0),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "(${CurrencyFormatter.formatMm(sizing?.totalLengthMm ?: 0.0)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (wristFit != WristFit.EMPTY) {
                        val badgeColor = when (wristFit) {
                            WristFit.M, WristFit.S, WristFit.L -> MaterialTheme.colorScheme.secondaryContainer
                            WristFit.XS, WristFit.XL -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.tertiaryContainer
                        }
                        val badgeTextColor = when (wristFit) {
                            WristFit.M, WristFit.S, WristFit.L -> MaterialTheme.colorScheme.onSecondaryContainer
                            WristFit.XS, WristFit.XL -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onTertiaryContainer
                        }
                        Surface(
                            color = badgeColor,
                            shape = spec.badgeShape
                        ) {
                            Text(
                                text = "Fit: ${wristFit.shortLabel} (${wristFit.rangeLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeTextColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val beadsCount = sizing?.totalBeadsCount ?: 0
                    val charmsCount = sizing?.totalCharmsCount ?: 0
                    val componentText = if (charmsCount > 0) {
                        "$beadsCount beads • $charmsCount charm${if (charmsCount > 1) "s" else ""}"
                    } else {
                        "$beadsCount beads"
                    }
                    Text(
                        text = componentText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (suggestedCordCm > 0.0 && onApplySuggestedCord != null) {
                HorizontalDivider(color = spec.alphaDividerColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Suggested cord cut: ~${suggestedCordCm.toInt()} cm (incl. 10cm knotting)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = { onApplySuggestedCord(suggestedCordCm) },
                        interactionSource = cordBtnInteraction,
                        shape = spec.controlShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .squishyPress(cordBtnInteraction, MotionAction.CHIP_TOGGLE)
                    ) {
                        Text(
                            text = "Use ${suggestedCordCm.toInt()}cm",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
