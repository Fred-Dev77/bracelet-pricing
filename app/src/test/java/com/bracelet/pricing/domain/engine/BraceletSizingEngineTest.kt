package com.bracelet.pricing.domain.engine

import com.bracelet.pricing.domain.model.BeadSet
import com.bracelet.pricing.domain.model.CharmItem
import com.bracelet.pricing.domain.model.WristFit
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests verifying linear bracelet inner circumference, wrist fit classification,
 * and suggested cord cut length calculations in [BraceletSizingEngine].
 */
class BraceletSizingEngineTest {

    @Test
    fun testBraceletLengthCalculationPureBeadCircumference() {
        val beadSets = listOf(
            BeadSet(sizeMm = 8.0, quantityUsed = 10),
            BeadSet(sizeMm = 6.0, quantityUsed = 12)
        )
        val charms = listOf(
            CharmItem(unitPrice = 12.0, quantityUsed = 2)
        )

        val result = BraceletSizingEngine.calculateSizing(beadSets, charms)

        assertEquals(152.0, result.totalLengthMm, 0.001)
        assertEquals(15.2, result.totalLengthCm, 0.001)
        assertEquals(22, result.totalBeadsCount)
        assertEquals(2, result.totalCharmsCount)
        assertEquals(WristFit.XS, result.wristFit)
        assertEquals(26.0, result.suggestedCordCm, 0.001)
    }

    @Test
    fun testEmptyBraceletSizing() {
        val result = BraceletSizingEngine.calculateSizing(emptyList(), emptyList())
        assertEquals(0.0, result.totalLengthMm, 0.001)
        assertEquals(0.0, result.totalLengthCm, 0.001)
        assertEquals(0, result.totalBeadsCount)
        assertEquals(0, result.totalCharmsCount)
        assertEquals(WristFit.EMPTY, result.wristFit)
        assertEquals(0.0, result.suggestedCordCm, 0.001)
    }

    @Test
    fun testZeroQuantityBeads() {
        val beadSets = listOf(
            BeadSet(sizeMm = 8.0, quantityUsed = 0),
            BeadSet(sizeMm = 10.0, quantityUsed = 5)
        )
        val result = BraceletSizingEngine.calculateSizing(beadSets, emptyList())
        assertEquals(50.0, result.totalLengthMm, 0.001)
        assertEquals(5.0, result.totalLengthCm, 0.001)
        assertEquals(5, result.totalBeadsCount)
        assertEquals(WristFit.PETITE, result.wristFit)
        assertEquals(15.0, result.suggestedCordCm, 0.001)
    }

    @Test
    fun testWristFitClassificationsAcrossAllBands() {
        assertEquals(WristFit.EMPTY, WristFit.fromLengthCm(0.0))
        assertEquals(WristFit.PETITE, WristFit.fromLengthCm(12.5))
        assertEquals(WristFit.XS, WristFit.fromLengthCm(14.0))
        assertEquals(WristFit.S, WristFit.fromLengthCm(16.0))
        assertEquals(WristFit.M, WristFit.fromLengthCm(17.6))
        assertEquals(WristFit.L, WristFit.fromLengthCm(19.0))
        assertEquals(WristFit.XL, WristFit.fromLengthCm(20.5))
        assertEquals(WristFit.XXL, WristFit.fromLengthCm(23.0))
    }
}
