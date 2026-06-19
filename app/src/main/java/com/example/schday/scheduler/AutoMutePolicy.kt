package com.example.schday.scheduler

/**
 * Pure decision functions for the class auto-mute lifecycle, extracted from [ClassAlarmReceiver]
 * so the ringer-restore / DND-override state machine is unit-testable without a device or
 * AlarmManager (see `AutoMutePolicyTest`).
 *
 * Core invariant: the user's ORIGINAL ringer mode is captured exactly once per mute session.
 * Without [ClassStartAction.MuteOnly], a back-to-back/overlapping class start would re-read an
 * already-muted ringer and overwrite the saved restore target — so the eventual restore would
 * silently leave the phone muted instead of returning it to the user's chosen profile.
 */
internal object AutoMutePolicy {

    /**
     * Decides what `ACTION_CLASS_START` should do.
     * - auto-mute off -> [ClassStartAction.Skip]
     * - no active mute session -> [ClassStartAction.CaptureAndMute]: capture the current/real
     *   ringer as the restore target, then begin muting and mark the session active.
     * - session already active (another class is mid-mute, or a manual override is in force) ->
     *   [ClassStartAction.MuteOnly]: re-apply the mute but keep the existing restore target.
     */
    fun decideClassStartAction(autoMuteEnabled: Boolean, muteSessionActive: Boolean): ClassStartAction = when {
        !autoMuteEnabled -> ClassStartAction.Skip
        !muteSessionActive -> ClassStartAction.CaptureAndMute
        else -> ClassStartAction.MuteOnly
    }

    /**
     * Decides what `ACTION_CLASS_END` should do.
     * - auto-mute off -> [ClassEndAction.Skip]
     * - a manual DND override is still in force (`overrideEnd > now`) -> [ClassEndAction.RescheduleOverride]:
     *   keep the phone muted and reschedule the restore for [overrideEnd].
     * - otherwise (override expired or none) -> [ClassEndAction.Restore]: restore the saved
     *   ringer, clear the override, and end the mute session.
     */
    fun decideClassEndAction(autoMuteEnabled: Boolean, overrideEnd: Long, now: Long): ClassEndAction = when {
        !autoMuteEnabled -> ClassEndAction.Skip
        overrideEnd > now -> ClassEndAction.RescheduleOverride
        else -> ClassEndAction.Restore
    }
}

/** Outcome of [AutoMutePolicy.decideClassStartAction] for `ACTION_CLASS_START`. */
internal enum class ClassStartAction { Skip, CaptureAndMute, MuteOnly }

/** Outcome of [AutoMutePolicy.decideClassEndAction] for `ACTION_CLASS_END`. */
internal enum class ClassEndAction { Skip, RescheduleOverride, Restore }
