package com.bracelet.pricing.ui.calculator.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.CalculationSummary
import com.bracelet.pricing.ui.motion.MotionTokens
import com.bracelet.pricing.ui.theme.LocalExtendedColors
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.ui.theme.OklchBrush
import com.bracelet.pricing.ui.theme.OklchColor

/**
 * Visual stacked progress bar rendering the eased `< 200ms` OKLCH-gradient percentage breakdown
 * of the retail selling price across Beads, Charms, Cord & Extras, and Profit.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CostDistributionBar(
    summary: CalculationSummary?,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalExtendedColors.current
    val spec = LocalThemeVisualSpec.current

    val beadsTarget = (summary?.beadsCostPercent ?: 0.0).toFloat().coerceIn(0f, 100f)
    val charmsTarget = (summary?.charmsCostPercent ?: 0.0).toFloat().coerceIn(0f, 100f)
    val extrasTarget = (summary?.extrasCostPercent ?: 0.0).toFloat().coerceIn(0f, 100f)
    val profitTarget = (summary?.profitPercent ?: 0.0).toFloat().coerceIn(0f, 100f)

    val beadsPercent by animateFloatAsState(beadsTarget, MotionTokens.shortTween(), label = "beadsPct")
    val charmsPercent by animateFloatAsState(charmsTarget, MotionTokens.shortTween(), label = "charmsPct")
    val extrasPercent by animateFloatAsState(extrasTarget, MotionTokens.shortTween(), label = "extrasPct")
    val profitPercent by animateFloatAsState(profitTarget, MotionTokens.shortTween(), label = "profitPct")

    val hasAnyCost = (summary?.finalSellingPrice ?: 0.0) > 0.0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(spec.badgeShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (beadsPercent > 0.05f) {
                val base = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(beadsPercent)
                        .background(OklchBrush.horizontalGradient(listOf(base, OklchColor.shiftLightness(base, 0.07f)), stepsPerSegment = 4))
                )
            }
            if (charmsPercent > 0.05f) {
                val base = extendedColors.roseGold
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(charmsPercent)
                        .background(OklchBrush.horizontalGradient(listOf(base, OklchColor.shiftLightness(base, 0.07f)), stepsPerSegment = 4))
                )
            }
            if (extrasPercent > 0.05f) {
                val base = extendedColors.emeraldAccent
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(extrasPercent)
                        .background(OklchBrush.horizontalGradient(listOf(base, OklchColor.shiftLightness(base, 0.07f)), stepsPerSegment = 4))
                )
            }
            if (profitPercent > 0.05f) {
                val base = extendedColors.profitGreen
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(profitPercent)
                        .background(OklchBrush.horizontalGradient(listOf(base, OklchColor.shiftLightness(base, 0.07f)), stepsPerSegment = 4))
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (!hasAnyCost || beadsTarget > 0f) {
                LegendItem(color = MaterialTheme.colorScheme.primary, label = "Beads ${beadsTarget.toInt()}%")
            }
            if (!hasAnyCost || charmsTarget > 0f) {
                LegendItem(color = extendedColors.roseGold, label = "Charms ${charmsTarget.toInt()}%")
            }
            if (!hasAnyCost || extrasTarget > 0f) {
                LegendItem(color = extendedColors.emeraldAccent, label = "Extras ${extrasTarget.toInt()}%")
            }
            LegendItem(color = extendedColors.profitGreen, label = "Profit ${profitTarget.toInt()}%")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
