package com.bracelet.pricing.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Semantic theme-aware accent colors that maintain crisp contrast in both light and dark modes.
 */
@Immutable
data class ExtendedColors(
    val profitGreen: Color,
    val roseGold: Color,
    val emeraldAccent: Color,
    val warningAmber: Color
)

private val DefaultExtendedColors = ExtendedColors(
    profitGreen = ProfitGreen,
    roseGold = RoseGold,
    emeraldAccent = EmeraldAccent,
    warningAmber = WarningAmber
)

val LocalExtendedColors = staticCompositionLocalOf { DefaultExtendedColors }

@Composable
fun BraceletPricingTheme(
    themeId: AppThemeId = AppThemeId.LIGHT,
    content: @Composable () -> Unit
) {
    val visualSpec = ThemeCatalog.specFor(themeId)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !visualSpec.isDark
                insetsController.isAppearanceLightNavigationBars = !visualSpec.isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalThemeVisualSpec provides visualSpec,
        LocalExtendedColors provides visualSpec.extendedColors
    ) {
        MaterialTheme(
            colorScheme = visualSpec.colorScheme,
            typography = visualSpec.typography,
            shapes = visualSpec.shapes,
            content = content
        )
    }
}
