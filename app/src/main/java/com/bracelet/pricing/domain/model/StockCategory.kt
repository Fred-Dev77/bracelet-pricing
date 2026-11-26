package com.bracelet.pricing.domain.model

/**
 * Represents the distinct categories of inventory stock items supported by the application.
 *
 * Each category enforces a tailored set of attributes, cost models, and UI inputs:
 * - [BEAD]: Threadable gemstone, stone, glass, or wooden beads with diameter and pack dimensions.
 * - [CHARM]: Metallic, plastic, or acrylic pendants and charms with single-tap finish choices.
 * - [STRING]: Elastic or non-elastic stringing cord spools tracked by length in meters and partial roll usage.
 * - [PACKAGING]: Retail pouches, cards, and packaging extras priced per individual unit.
 * - [ALL]: Filter specifier representing all items in inventory searches and overviews.
 *
 * @property displayName Human-readable label displayed in UI tabs, dropdowns, and chips.
 */
enum class StockCategory(val displayName: String) {
    /**
     * Filter option to display all items across all inventory categories.
     */
    ALL("All Items"),

    /**
     * Threadable beads of various shapes, diameters, and materials.
     */
    BEAD("Beads"),

    /**
     * Decorative charms and pendants with metallic or custom finishes.
     */
    CHARM("Charms"),

    /**
     * Stringing cord and elastic rolls tracked by spool length in meters.
     */
    STRING("Stringing Cord"),

    /**
     * Retail packaging pouches, header cards, and presentation extras.
     */
    PACKAGING("Packaging & Extras")
}
