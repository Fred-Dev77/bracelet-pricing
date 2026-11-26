package com.bracelet.pricing.domain.model

/**
 * Mathematical rounding strategies applied to calculated retail selling prices in South African Rand (R).
 *
 * Prevents awkward decimal change in craft markets and retail settings by snapping unrounded prices upwards.
 *
 * @property displayName Formatted description string used in UI selector chips and radio groups.
 */
enum class RoundingMode(val displayName: String) {
    /**
     * Preserves the exact decimal selling price without rounding (e.g. R34.20 remains R34.20).
     */
    NONE("Exact (No Rounding)"),

    /**
     * Rounds up (ceiling) to the next whole Rand (e.g. R34.20 → R35.00).
     */
    NEXT_R1("Next R1 (e.g. R34.20 → R35)"),

    /**
     * Rounds up (ceiling) to the next multiple of R5 (e.g. R34.20 → R35.00, R36.10 → R40.00).
     */
    NEXT_R5("Next R5 (e.g. R34.20 → R35)"),

    /**
     * Rounds up (ceiling) to the next multiple of R10 (e.g. R34.20 → R40.00).
     */
    NEXT_R10("Next R10 (e.g. R34.20 → R40)"),

    /**
     * Rounds up (ceiling) to a user-specified integer multiple of Rand (e.g. step of R20, R50).
     */
    CUSTOM_N("Custom Nth Rand")
}
