package com.bracelet.pricing.domain.engine

import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.SizingResult
import com.bracelet.pricing.domain.model.WristFit
import kotlin.math.ceil

/**
 * Pure computational engine responsible for linear bracelet sizing and component counting.
 *
 * Computes the physical inner circumference in millimeters and centimeters based purely on threaded bead diameters:
 *
 * $$\text{Total Length (mm)} = \sum_{i=1}^{n} (\text{Bead Quantity}_i \times \text{Bead Diameter mm}_i)$$
 * $$\text{Total Length (cm)} = \frac{\text{Total Length (mm)}}{10.0}$$
 */
object BraceletSizingEngine {

    /**
     * Computes the linear bracelet inner circumference and component counts.
     *
     * @param beadSets List of [BeadSet] components contributing to the threaded strand circumference.
     * @param charms List of [CharmItem] accents (tracked for component count tallies).
     * @return [SizingResult] containing total length in millimeters, centimeters, and component tallies.
     */
    fun calculateSizing(
        beadSets: List<BeadSet>,
        charms: List<CharmItem>
    ): SizingResult {
        var totalLengthMm = 0.0
        var totalBeads = 0
        var totalCharms = 0

        for (beadSet in beadSets) {
            val used = maxOf(0, beadSet.quantityUsed)
            val size = maxOf(0.0, beadSet.sizeMm)
            totalLengthMm += (used * size)
            totalBeads += used
        }

        for (charm in charms) {
            val used = maxOf(0, charm.quantityUsed)
            totalCharms += used
        }

        val totalLengthCm = totalLengthMm / 10.0
        val suggestedCordCm = if (totalLengthCm > 0.0) ceil(totalLengthCm + 10.0) else 0.0

        return SizingResult(
            totalLengthMm = totalLengthMm,
            totalLengthCm = totalLengthCm,
            totalBeadsCount = totalBeads,
            totalCharmsCount = totalCharms,
            wristFit = WristFit.fromLengthCm(totalLengthCm),
            suggestedCordCm = suggestedCordCm
        )
    }
}
