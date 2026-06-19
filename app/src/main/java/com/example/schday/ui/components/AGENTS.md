<!-- Parent: ../AGENTS.md -->

# ui/components/

Reusable, theme-aware composables shared across feature screens.

## Key Files

| File | Purpose |
|------|---------|
| `GlowDialog.kt` | `GlowDialog` — a themed Material 3 `Dialog` wrapper. Renders a rounded, bordered, elevated `Card` surface (24dp corners, semi-transparent surface) with slots for `title`, `content`, and up to three buttons (`confirmButton`, `dismissButton?`, `neutralButton?`). |
| `GlowDatePicker.kt` | `GlowDatePickerDialog` — a custom calendar date picker `Dialog`. Themed via the active `GlowTheme`, with prev/next month navigation, localized day headers, and confirm/cancel actions. |

## Usage

- Both composables accept the active `GlowTheme` (or theme-derived colors) so their styling follows the selected app theme.
- `GlowDialog` replaces the default `AlertDialog` with the app's visual language; used by `TodoTab`, `ImportCoursesScreen`, and `SettingsTab`.
- `GlowDatePickerDialog` provides a localized, themed date selection (semester and homework date pickers).

## Dependencies

### Internal
- `GlowTheme` enum and `MaterialTheme` color scheme from `theme/Theme.kt`

### External
- Jetpack Compose `androidx.compose.ui.window.Dialog` / `DialogProperties`
- Material 3 `Card`, `CardDefaults`, `BorderStroke`, `RoundedCornerShape`
