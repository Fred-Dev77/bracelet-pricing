package com.bracelet.pricing.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying all 15 bespoke UI themes in [AppThemeId] and [ThemeCatalog].
 */
class ThemeCatalogTest {

    @Test
    fun testAllFifteenThemesExistAndResolveCleanly() {
        assertEquals(15, AppThemeId.entries.size)

        val uniqueNames = mutableSetOf<String>()
        AppThemeId.entries.forEach { themeId ->
            assertTrue("Theme ${themeId.name} must have display name", themeId.displayName.isNotBlank())
            assertTrue("Theme ${themeId.name} must have tagline", themeId.tagline.isNotBlank())
            assertTrue("Theme names must be unique", uniqueNames.add(themeId.displayName))

            val spec = ThemeCatalog.specFor(themeId)
            assertEquals(themeId, spec.id)
            assertTrue(spec.backgroundColors.isNotEmpty())
        }
    }

    @Test
    fun testFromKeyFallsBackToLight() {
        assertEquals(AppThemeId.LIGHT, AppThemeId.fromKey(null))
        assertEquals(AppThemeId.LIGHT, AppThemeId.fromKey("unknown_theme"))
        assertEquals(AppThemeId.WABI_SABI, AppThemeId.fromKey("WABI_SABI"))
        assertEquals(AppThemeId.GLASSMORPHISM, AppThemeId.fromKey("glassmorphism"))
    }
}
