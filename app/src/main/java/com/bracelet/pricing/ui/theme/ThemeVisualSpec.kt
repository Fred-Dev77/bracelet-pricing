package com.bracelet.pricing.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Surface rendering treatment applied to [com.bracelet.pricing.ui.components.ThemedCard]
 * and navigation bars to deliver each aesthetic authentically.
 */
enum class CardRenderStyle {
    STANDARD,
    CLAYMORPHISM,
    NEO_BRUTALISM,
    SCRAPBOOK,
    Y2K,
    PIXEL_ART,
    GLASSMORPHISM,
    NEUMORPHISM,
    BENTO_GRID,
    MINIMALISM,
    LUXURY_TYPOGRAPHY,
    CONCEPTUAL_SKETCH,
    WABI_SABI
}

/**
 * Full-screen canvas backdrop style rendered behind transparent screen Scaffolds.
 */
enum class BackgroundRenderStyle {
    SOLID,
    SOFT_GRADIENT,
    AURORA_GLASS,
    Y2K_CYBER,
    SCRAPBOOK_PAPER,
    PIXEL_GRID,
    SKETCH_DOT_GRID,
    WABI_SABI_LINEN
}

/**
 * Complete visual design token specification for a single [AppThemeId], incorporating:
 * - OKLCH dark-mode lightness elevation tiers (`surfaceLevel0..3`) + overhead `topEdgeHighlight`
 * - Perceptual alpha borders (`cardBorderColor`, `alphaDividerColor`)
 * - Concentric nested geometry helpers (`innerSurfaceShape`, `controlShape`, `badgeShape`)
 */
@Immutable
data class ThemeVisualSpec(
    val id: AppThemeId,
    val isDark: Boolean,
    val colorScheme: ColorScheme,
    val extendedColors: ExtendedColors,
    val typography: Typography,
    val shapes: Shapes,
    val cardShape: Shape = RoundedCornerShape(14.dp),
    val cardCornerRadius: Dp = 14.dp,
    val cardStyle: CardRenderStyle = CardRenderStyle.STANDARD,
    val backgroundStyle: BackgroundRenderStyle = BackgroundRenderStyle.SOLID,
    val backgroundColors: List<Color> = listOf(colorScheme.background),
    val cardFillColor: Color = colorScheme.surface,
    val cardBorderColor: Color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.09f),
    val cardBorderWidth: Dp = 1.dp,
    val shadowColor: Color = Color.Black.copy(alpha = 0.14f),
    val highlightColor: Color = Color.White.copy(alpha = 0.75f),
    val accentDecorationColor: Color = colorScheme.primaryContainer,
    val chromeBarColor: Color = colorScheme.surface,
    val chromeBarBorderColor: Color = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
    val cardElevation: Dp = 1.5.dp,
    // Dark Mode OKLCH lightness elevation tiers (level 0 canvas -> 1 card -> 2 inset -> 3 modal/sticky)
    val surfaceLevel0: Color = colorScheme.background,
    val surfaceLevel1: Color = cardFillColor,
    val surfaceLevel2: Color = if (isDark) {
        OklchColor.shiftLightness(colorScheme.surface, +0.055f, chromaScale = 0.95f)
    } else {
        colorScheme.surfaceVariant.copy(alpha = 0.45f)
    },
    val surfaceLevel3: Color = if (isDark) {
        OklchColor.shiftLightness(colorScheme.surface, +0.095f, chromaScale = 0.95f)
    } else {
        chromeBarColor
    },
    val topEdgeHighlight: Color = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.55f),
    val alphaDividerColor: Color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
) {
    /**
     * Optically concentric shape for containers nested inside a card with [insetPadding].
     */
    fun innerSurfaceShape(insetPadding: Dp = 10.dp): RoundedCornerShape =
        ConcentricGeometry.innerShape(cardCornerRadius, insetPadding, minRounded = 4.dp)

    /**
     * Concentric control shape for buttons and text inputs inside cards.
     */
    val controlShape: RoundedCornerShape
        get() = ConcentricGeometry.innerShape(cardCornerRadius, 6.dp, minRounded = 4.dp)

    /**
     * Concentric compact shape for pills and badges inside cards.
     */
    val badgeShape: RoundedCornerShape
        get() = ConcentricGeometry.innerShape(cardCornerRadius, 10.dp, minRounded = 4.dp)
}

val LocalThemeVisualSpec = staticCompositionLocalOf<ThemeVisualSpec> {
    ThemeCatalog.specFor(AppThemeId.LIGHT)
}
