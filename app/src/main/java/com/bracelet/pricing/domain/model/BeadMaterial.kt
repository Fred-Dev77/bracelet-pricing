package com.bracelet.pricing.domain.model

/**
 * Standard material classifications for beads used in bracelet manufacturing.
 *
 * @property displayName Formatted string for UI dropdown menus and specification sheets.
 */
enum class BeadMaterial(val displayName: String) {
    /**
     * Natural volcanic lava, quartz, agate, tiger eye, and natural mineral stones.
     */
    NATURAL_STONE("Natural Stone / Gemstone"),

    /**
     * Faceted glass, Swarovski-style crystals, and Czech glass beads.
     */
    GLASS_CRYSTAL("Glass / Crystal"),

    /**
     * Polished natural wood, sandalwood, rosewood, and cedar.
     */
    WOOD("Wood / Sandalwood"),

    /**
     * Metallic beads including stainless steel, sterling silver, and brass spacers.
     */
    METAL("Metal / Stainless Steel / Silver"),

    /**
     * Colorful polymer clay discs and vinyl heishi beads.
     */
    POLYMER_CLAY("Polymer Clay / Heishi"),

    /**
     * Lightweight acrylic plastic, resin beads, and neon elements.
     */
    ACRYLIC_RESIN("Acrylic / Resin"),

    /**
     * Natural freshwater pearls and synthetic glass faux pearls.
     */
    PEARL("Freshwater / Faux Pearl"),

    /**
     * Glazed porcelain, terracotta, and ceramic beads.
     */
    CERAMIC("Ceramic / Porcelain"),

    /**
     * Organic materials including coconut shell, mother-of-pearl, and horn.
     */
    SHELL_BONE("Shell / Bone / Coconut"),

    /**
     * Flexible food-grade silicone and rubberized accent beads.
     */
    SILICONE("Silicone / Rubber"),

    /**
     * Miscellaneous or unclassified custom materials.
     */
    OTHER("Other Material");

    companion object {
        /**
         * Resolves a [BeadMaterial] enum from its user-facing display string, defaulting to [NATURAL_STONE].
         *
         * @param name The display string to search for (case-insensitive).
         * @return The matching [BeadMaterial], or [NATURAL_STONE] if unmatched.
         */
        fun fromDisplayName(name: String): BeadMaterial {
            return entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: NATURAL_STONE
        }
    }
}
