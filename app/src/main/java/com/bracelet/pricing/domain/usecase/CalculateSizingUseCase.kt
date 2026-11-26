package com.bracelet.pricing.domain.usecase

import com.bracelet.pricing.domain.engine.BraceletSizingEngine
import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.SizingResult

/**
 * Use case that encapsulates bracelet dimension calculations by delegating to [BraceletSizingEngine].
 */
class CalculateSizingUseCase {

    /**
     * Calculates the linear inner circumference and component counts for a bracelet design.
     *
     * @param beadSets List of [BeadSet] components contributing to the threaded strand circumference.
     * @param charms List of [CharmItem] accents included in the design.
     * @return [SizingResult] with metric length in millimeters and centimeters, and component counts.
     */
    operator fun invoke(
        beadSets: List<BeadSet>,
        charms: List<CharmItem>
    ): SizingResult {
        return BraceletSizingEngine.calculateSizing(beadSets, charms)
    }
}
