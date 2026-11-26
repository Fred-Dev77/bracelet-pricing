package com.bracelet.pricing.ui.theme

/**
 * Hick's Law category buckets for effortless browsing across all 15 UI themes.
 */
enum class ThemeCategory(val label: String) {
    ALL("All (15)"),
    CORE("Core"),
    TACTILE_3D("Tactile 3D"),
    RETRO_BOLD("Retro & Bold"),
    EDITORIAL_CALM("Editorial & Calm")
}

/**
 * All 15 bespoke UI themes supported by the Bracelet Pricing application.
 */
enum class AppThemeId(
    val displayName: String,
    val tagline: String,
    val category: ThemeCategory
) {
    LIGHT("Light", "Crisp Amethyst daylight", ThemeCategory.CORE),
    DARK("Dark", "Deep slate jewel tones", ThemeCategory.CORE),
    PASTEL_PINK("Pastel Pink", "Soft rose quartz & blush", ThemeCategory.CORE),
    BENTO_GRID("Bento Grid", "Modular high-contrast tiles", ThemeCategory.CORE),

    CLAYMORPHISM("Claymorphism", "Puffy 3D clay & plush depth", ThemeCategory.TACTILE_3D),
    GLASSMORPHISM("Glassmorphism", "Frosted glass over aurora", ThemeCategory.TACTILE_3D),
    NEUMORPHISM("Neumorphism", "Soft embossed light & shadow", ThemeCategory.TACTILE_3D),

    NEO_BRUTALISM("Neo-Brutalism", "Bold ink borders & hard shadows", ThemeCategory.RETRO_BOLD),
    SCRAPBOOK("Scrapbook", "Craft paper, tape & stitches", ThemeCategory.RETRO_BOLD),
    Y2K("Y2K Aesthetic", "Metallic chrome & cyber gloss", ThemeCategory.RETRO_BOLD),
    PIXEL_ART("Pixel Art", "8-bit stepped corners & arcade", ThemeCategory.RETRO_BOLD),

    MINIMALISM("Minimalism", "Quiet monochrome & hairlines", ThemeCategory.EDITORIAL_CALM),
    LUXURY_TYPOGRAPHY("Luxury Typography", "Editorial serif & champagne gold", ThemeCategory.EDITORIAL_CALM),
    CONCEPTUAL_SKETCH("Conceptual Sketch", "Dot-grid notebook & graphite ink", ThemeCategory.EDITORIAL_CALM),
    WABI_SABI("Wabi-Sabi", "Earthy linen & organic calm", ThemeCategory.EDITORIAL_CALM);

    companion object {
        fun fromKey(key: String?): AppThemeId {
            if (key.isNullOrBlank()) return LIGHT
            return entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: LIGHT
        }
    }
}
