<!-- Parent: ../AGENTS.md -->

# theme/

Material 3 theming: color palette, theme composable, and typography.

## Key Files

| File | Purpose |
|------|---------|
| `Color.kt` | Defines light and dark theme color constants, 8 Morandi pastel color pairs (background + matching text), `MorandiColors` hex list, and `getContrastingTextColor()` helper. |
| `Theme.kt` | `GlowScheduleTheme` composable plus the `GlowTheme` enum (4 named themes: Academic Serenity, Deep Charcoal, AMOLED Pop, Vintage Library), each with its own light/dark color scheme. Sets status/navigation bar colors via `SideEffect`. |
| `Type.kt` | Material 3 `Typography` instance. Only `bodyLarge` is explicitly customized; all other styles use Material 3 defaults. |
| `ThemeDecorations.kt` | `Modifier` extensions and composables that apply per-theme visual effects (glow, paper texture, HUD backgrounds, tilt/bounce) driven by the active `GlowTheme`. |

## Decorations & Modifiers

`ThemeDecorations.kt` provides reusable `Modifier` extensions keyed off the active `GlowTheme` (the enum defined in `Theme.kt`):

| Member | Kind | Purpose |
|--------|------|---------|
| `Modifier.glowOrShadow(appTheme, isFeatured, glowColor)` | Modifier | Glow or drop-shadow drawn behind the element, themed per `GlowTheme`. |
| `Modifier.paperTexture(appTheme)` | Modifier | Paper-grain texture overlay (e.g. Vintage Library). |
| `Modifier.hudBackground(appTheme)` | Modifier | HUD-style background panel (Deep/AMOLED themes). |
| `Modifier.interactiveTilt(appTheme)` | Modifier | Pointer-driven 3D tilt for cards/widgets. |
| `Modifier.bounceClickable(...)` | Modifier | Spring-bounce press feedback for clickable elements. |
| `GlowDivider` | Composable | Themed horizontal divider. |

Consumed across the UI: `MainScreen`, `HomeTab`, `TimetableTab`, `TodoTab`, `SettingsTab`.

## Color System

- **Theme colors**: Muted sage-green primary palette with rose secondary and steel-blue tertiary.
- **Course card colors**: 8 Morandi pastel backgrounds with guaranteed-contrast text colors, defined as hex strings in `MorandiColors` list.
- `getContrastingTextColor(hex, isDarkTheme)` returns the matching text `Color` for a given course card background hex.

## Usage

All composables should use `MaterialTheme.colorScheme.*` and `MaterialTheme.typography.*` accessed via `GlowScheduleTheme { ... }` wrapper set in `MainActivity`.
