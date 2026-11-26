package com.bracelet.pricing.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Computes optically concentric nested corner radii (`inner = outer - padding`) so nested
 * containers, chips, and buttons align naturally inside cards across all themes.
 *
 * Preserves sharp `0.dp` corners for geometric themes such as Pixel Art.
 */
object ConcentricGeometry {

    fun innerRadius(outerRadius: Dp, padding: Dp, minRounded: Dp = 4.dp): Dp {
        if (outerRadius <= 0.dp) return 0.dp
        val computed = outerRadius - padding
        return if (computed < minRounded) minRounded.coerceAtMost(outerRadius) else computed
    }

    fun innerShape(outerRadius: Dp, padding: Dp, minRounded: Dp = 4.dp): RoundedCornerShape {
        return RoundedCornerShape(innerRadius(outerRadius, padding, minRounded))
    }
}
