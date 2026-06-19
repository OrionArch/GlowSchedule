package com.example.schday.ui.screens.edit

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Covers the period-range picker state machine ([nextPeriodRange]) — the F2 fix that made
 * tapping a boundary shrink the range and tapping the interior re-anchor, instead of the old
 * behavior where any tap on/inside a multi-period range collapsed it to a single period.
 */
class PeriodRangeSelectionTest {

    private fun range(start: Int, end: Int) = start to end

    @Test
    fun singleSelected_tapSame_isNoOp() {
        assertEquals(range(3, 3), nextPeriodRange(3, 3, 3))
    }

    @Test
    fun singleSelected_tapAbove_extendsUp() {
        assertEquals(range(1, 3), nextPeriodRange(3, 3, 1))
    }

    @Test
    fun singleSelected_tapBelow_extendsDown() {
        assertEquals(range(3, 7), nextPeriodRange(3, 3, 7))
    }

    @Test
    fun range_tapAboveStart_extendsStart() {
        assertEquals(range(2, 7), nextPeriodRange(3, 7, 2))
    }

    @Test
    fun range_tapBelowEnd_extendsEnd() {
        assertEquals(range(3, 8), nextPeriodRange(3, 7, 8))
    }

    @Test
    fun range_tapStart_shrinksStart() {
        assertEquals(range(4, 7), nextPeriodRange(3, 7, 3))
    }

    @Test
    fun range_tapEnd_shrinksEnd() {
        assertEquals(range(3, 6), nextPeriodRange(3, 7, 7))
    }

    @Test
    fun range_tapInterior_reanchorsToSingle() {
        assertEquals(range(5, 5), nextPeriodRange(3, 7, 5))
    }

    @Test
    fun range_adjacent_shrinkingStartCollapsesToEnd() {
        // range 3-4, tap start(3) -> (3+1)=4 to 4
        assertEquals(range(4, 4), nextPeriodRange(3, 4, 3))
    }

    @Test
    fun range_adjacent_shrinkingEndCollapsesToStart() {
        // range 3-4, tap end(4) -> 3 to (4-1)=3
        assertEquals(range(3, 3), nextPeriodRange(3, 4, 4))
    }

    @Test
    fun range_tapFarAbove_extendsToTappedStart() {
        assertEquals(range(1, 7), nextPeriodRange(3, 7, 1))
    }

    @Test
    fun range_tapFarBelow_extendsToTappedEnd() {
        assertEquals(range(3, 12), nextPeriodRange(3, 7, 12))
    }
}
