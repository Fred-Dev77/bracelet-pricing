package com.bracelet.pricing.domain.model

/**
 * Standard wrist fit size classifications based on bracelet inner circumference in centimeters.
 *
 * @property shortLabel Concise size badge label (e.g. "M").
 * @property displayName User-friendly fit name (e.g. "Medium").
 * @property rangeLabel Reference length band shown in sizing tooltips and quotes.
 */
enum class WristFit(
    val shortLabel: String,
    val displayName: String,
    val rangeLabel: String
) {
    EMPTY("—", "No Beads", "0 cm"),
    PETITE("Petite", "Petite / Child", "< 14 cm"),
    XS("XS", "Extra Small", "14–15.5 cm"),
    S("S", "Small", "15.5–16.5 cm"),
    M("M", "Medium • Standard", "16.5–18 cm"),
    L("L", "Large", "18–19.5 cm"),
    XL("XL", "Extra Large", "19.5–21.5 cm"),
    XXL("XXL", "XXL / Anklet", "> 21.5 cm");

    companion object {
        /**
         * Classifies a bracelet inner circumference in centimeters into a standard [WristFit] band.
         */
        fun fromLengthCm(lengthCm: Double): WristFit {
            return when {
                lengthCm <= 0.0 -> EMPTY
                lengthCm < 14.0 -> PETITE
                lengthCm < 15.5 -> XS
                lengthCm < 16.5 -> S
                lengthCm <= 18.0 -> M
                lengthCm <= 19.5 -> L
                lengthCm <= 21.5 -> XL
                else -> XXL
            }
        }
    }
}

/**
 * Domain outcome containing the calculated physical dimensions, wrist fit classification,
 * suggested cutting cord length, and component tallies of a bracelet design.
 *
 * All physical lengths are strictly metric (millimeters and centimeters).
 *
 * @property totalLengthMm Total linear inner circumference in millimeters: `sum(bead.quantityUsed * bead.sizeMm)`.
 * @property totalLengthCm Total linear circumference in centimeters: `totalLengthMm / 10.0`.
 * @property totalBeadsCount Total count of threaded beads across all bead sets in the bracelet.
 * @property totalCharmsCount Total count of decorative charms attached to the bracelet.
 * @property wristFit Categorized wrist fit band derived from [totalLengthCm].
 * @property suggestedCordCm Recommended cord cut length in centimeters (bracelet length + 10 cm knotting slack).
 */
data class SizingResult(
    val totalLengthMm: Double,
    val totalLengthCm: Double,
    val totalBeadsCount: Int,
    val totalCharmsCount: Int,
    val wristFit: WristFit = WristFit.fromLengthCm(totalLengthCm),
    val suggestedCordCm: Double = if (totalLengthCm > 0.0) kotlin.math.ceil(totalLengthCm + 10.0) else 0.0
)
