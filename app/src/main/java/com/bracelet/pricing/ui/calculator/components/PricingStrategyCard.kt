package com.bracelet.pricing.ui.calculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.RoundingMode
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.CurrencyFormatter
import com.bracelet.pricing.util.InputSanitizer
import kotlin.math.abs

/**
 * Composable card providing profit markup sliders, responsive quick percentage chips,
 * and Rand cash rounding rule selectors with live unrounded-to-rounded preview.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PricingStrategyCard(
    markupPercent: Double,
    roundingMode: RoundingMode,
    customRoundValue: Int,
    unroundedPrice: Double = 0.0,
    finalPrice: Double = 0.0,
    onMarkupChange: (Double) -> Unit,
    onRoundingModeChange: (RoundingMode) -> Unit,
    onCustomRoundValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalThemeVisualSpec.current
    val quickMarkups = listOf(50.0, 100.0, 150.0, 200.0, 300.0)

    var customStepText by remember { mutableStateOf(customRoundValue.toString()) }
    LaunchedEffect(customRoundValue) {
        if (!(customStepText.isEmpty() && customRoundValue == 1) && customStepText.toIntOrNull() != customRoundValue) {
            customStepText = customRoundValue.toString()
        }
    }

    ThemedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Markup & Rand Rounding",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Markup Row & Wrapping Chips
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Markup Target:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "+${markupPercent.toInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = markupPercent.toFloat().coerceIn(0f, 400f),
                    onValueChange = { onMarkupChange(it.toDouble()) },
                    valueRange = 0f..400f,
                    steps = 39,
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickMarkups.forEach { markup ->
                        val selected = abs(markupPercent - markup) < 0.5
                        FilterChip(
                            selected = selected,
                            onClick = { onMarkupChange(markup) },
                            label = { Text("${markup.toInt()}%", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            // Rounding Mode Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Round Up Retail Price To:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    if (unroundedPrice > 0.0 && roundingMode != RoundingMode.NONE && abs(finalPrice - unroundedPrice) > 0.005) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${CurrencyFormatter.formatRand(unroundedPrice)} → ${CurrencyFormatter.formatRand(finalPrice)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RoundingMode.entries.forEach { mode ->
                        val selected = roundingMode == mode
                        val label = when (mode) {
                            RoundingMode.NONE -> "Exact"
                            RoundingMode.NEXT_R1 -> "Next R1"
                            RoundingMode.NEXT_R5 -> "Next R5"
                            RoundingMode.NEXT_R10 -> "Next R10"
                            RoundingMode.CUSTOM_N -> "Custom Nth"
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onRoundingModeChange(mode) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (roundingMode == RoundingMode.CUSTOM_N) {
                    OutlinedTextField(
                        value = customStepText,
                        onValueChange = { raw ->
                            val sanitized = InputSanitizer.sanitizeInteger(raw)
                            customStepText = sanitized
                            onCustomRoundValueChange(maxOf(1, sanitized.toIntOrNull() ?: 1))
                        },
                        label = { Text("Round up to multiple of (R)") },
                        placeholder = { Text("20") },
                        shape = spec.controlShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
