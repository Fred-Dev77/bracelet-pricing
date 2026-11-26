package com.bracelet.pricing.domain.model

/**
 * Geometric profile shapes for beads.
 *
 * @property displayName Formatted string for UI dropdown menus and spec summaries.
 */
enum class BeadShape(val displayName: String) {
    /**
     * Standard spherical round bead (e.g. 4mm, 6mm, 8mm, 10mm round).
     */
    ROUND("Round"),

    /**
     * Donut-like flattened round bead with shorter axial height.
     */
    RONDELLE("Rondelle (Donut)"),

    /**
     * Flat circular disc bead common in clay and vinyl stacks.
     */
    HEISHI("Heishi (Flat Disc)"),

    /**
     * Six-sided cube / square profile.
     */
    CUBE("Cube"),

    /**
     * Elongated cylindrical tube bead.
     */
    CYLINDER("Cylinder / Tube"),

    /**
     * Multi-faceted geometric cut surface.
     */
    FACETED("Faceted Bicone / Rondelle"),

    /**
     * Egg-shaped or elongated rounded ellipse.
     */
    OVAL("Oval / Rice"),

    /**
     * Naturally irregular tumbled nugget or baroque organic shape.
     */
    CHIP_NUGGET("Irregular / Nugget"),

    /**
     * Star, heart, skull, evil eye, or novelty custom shapes.
     */
    SPECIALTY("Specialty / Figurine");

    companion object {
        /**
         * Resolves a [BeadShape] enum from its user-facing display string, defaulting to [ROUND].
         *
         * @param name The display string to search for (case-insensitive).
         * @return The matching [BeadShape], or [ROUND] if unmatched.
         */
        fun fromDisplayName(name: String): BeadShape {
            return entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: ROUND
        }
    }
}
