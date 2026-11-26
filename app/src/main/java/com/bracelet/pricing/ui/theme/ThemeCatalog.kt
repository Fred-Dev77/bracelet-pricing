package com.bracelet.pricing.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Central catalog defining color schemes, typography, shapes, card surface treatments,
 * and background canvases for all 15 [AppThemeId] themes.
 */
object ThemeCatalog {

    private fun buildTypography(
        displayFamily: FontFamily = FontFamily.Default,
        bodyFamily: FontFamily = FontFamily.Default,
        headlineTracking: Double = 0.0,
        labelTracking: Double = 0.0,
        titleWeight: FontWeight = FontWeight.SemiBold
    ): Typography {
        return Typography(
            headlineLarge = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = headlineTracking.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = displayFamily,
                fontWeight = titleWeight,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = headlineTracking.sp
            ),
            titleLarge = TextStyle(
                fontFamily = displayFamily,
                fontWeight = titleWeight,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = (headlineTracking * 0.6).sp
            ),
            titleMedium = TextStyle(
                fontFamily = displayFamily,
                fontWeight = titleWeight,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = (headlineTracking * 0.4).sp
            ),
            titleSmall = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (labelTracking * 0.5).sp
            ),
            bodyLarge = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            bodySmall = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp
            ),
            labelLarge = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = labelTracking.sp
            ),
            labelMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = labelTracking.sp
            ),
            labelSmall = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                letterSpacing = labelTracking.sp
            )
        )
    }

    private fun roundedShapes(small: Int, medium: Int, large: Int) = Shapes(
        extraSmall = RoundedCornerShape(small.dp),
        small = RoundedCornerShape(small.dp),
        medium = RoundedCornerShape(medium.dp),
        large = RoundedCornerShape(large.dp),
        extraLarge = RoundedCornerShape(large.dp)
    )

    private val lightExtended = ExtendedColors(
        profitGreen = ProfitGreen,
        roseGold = RoseGold,
        emeraldAccent = EmeraldAccent,
        warningAmber = WarningAmber
    )

    private val darkExtended = ExtendedColors(
        profitGreen = ProfitGreenDark,
        roseGold = RoseGoldDarkAccent,
        emeraldAccent = EmeraldDarkAccent,
        warningAmber = WarningAmberDark
    )

    private val specs: Map<AppThemeId, ThemeVisualSpec> by lazy {
        AppThemeId.entries.associateWith { createSpec(it) }
    }

    fun specFor(themeId: AppThemeId): ThemeVisualSpec = specs.getValue(themeId)

    private fun createSpec(themeId: AppThemeId): ThemeVisualSpec = when (themeId) {
        // 1. LIGHT (OKLCH balanced Amethyst + alpha borders)
        AppThemeId.LIGHT -> {
            val bg = OklchColor.toColor(0.982f, 0.004f, 255f)
            val surface = Color.White
            val surfaceVar = OklchColor.toColor(0.955f, 0.008f, 255f)
            val scheme = lightColorScheme(
                primary = AmethystPrimary,
                onPrimary = Color.White,
                primaryContainer = AmethystLight,
                onPrimaryContainer = AmethystDark,
                secondary = EmeraldAccent,
                onSecondary = Color.White,
                secondaryContainer = EmeraldLight,
                onSecondaryContainer = Color(0xFF065F46),
                tertiary = RoseGold,
                onTertiary = Color.White,
                tertiaryContainer = RoseGoldLight,
                onTertiaryContainer = Color(0xFF78350F),
                background = bg,
                onBackground = DarkSlate,
                surface = surface,
                onSurface = DarkSlate,
                surfaceVariant = surfaceVar,
                onSurfaceVariant = MediumSlate,
                outline = Color.Black.copy(alpha = 0.14f),
                error = CostRed,
                onError = Color.White
            )
            ThemeVisualSpec(
                id = AppThemeId.LIGHT,
                isDark = false,
                colorScheme = scheme,
                extendedColors = lightExtended,
                typography = Typography,
                shapes = roundedShapes(8, 16, 22),
                cardShape = RoundedCornerShape(16.dp),
                cardCornerRadius = 16.dp,
                cardStyle = CardRenderStyle.STANDARD,
                backgroundStyle = BackgroundRenderStyle.SOLID,
                backgroundColors = listOf(bg),
                cardBorderColor = Color.Black.copy(alpha = 0.08f),
                cardBorderWidth = 0.75.dp,
                chromeBarBorderColor = Color.Black.copy(alpha = 0.08f),
                cardElevation = 1.dp
            )
        }

        // 2. DARK (OKLCH lightness depth tiers + top-edge rim + alpha borders)
        AppThemeId.DARK -> {
            val lvl0 = OklchColor.toColor(0.185f, 0.024f, 260f)
            val lvl1 = OklchColor.shiftLightness(lvl0, +0.055f)
            val lvl2 = OklchColor.shiftLightness(lvl0, +0.105f)
            val lvl3 = OklchColor.shiftLightness(lvl0, +0.080f)
            val scheme = darkColorScheme(
                primary = AmethystTintDark,
                onPrimary = Color(0xFF2E1065),
                primaryContainer = AmethystDark,
                onPrimaryContainer = AmethystLight,
                secondary = EmeraldDarkAccent,
                onSecondary = Color(0xFF022C22),
                secondaryContainer = EmeraldDarkContainer,
                onSecondaryContainer = EmeraldLight,
                tertiary = RoseGoldDarkAccent,
                onTertiary = Color(0xFF451A03),
                tertiaryContainer = RoseGoldDarkContainer,
                onTertiaryContainer = RoseGoldLight,
                background = lvl0,
                onBackground = Color(0xFFF8FAFC),
                surface = lvl1,
                onSurface = Color(0xFFF8FAFC),
                surfaceVariant = lvl2,
                onSurfaceVariant = LightSlate,
                outline = Color.White.copy(alpha = 0.18f),
                error = ErrorDark,
                onError = Color(0xFF450A0A),
                errorContainer = ErrorDarkContainer,
                onErrorContainer = Color(0xFFFEE2E2)
            )
            ThemeVisualSpec(
                id = AppThemeId.DARK,
                isDark = true,
                colorScheme = scheme,
                extendedColors = darkExtended,
                typography = Typography,
                shapes = roundedShapes(8, 16, 22),
                cardShape = RoundedCornerShape(16.dp),
                cardCornerRadius = 16.dp,
                cardStyle = CardRenderStyle.STANDARD,
                backgroundStyle = BackgroundRenderStyle.SOLID,
                backgroundColors = listOf(lvl0),
                cardFillColor = lvl1,
                cardBorderColor = Color.White.copy(alpha = 0.10f),
                cardBorderWidth = 0.75.dp,
                chromeBarColor = lvl3,
                chromeBarBorderColor = Color.White.copy(alpha = 0.11f),
                surfaceLevel0 = lvl0,
                surfaceLevel1 = lvl1,
                surfaceLevel2 = lvl2,
                surfaceLevel3 = lvl3,
                topEdgeHighlight = Color.White.copy(alpha = 0.13f),
                cardElevation = 0.dp
            )
        }

        // 3. PASTEL PINK
        AppThemeId.PASTEL_PINK -> {
            val scheme = lightColorScheme(
                primary = Color(0xFFD63384),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFCE7F3),
                onPrimaryContainer = Color(0xFF831843),
                secondary = Color(0xFFEC4899),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFDE2F3),
                onSecondaryContainer = Color(0xFF9D174D),
                tertiary = Color(0xFFC084FC),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFF3E8FF),
                onTertiaryContainer = Color(0xFF6B21A8),
                background = Color(0xFFFFF1F6),
                onBackground = Color(0xFF4A1930),
                surface = Color(0xFFFFFAFC),
                onSurface = Color(0xFF4A1930),
                surfaceVariant = Color(0xFFFCE7F0),
                onSurfaceVariant = Color(0xFF8E4A68),
                outline = Color(0xFFF5BDD7),
                error = Color(0xFFBE123C),
                onError = Color.White,
                errorContainer = Color(0xFFFFE4E6),
                onErrorContainer = Color(0xFF881337)
            )
            ThemeVisualSpec(
                id = AppThemeId.PASTEL_PINK,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF15803D),
                    roseGold = Color(0xFFDB2777),
                    emeraldAccent = Color(0xFF0D9488),
                    warningAmber = Color(0xFFD97706)
                ),
                typography = buildTypography(),
                shapes = roundedShapes(14, 20, 26),
                cardShape = RoundedCornerShape(20.dp),
                cardCornerRadius = 20.dp,
                cardStyle = CardRenderStyle.STANDARD,
                backgroundStyle = BackgroundRenderStyle.SOFT_GRADIENT,
                backgroundColors = listOf(Color(0xFFFFF0F6), Color(0xFFFFE4EF), Color(0xFFFDEBF7)),
                cardFillColor = Color(0xFFFFFAFC),
                cardBorderColor = Color(0xFFF8C6DD),
                cardBorderWidth = 1.dp,
                shadowColor = Color(0x22D63384),
                chromeBarColor = Color(0xFFFFF5F9),
                chromeBarBorderColor = Color(0xFFF5BDD7),
                cardElevation = 2.dp
            )
        }

        // 4. CLAYMORPHISM
        AppThemeId.CLAYMORPHISM -> {
            val scheme = lightColorScheme(
                primary = Color(0xFF5B5CE6),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDDE2FF),
                onPrimaryContainer = Color(0xFF2B2C8A),
                secondary = Color(0xFF10B981),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD1FAE5),
                onSecondaryContainer = Color(0xFF065F46),
                tertiary = Color(0xFFF97316),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFFFEDD5),
                onTertiaryContainer = Color(0xFF9A3412),
                background = Color(0xFFE7ECFA),
                onBackground = Color(0xFF1F2442),
                surface = Color(0xFFF4F7FF),
                onSurface = Color(0xFF1F2442),
                surfaceVariant = Color(0xFFE0E7FA),
                onSurfaceVariant = Color(0xFF525B84),
                outline = Color(0xFFC5CFE8),
                error = Color(0xFFE11D48),
                onError = Color.White,
                errorContainer = Color(0xFFFFE4E6),
                onErrorContainer = Color(0xFF881337)
            )
            ThemeVisualSpec(
                id = AppThemeId.CLAYMORPHISM,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF059669),
                    roseGold = Color(0xFFEA580C),
                    emeraldAccent = Color(0xFF0891B2),
                    warningAmber = Color(0xFFD97706)
                ),
                typography = buildTypography(titleWeight = FontWeight.Bold),
                shapes = roundedShapes(16, 24, 28),
                cardShape = RoundedCornerShape(24.dp),
                cardCornerRadius = 24.dp,
                cardStyle = CardRenderStyle.CLAYMORPHISM,
                backgroundStyle = BackgroundRenderStyle.SOFT_GRADIENT,
                backgroundColors = listOf(Color(0xFFE5EBFA), Color(0xFFEDF0FD), Color(0xFFE2E8F8)),
                cardFillColor = Color(0xFFF6F8FF),
                cardBorderColor = Color(0xFFFFFFFF),
                cardBorderWidth = 1.5.dp,
                shadowColor = Color(0x364F5B9E),
                highlightColor = Color(0xE6FFFFFF),
                accentDecorationColor = Color(0xFFCDD6F4),
                chromeBarColor = Color(0xFFF1F4FD),
                chromeBarBorderColor = Color(0xFFD5DDF4),
                cardElevation = 0.dp
            )
        }

        // 5. NEO-BRUTALISM
        AppThemeId.NEO_BRUTALISM -> {
            val scheme = lightColorScheme(
                primary = Color(0xFFE11D48),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFE500),
                onPrimaryContainer = Color(0xFF111111),
                secondary = Color(0xFF2563EB),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFA7F3D0),
                onSecondaryContainer = Color(0xFF111111),
                tertiary = Color(0xFFFF6B00),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFFFD6A5),
                onTertiaryContainer = Color(0xFF111111),
                background = Color(0xFFFFF8DC),
                onBackground = Color(0xFF111111),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF111111),
                surfaceVariant = Color(0xFFF6EFD2),
                onSurfaceVariant = Color(0xFF333333),
                outline = Color(0xFF111111),
                error = Color(0xFFDC2626),
                onError = Color.White,
                errorContainer = Color(0xFFFECACA),
                onErrorContainer = Color(0xFF111111)
            )
            ThemeVisualSpec(
                id = AppThemeId.NEO_BRUTALISM,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF15803D),
                    roseGold = Color(0xFFEA580C),
                    emeraldAccent = Color(0xFF047857),
                    warningAmber = Color(0xFFB45309)
                ),
                typography = buildTypography(titleWeight = FontWeight.ExtraBold, labelTracking = 0.25),
                shapes = roundedShapes(4, 6, 8),
                cardShape = RoundedCornerShape(6.dp),
                cardCornerRadius = 6.dp,
                cardStyle = CardRenderStyle.NEO_BRUTALISM,
                backgroundStyle = BackgroundRenderStyle.SOLID,
                backgroundColors = listOf(Color(0xFFFFF8DC)),
                cardFillColor = Color(0xFFFFFFFF),
                cardBorderColor = Color(0xFF111111),
                cardBorderWidth = 2.5.dp,
                shadowColor = Color(0xFF111111),
                chromeBarColor = Color(0xFFFFF8DC),
                chromeBarBorderColor = Color(0xFF111111),
                cardElevation = 0.dp
            )
        }

        // 6. SCRAPBOOK
        AppThemeId.SCRAPBOOK -> {
            val scheme = lightColorScheme(
                primary = Color(0xFFB85336),
                onPrimary = Color(0xFFFFFBF5),
                primaryContainer = Color(0xFFF4D9C6),
                onPrimaryContainer = Color(0xFF5A2313),
                secondary = Color(0xFF4E7A5B),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD7E8DA),
                onSecondaryContainer = Color(0xFF21402B),
                tertiary = Color(0xFFD08C3E),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFF6E4C1),
                onTertiaryContainer = Color(0xFF5D3B10),
                background = Color(0xFFF1E6D2),
                onBackground = Color(0xFF33261D),
                surface = Color(0xFFFFFDF7),
                onSurface = Color(0xFF33261D),
                surfaceVariant = Color(0xFFEFE3CE),
                onSurfaceVariant = Color(0xFF6B5846),
                outline = Color(0xFFC2AE91),
                error = Color(0xFFB91C1C),
                onError = Color.White,
                errorContainer = Color(0xFFFEE2E2),
                onErrorContainer = Color(0xFF7F1D1D)
            )
            ThemeVisualSpec(
                id = AppThemeId.SCRAPBOOK,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF3F734F),
                    roseGold = Color(0xFFB85336),
                    emeraldAccent = Color(0xFF4E7A5B),
                    warningAmber = Color(0xFFB8741F)
                ),
                typography = buildTypography(displayFamily = FontFamily.Serif),
                shapes = roundedShapes(6, 10, 14),
                cardShape = RoundedCornerShape(10.dp),
                cardCornerRadius = 10.dp,
                cardStyle = CardRenderStyle.SCRAPBOOK,
                backgroundStyle = BackgroundRenderStyle.SCRAPBOOK_PAPER,
                backgroundColors = listOf(Color(0xFFF1E6D2), Color(0xFFE9DAC0)),
                cardFillColor = Color(0xFFFFFDF7),
                cardBorderColor = Color(0xFFB79B74),
                cardBorderWidth = 1.25.dp,
                shadowColor = Color(0x285A4329),
                accentDecorationColor = Color(0xCCEDB9A3), // pastel masking tape
                chromeBarColor = Color(0xFFF8F1E3),
                chromeBarBorderColor = Color(0xFFC7B293),
                cardElevation = 1.dp
            )
        }

        // 7. Y2K AESTHETIC
        AppThemeId.Y2K -> {
            val scheme = lightColorScheme(
                primary = Color(0xFFD6008D),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFD6F0),
                onPrimaryContainer = Color(0xFF75004C),
                secondary = Color(0xFF0088B8),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFCFF4FF),
                onSecondaryContainer = Color(0xFF004C69),
                tertiary = Color(0xFF7C3AED),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFE5DBFF),
                onTertiaryContainer = Color(0xFF3B1385),
                background = Color(0xFFDCE4F4),
                onBackground = Color(0xFF151933),
                surface = Color(0xFFF2F6FF),
                onSurface = Color(0xFF151933),
                surfaceVariant = Color(0xFFD8E3FA),
                onSurfaceVariant = Color(0xFF455078),
                outline = Color(0xFF8FA7D9),
                error = Color(0xFFE11D48),
                onError = Color.White,
                errorContainer = Color(0xFFFFE4E6),
                onErrorContainer = Color(0xFF881337)
            )
            ThemeVisualSpec(
                id = AppThemeId.Y2K,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF059669),
                    roseGold = Color(0xFFD6008D),
                    emeraldAccent = Color(0xFF0088B8),
                    warningAmber = Color(0xFFD97706)
                ),
                typography = buildTypography(
                    displayFamily = FontFamily.Monospace,
                    bodyFamily = FontFamily.SansSerif,
                    headlineTracking = 0.4,
                    labelTracking = 0.3
                ),
                shapes = roundedShapes(10, 16, 22),
                cardShape = RoundedCornerShape(16.dp),
                cardCornerRadius = 16.dp,
                cardStyle = CardRenderStyle.Y2K,
                backgroundStyle = BackgroundRenderStyle.Y2K_CYBER,
                backgroundColors = listOf(Color(0xFFD9E6FA), Color(0xFFEAD9FA), Color(0xFFD3F1FA)),
                cardFillColor = Color(0xE8F6F9FF),
                cardBorderColor = Color(0xFF8AA4D6),
                cardBorderWidth = 1.5.dp,
                shadowColor = Color(0x337C3AED),
                highlightColor = Color(0xCCFFFFFF),
                accentDecorationColor = Color(0xFF00C2FF),
                chromeBarColor = Color(0xE6EEF4FF),
                chromeBarBorderColor = Color(0xFF8FA7D9),
                cardElevation = 0.dp
            )
        }

        // 8. PIXEL ART
        AppThemeId.PIXEL_ART -> {
            val scheme = darkColorScheme(
                primary = Color(0xFFFFD166),
                onPrimary = Color(0xFF1A1633),
                primaryContainer = Color(0xFF3E3A73),
                onPrimaryContainer = Color(0xFFFFE9B0),
                secondary = Color(0xFF06D6A0),
                onSecondary = Color(0xFF062C22),
                secondaryContainer = Color(0xFF144A45),
                onSecondaryContainer = Color(0xFF9BF6DF),
                tertiary = Color(0xFFFF5D8F),
                onTertiary = Color(0xFF330615),
                tertiaryContainer = Color(0xFF5C1E3A),
                onTertiaryContainer = Color(0xFFFFC2D4),
                background = Color(0xFF1A1B36),
                onBackground = Color(0xFFF4F6FF),
                surface = Color(0xFF26294F),
                onSurface = Color(0xFFF4F6FF),
                surfaceVariant = Color(0xFF35396B),
                onSurfaceVariant = Color(0xFFB8C0E8),
                outline = Color(0xFF7B82CF),
                error = Color(0xFFFF6B6B),
                onError = Color(0xFF2B0808),
                errorContainer = Color(0xFF631E26),
                onErrorContainer = Color(0xFFFFD6D6)
            )
            ThemeVisualSpec(
                id = AppThemeId.PIXEL_ART,
                isDark = true,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF06D6A0),
                    roseGold = Color(0xFFFF5D8F),
                    emeraldAccent = Color(0xFF38BDF8),
                    warningAmber = Color(0xFFFFD166)
                ),
                typography = buildTypography(
                    displayFamily = FontFamily.Monospace,
                    bodyFamily = FontFamily.Monospace,
                    headlineTracking = 0.5,
                    labelTracking = 0.4,
                    titleWeight = FontWeight.Bold
                ),
                shapes = roundedShapes(0, 0, 0),
                cardShape = RoundedCornerShape(0.dp),
                cardCornerRadius = 0.dp,
                cardStyle = CardRenderStyle.PIXEL_ART,
                backgroundStyle = BackgroundRenderStyle.PIXEL_GRID,
                backgroundColors = listOf(Color(0xFF1A1B36), Color(0xFF222446)),
                cardFillColor = Color(0xFF26294F),
                cardBorderColor = Color(0xFF8E96EA),
                cardBorderWidth = 2.dp,
                shadowColor = Color(0xFF0D0E20),
                highlightColor = Color(0x55FFFFFF),
                chromeBarColor = Color(0xFF202242),
                chromeBarBorderColor = Color(0xFF8E96EA),
                cardElevation = 0.dp
            )
        }

        // 9. GLASSMORPHISM
        AppThemeId.GLASSMORPHISM -> {
            val scheme = darkColorScheme(
                primary = Color(0xFF93C5FD),
                onPrimary = Color(0xFF0B1F42),
                primaryContainer = Color(0x557C3AED),
                onPrimaryContainer = Color(0xFFF3E8FF),
                secondary = Color(0xFF5EEAD4),
                onSecondary = Color(0xFF042F2E),
                secondaryContainer = Color(0x4414B8A6),
                onSecondaryContainer = Color(0xFFCCFBF1),
                tertiary = Color(0xFFF9A8D4),
                onTertiary = Color(0xFF4A0E2E),
                tertiaryContainer = Color(0x44EC4899),
                onTertiaryContainer = Color(0xFFFCE7F3),
                background = Color(0xFF0D142B),
                onBackground = Color(0xFFF8FAFC),
                surface = Color(0x28FFFFFF),
                onSurface = Color(0xFFF8FAFC),
                surfaceVariant = Color(0x22E2E8F0),
                onSurfaceVariant = Color(0xFFD6E0F5),
                outline = Color(0x55FFFFFF),
                error = Color(0xFFFCA5A5),
                onError = Color(0xFF450A0A),
                errorContainer = Color(0x55EF4444),
                onErrorContainer = Color(0xFFFEE2E2)
            )
            ThemeVisualSpec(
                id = AppThemeId.GLASSMORPHISM,
                isDark = true,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF6EE7B7),
                    roseGold = Color(0xFFF9A8D4),
                    emeraldAccent = Color(0xFF5EEAD4),
                    warningAmber = Color(0xFFFCD34D)
                ),
                typography = buildTypography(),
                shapes = roundedShapes(12, 20, 24),
                cardShape = RoundedCornerShape(20.dp),
                cardCornerRadius = 20.dp,
                cardStyle = CardRenderStyle.GLASSMORPHISM,
                backgroundStyle = BackgroundRenderStyle.AURORA_GLASS,
                backgroundColors = listOf(Color(0xFF0B1126), Color(0xFF1A1446), Color(0xFF0E293B)),
                cardFillColor = Color(0x24FFFFFF),
                cardBorderColor = Color(0x5CFFFFFF),
                cardBorderWidth = 1.dp,
                highlightColor = Color(0x38FFFFFF),
                shadowColor = Color(0x33000000),
                chromeBarColor = Color(0xD8151D3B),
                chromeBarBorderColor = Color(0x44FFFFFF),
                cardElevation = 0.dp
            )
        }

        // 10. NEUMORPHISM
        AppThemeId.NEUMORPHISM -> {
            val baseSurface = Color(0xFFE6ECF2)
            val scheme = lightColorScheme(
                primary = Color(0xFF4F46E5),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD8DDF8),
                onPrimaryContainer = Color(0xFF282282),
                secondary = Color(0xFF0D9488),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFCDEEEB),
                onSecondaryContainer = Color(0xFF0F4C46),
                tertiary = Color(0xFFD97706),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFF6E7CE),
                onTertiaryContainer = Color(0xFF6B3C06),
                background = baseSurface,
                onBackground = Color(0xFF222B38),
                surface = baseSurface,
                onSurface = Color(0xFF222B38),
                surfaceVariant = Color(0xFFDCE3EC),
                onSurfaceVariant = Color(0xFF586578),
                outline = Color(0xFFC5D0DE),
                error = Color(0xFFDC2626),
                onError = Color.White,
                errorContainer = Color(0xFFFADBD8),
                onErrorContainer = Color(0xFF7F1D1D)
            )
            ThemeVisualSpec(
                id = AppThemeId.NEUMORPHISM,
                isDark = false,
                colorScheme = scheme,
                extendedColors = lightExtended,
                typography = buildTypography(),
                shapes = roundedShapes(12, 18, 24),
                cardShape = RoundedCornerShape(18.dp),
                cardCornerRadius = 18.dp,
                cardStyle = CardRenderStyle.NEUMORPHISM,
                backgroundStyle = BackgroundRenderStyle.SOLID,
                backgroundColors = listOf(baseSurface),
                cardFillColor = baseSurface,
                cardBorderColor = Color(0x99FFFFFF),
                cardBorderWidth = 1.dp,
                shadowColor = Color(0xFFBAC6D6),
                highlightColor = Color(0xFFFFFFFF),
                chromeBarColor = baseSurface,
                chromeBarBorderColor = Color(0xFFCFD8E4),
                cardElevation = 0.dp
            )
        }

        // 11. BENTO GRID
        AppThemeId.BENTO_GRID -> {
            val scheme = lightColorScheme(
                primary = Color(0xFF2563EB),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF1E3A8A),
                secondary = Color(0xFF111827),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE5E7EB),
                onSecondaryContainer = Color(0xFF111827),
                tertiary = Color(0xFF7C3AED),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFEDE9FE),
                onTertiaryContainer = Color(0xFF4C1D95),
                background = Color(0xFFF2F3F7),
                onBackground = Color(0xFF111827),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF111827),
                surfaceVariant = Color(0xFFF5F6FA),
                onSurfaceVariant = Color(0xFF525866),
                outline = Color(0xFFE1E4EC),
                error = Color(0xFFDC2626),
                onError = Color.White,
                errorContainer = Color(0xFFFEE2E2),
                onErrorContainer = Color(0xFF991B1B)
            )
            ThemeVisualSpec(
                id = AppThemeId.BENTO_GRID,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF16A34A),
                    roseGold = Color(0xFFEA580C),
                    emeraldAccent = Color(0xFF0891B2),
                    warningAmber = Color(0xFFD97706)
                ),
                typography = buildTypography(headlineTracking = -0.3, titleWeight = FontWeight.Bold),
                shapes = roundedShapes(12, 18, 24),
                cardShape = RoundedCornerShape(18.dp),
                cardCornerRadius = 18.dp,
                cardStyle = CardRenderStyle.BENTO_GRID,
                backgroundStyle = BackgroundRenderStyle.SOLID,
                backgroundColors = listOf(Color(0xFFF2F3F7)),
                cardFillColor = Color(0xFFFFFFFF),
                cardBorderColor = Color(0xFFDDE1EA),
                cardBorderWidth = 1.dp,
                chromeBarColor = Color(0xFFFFFFFF),
                chromeBarBorderColor = Color(0xFFE1E4EC),
                cardElevation = 0.dp
            )
        }

        // 12. MINIMALISM
        AppThemeId.MINIMALISM -> {
            val scheme = lightColorScheme(
                primary = Color(0xFF18181B),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE4E4E7),
                onPrimaryContainer = Color(0xFF18181B),
                secondary = Color(0xFF52525B),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFF4F4F5),
                onSecondaryContainer = Color(0xFF27272A),
                tertiary = Color(0xFF71717A),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFE4E4E7),
                onTertiaryContainer = Color(0xFF27272A),
                background = Color(0xFFFAFAFA),
                onBackground = Color(0xFF18181B),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF18181B),
                surfaceVariant = Color(0xFFF4F4F5),
                onSurfaceVariant = Color(0xFF71717A),
                outline = Color(0xFFE4E4E7),
                error = Color(0xFFB91C1C),
                onError = Color.White,
                errorContainer = Color(0xFFFEE2E2),
                onErrorContainer = Color(0xFF7F1D1D)
            )
            ThemeVisualSpec(
                id = AppThemeId.MINIMALISM,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF15803D),
                    roseGold = Color(0xFF52525B),
                    emeraldAccent = Color(0xFF3F3F46),
                    warningAmber = Color(0xFFA16207)
                ),
                typography = buildTypography(headlineTracking = -0.2, titleWeight = FontWeight.Medium),
                shapes = roundedShapes(6, 8, 12),
                cardShape = RoundedCornerShape(8.dp),
                cardCornerRadius = 8.dp,
                cardStyle = CardRenderStyle.MINIMALISM,
                backgroundStyle = BackgroundRenderStyle.SOLID,
                backgroundColors = listOf(Color(0xFFFAFAFA)),
                cardFillColor = Color(0xFFFFFFFF),
                cardBorderColor = Color(0xFFE4E4E7),
                cardBorderWidth = 0.75.dp,
                chromeBarColor = Color(0xFFFFFFFF),
                chromeBarBorderColor = Color(0xFFE4E4E7),
                cardElevation = 0.dp
            )
        }

        // 13. LUXURY TYPOGRAPHY
        AppThemeId.LUXURY_TYPOGRAPHY -> {
            val scheme = darkColorScheme(
                primary = Color(0xFFD4AF37),
                onPrimary = Color(0xFF1A1407),
                primaryContainer = Color(0xFF3B3019),
                onPrimaryContainer = Color(0xFFF5E6B8),
                secondary = Color(0xFFC9A66B),
                onSecondary = Color(0xFF1C1509),
                secondaryContainer = Color(0xFF2D251A),
                onSecondaryContainer = Color(0xFFEDE0C8),
                tertiary = Color(0xFFE5C185),
                onTertiary = Color(0xFF1C1408),
                tertiaryContainer = Color(0xFF352919),
                onTertiaryContainer = Color(0xFFF7E5C4),
                background = Color(0xFF12100E),
                onBackground = Color(0xFFF6F1E7),
                surface = Color(0xFF1B1815),
                onSurface = Color(0xFFF6F1E7),
                surfaceVariant = Color(0xFF26221D),
                onSurfaceVariant = Color(0xFFB8AA95),
                outline = Color(0xFF574931),
                error = Color(0xFFE57373),
                onError = Color(0xFF2C0909),
                errorContainer = Color(0xFF4A1919),
                onErrorContainer = Color(0xFFFFD6D6)
            )
            ThemeVisualSpec(
                id = AppThemeId.LUXURY_TYPOGRAPHY,
                isDark = true,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF81C784),
                    roseGold = Color(0xFFE5C185),
                    emeraldAccent = Color(0xFF80CBC4),
                    warningAmber = Color(0xFFD4AF37)
                ),
                typography = buildTypography(
                    displayFamily = FontFamily.Serif,
                    bodyFamily = FontFamily.Serif,
                    headlineTracking = 0.8,
                    labelTracking = 0.6,
                    titleWeight = FontWeight.SemiBold
                ),
                shapes = roundedShapes(4, 6, 8),
                cardShape = RoundedCornerShape(6.dp),
                cardCornerRadius = 6.dp,
                cardStyle = CardRenderStyle.LUXURY_TYPOGRAPHY,
                backgroundStyle = BackgroundRenderStyle.SOFT_GRADIENT,
                backgroundColors = listOf(Color(0xFF12100E), Color(0xFF1A1611), Color(0xFF100E0C)),
                cardFillColor = Color(0xFF1B1815),
                cardBorderColor = Color(0x88D4AF37),
                cardBorderWidth = 0.85.dp,
                chromeBarColor = Color(0xFF161310),
                chromeBarBorderColor = Color(0x55D4AF37),
                cardElevation = 0.dp
            )
        }

        // 14. CONCEPTUAL SKETCH
        AppThemeId.CONCEPTUAL_SKETCH -> {
            val scheme = lightColorScheme(
                primary = Color(0xFF1D4ED8),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF1E3A8A),
                secondary = Color(0xFF2D333B),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFEAECEF),
                onSecondaryContainer = Color(0xFF1F2328),
                tertiary = Color(0xFFD97706),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFFEF3C7),
                onTertiaryContainer = Color(0xFF78350F),
                background = Color(0xFFFAF8F2),
                onBackground = Color(0xFF22262C),
                surface = Color(0xFFFFFEFA),
                onSurface = Color(0xFF22262C),
                surfaceVariant = Color(0xFFF0EDE4),
                onSurfaceVariant = Color(0xFF575E68),
                outline = Color(0xFF474E57),
                error = Color(0xFFB91C1C),
                onError = Color.White,
                errorContainer = Color(0xFFFEE2E2),
                onErrorContainer = Color(0xFF7F1D1D)
            )
            ThemeVisualSpec(
                id = AppThemeId.CONCEPTUAL_SKETCH,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF15803D),
                    roseGold = Color(0xFFD97706),
                    emeraldAccent = Color(0xFF0F766E),
                    warningAmber = Color(0xFFB45309)
                ),
                typography = buildTypography(displayFamily = FontFamily.Monospace, bodyFamily = FontFamily.SansSerif),
                shapes = roundedShapes(4, 6, 8),
                cardShape = RoundedCornerShape(6.dp),
                cardCornerRadius = 6.dp,
                cardStyle = CardRenderStyle.CONCEPTUAL_SKETCH,
                backgroundStyle = BackgroundRenderStyle.SKETCH_DOT_GRID,
                backgroundColors = listOf(Color(0xFFFAF8F2)),
                cardFillColor = Color(0xF5FFFEFA),
                cardBorderColor = Color(0xFF2F353D),
                cardBorderWidth = 1.4.dp,
                shadowColor = Color(0x332F353D),
                accentDecorationColor = Color(0x44DC2626), // notebook margin line
                chromeBarColor = Color(0xFFFAF8F2),
                chromeBarBorderColor = Color(0xFF474E57),
                cardElevation = 0.dp
            )
        }

        // 15. WABI-SABI
        AppThemeId.WABI_SABI -> {
            val organicCardShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 10.dp,
                bottomEnd = 20.dp,
                bottomStart = 12.dp
            )
            val scheme = lightColorScheme(
                primary = Color(0xFF8C543A),
                onPrimary = Color(0xFFFAF7F2),
                primaryContainer = Color(0xFFE7D7C8),
                onPrimaryContainer = Color(0xFF4A2A1B),
                secondary = Color(0xFF556B53),
                onSecondary = Color(0xFFFAF7F2),
                secondaryContainer = Color(0xFFDCE4D8),
                onSecondaryContainer = Color(0xFF283827),
                tertiary = Color(0xFF9E8458),
                onTertiary = Color(0xFFFAF7F2),
                tertiaryContainer = Color(0xFFECE3D0),
                onTertiaryContainer = Color(0xFF4D3E23),
                background = Color(0xFFEEE8DD),
                onBackground = Color(0xFF2F2A24),
                surface = Color(0xFFF7F3EB),
                onSurface = Color(0xFF2F2A24),
                surfaceVariant = Color(0xFFE6DFD2),
                onSurfaceVariant = Color(0xFF6B6257),
                outline = Color(0xFFCBBFA9),
                error = Color(0xFFA63A2B),
                onError = Color.White,
                errorContainer = Color(0xFFF2DDD9),
                onErrorContainer = Color(0xFF5C1E15)
            )
            ThemeVisualSpec(
                id = AppThemeId.WABI_SABI,
                isDark = false,
                colorScheme = scheme,
                extendedColors = ExtendedColors(
                    profitGreen = Color(0xFF4A6B4C),
                    roseGold = Color(0xFF8C543A),
                    emeraldAccent = Color(0xFF556B53),
                    warningAmber = Color(0xFF9E7B3B)
                ),
                typography = buildTypography(displayFamily = FontFamily.Serif, titleWeight = FontWeight.Medium),
                shapes = roundedShapes(10, 16, 20),
                cardShape = organicCardShape,
                cardCornerRadius = 16.dp,
                cardStyle = CardRenderStyle.WABI_SABI,
                backgroundStyle = BackgroundRenderStyle.WABI_SABI_LINEN,
                backgroundColors = listOf(Color(0xFFEEE8DD), Color(0xFFE7E0D3)),
                cardFillColor = Color(0xFFF7F3EB),
                cardBorderColor = Color(0xFFC9BEA9),
                cardBorderWidth = 1.dp,
                shadowColor = Color(0x1E4A3E2F),
                chromeBarColor = Color(0xFFF3EEE4),
                chromeBarBorderColor = Color(0xFFD2C7B4),
                cardElevation = 0.5.dp
            )
        }
    }
}
