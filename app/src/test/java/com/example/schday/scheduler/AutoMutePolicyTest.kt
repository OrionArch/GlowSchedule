package com.example.schday.scheduler

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pure-logic tests for the auto-mute lifecycle decisions ([AutoMutePolicy]). These cover the two
 * bug-prone pieces of the class auto-mute flow without a device/AlarmManager:
 *  - the ringer is captured exactly once per mute session (regression for the "consecutive class
 *    start overwrote the original ringer with an already-muted value" bug), and
 *  - a manual DND override defers the restore instead of being clobbered at class end.
 */
class AutoMutePolicyTest {

    // --- decideClassStartAction ---

    @Test
    fun start_autoMuteDisabled_skips() {
        assertEquals(
            ClassStartAction.Skip,
            AutoMutePolicy.decideClassStartAction(autoMuteEnabled = false, muteSessionActive = false)
        )
    }

    @Test
    fun start_autoMuteDisabled_skipsEvenIfSessionActive() {
        assertEquals(
            ClassStartAction.Skip,
            AutoMutePolicy.decideClassStartAction(autoMuteEnabled = false, muteSessionActive = true)
        )
    }

    @Test
    fun start_firstClass_capturesRinger() {
        // No active session -> first mute of the session -> capture the real ringer.
        assertEquals(
            ClassStartAction.CaptureAndMute,
            AutoMutePolicy.decideClassStartAction(autoMuteEnabled = true, muteSessionActive = false)
        )
    }

    @Test
    fun start_backToBackClass_doesNotRecapture() {
        // Regression: a second class starting while the first is still muting must NOT re-capture
        // (which would overwrite previous_ringer_mode with the already-muted value).
        assertEquals(
            ClassStartAction.MuteOnly,
            AutoMutePolicy.decideClassStartAction(autoMuteEnabled = true, muteSessionActive = true)
        )
    }

    // --- decideClassEndAction ---

    @Test
    fun end_autoMuteDisabled_skips() {
        assertEquals(
            ClassEndAction.Skip,
            AutoMutePolicy.decideClassEndAction(autoMuteEnabled = false, overrideEnd = 0L, now = 0L)
        )
    }

    @Test
    fun end_overrideActive_reschedulesAndKeepsMuted() {
        val now = 1_000_000L
        val overrideEnd = now + 60_000L
        assertEquals(
            ClassEndAction.RescheduleOverride,
            AutoMutePolicy.decideClassEndAction(autoMuteEnabled = true, overrideEnd = overrideEnd, now = now)
        )
    }

    @Test
    fun end_overrideExpired_restores() {
        val now = 1_000_000L
        val overrideEnd = now - 1L // already expired
        assertEquals(
            ClassEndAction.Restore,
            AutoMutePolicy.decideClassEndAction(autoMuteEnabled = true, overrideEnd = overrideEnd, now = now)
        )
    }

    @Test
    fun end_noOverride_restores() {
        assertEquals(
            ClassEndAction.Restore,
            AutoMutePolicy.decideClassEndAction(autoMuteEnabled = true, overrideEnd = 0L, now = 1_000_000L)
        )
    }

    @Test
    fun end_overrideExactlyAtNow_restores() {
        // Strict '>': at the exact expiry instant the override is considered spent -> restore.
        val now = 1_000_000L
        assertEquals(
            ClassEndAction.Restore,
            AutoMutePolicy.decideClassEndAction(autoMuteEnabled = true, overrideEnd = now, now = now)
        )
    }
}
