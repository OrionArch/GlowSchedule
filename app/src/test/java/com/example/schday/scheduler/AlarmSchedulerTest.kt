package com.example.schday.scheduler

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmSchedulerTest {

    // --- getTriggerTime valid input contract: nonzero ---

    @Test
    fun getTriggerTime_validTime_returnsNonZero() {
        val result = AlarmScheduler.getTriggerTime("08:30")
        assertTrue("Expected a non-zero trigger time for valid '08:30'", result > 0L)
    }

    @Test
    fun getTriggerTime_whitespacePaddedTime_returnsNonZero() {
        // The implementation trims before parsing, so surrounding whitespace is tolerated.
        val result = AlarmScheduler.getTriggerTime("  08 : 30  ")
        assertTrue("Expected a non-zero trigger time for trimmed '  08 : 30  '", result > 0L)
    }

    // --- getTriggerTime malformed input contract: returns 0L ---

    @Test
    fun getTriggerTime_missingColon_returnsZero() {
        val result = AlarmScheduler.getTriggerTime("0830")
        assertEquals(0L, result)
    }

    @Test
    fun getTriggerTime_nonNumeric_returnsZero() {
        val result = AlarmScheduler.getTriggerTime("ab:cd")
        assertEquals(0L, result)
    }

    @Test
    fun getTriggerTime_outOfRangeHour_returnsZero() {
        val result = AlarmScheduler.getTriggerTime("25:00")
        assertEquals(0L, result)
    }

    @Test
    fun getTriggerTime_outOfRangeMinute_returnsZero() {
        val result = AlarmScheduler.getTriggerTime("08:99")
        assertEquals(0L, result)
    }
}
