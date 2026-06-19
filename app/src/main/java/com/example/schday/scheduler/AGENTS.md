<!-- Parent: ../AGENTS.md -->

# scheduler/

Alarm system for class reminders, auto-mute, and homework deadline notifications.

## Key Files

| File | Purpose |
|------|---------|
| `ClassAlarmReceiver.kt` | Contains three classes: `ClassAlarmReceiver` (BroadcastReceiver handling four alarm actions), `BootReceiver` (reschedules alarms after device reboot), and `AlarmScheduler` (utility object that computes and sets AlarmManager alarms). |
| `AutoMutePolicy.kt` | Pure, unit-tested decision functions for the class-start/class-end auto-mute lifecycle (capture ringer once per session; defer restore while a DND override is active). |

## Alarm Actions

| Action | Behavior |
|--------|----------|
| `ACTION_CLASS_REMINDER` | Posts a high-priority notification N minutes before class start (offset from SharedPreferences `pre_class_reminder_offset`, default 10). |
| `ACTION_CLASS_START` | Activates silent/DND/vibrate mode if `auto_mute_enabled` is true. Captures the current ringer as the restore target ONCE per mute session (gated by `auto_mute_active`) so back-to-back/overlapping classes don't overwrite it with an already-muted value. Decisions via `AutoMutePolicy`. |
| `ACTION_CLASS_END` | Restores the previous ringer/DND filter — unless a manual DND override (`dnd_override_end_time`) is still in force, in which case it reschedules the restore for the override expiry and stays muted. On restore it clears `auto_mute_active` and `dnd_override_end_time`. Decisions via `AutoMutePolicy`. |
| `ACTION_HOMEWORK_REMINDER` | Fires nightly at 20:00. Queries uncompleted homework due within 48 hours and posts a summary notification. Reschedules itself for the next day. |

## Scheduling Logic

- `AlarmScheduler.scheduleTodayAlarms()` reads today's active course slots, looks up period times, and schedules three alarms per slot (reminder, start-mute, end-mute).
- `AlarmScheduler.scheduleHomeworkReminderAlarm()` sets a daily 20:00 recurring alarm.
- Uses `setExactAndAllowWhileIdle` on API 31+ when `canScheduleExactAlarms()` is granted; falls back to `setAndAllowWhileIdle` otherwise.
- `BootReceiver` reschedules all alarms on `ACTION_BOOT_COMPLETED`.

## SharedPreferences Keys

| Key | Type | Default | Purpose |
|-----|------|---------|---------|
| `auto_mute_enabled` | Boolean | `false` | Whether auto-mute activates at class start |
| `auto_mute_active` | Boolean | `false` | True while an app-initiated mute session is in progress (set on first ringer capture, cleared on restore) |
| `auto_mute_type` | Int | `0` | 0=DND, 1=Vibrate, 2=Silent |
| `pre_class_reminder_offset` | Int | `10` | Minutes before class to fire reminder |
| `previous_ringer_mode` | Int | - | Saved ringer mode for restore after class |
| `dnd_override_end_time` | Long | `0` | Epoch millis when a manually-extended DND mute expires; cleared on restore |
