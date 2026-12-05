# Monochrome theme

The neutral default palette, why the TrueHub blue/teal theme was removed, and how the tokens map to Material 3 roles.

## Decision

- **Monochrome is the default.** A new install, a user with no saved preference, and a user whose saved preference no longer exists all get `AppTheme.MONOCHROME`.
- **The TrueHub theme is removed.** Its palette (`TrueHubLightColors`, `TrueHubDarkColors`), its enum entry (`AppTheme.TRUEHUB`) and every branch that selected it are gone.
- **Saved preferences that name TrueHub fall back to monochrome.** `Prefs.loadTheme` and `PersonalizationManager.loadForUser` both read the stored name with `AppTheme.valueOf` or `runCatching`, so an unknown name (`TRUEHUB`) resolves to `MONOCHROME` without a migration step.
- The other palettes (Dynamic, Ocean, Forest, Sunset, Lavender) are **kept** for now. Whether to keep them is an open question for the owner (see below).

## Why

1. The app's job is to show the state of a machine. Hue on every control competes with the state a user is looking for; a neutral surface lets the one colour that matters (an error) stand out.
2. The blue/teal theme put a second accent on every primary button, selected item and link. It made status colour ambiguous: a blue "running" and a blue "selected" look the same.
3. The reference app runs a neutral scheme as its only scheme and is the model for this redesign.
4. WCAG 1.4.1 (Use of Color) requires that colour is never the only cue. A neutral base with words for each state meets that without relying on hue.

## Palette

Tokens follow the zinc ramp used by the reference app (`EwtColors`, `EwtDarkColors`). Values are in `ui/theme/AppTheme.kt`.

### Light

| Role | Token | Hex | Use |
|---|---|---|---|
| background | canvas | `#FAFAFA` | Page background |
| surface | paper | `#FFFFFF` | Card and sheet surface |
| surfaceVariant | muted surface | `#F4F4F5` | Icon tiles, chips, tonal fills |
| surfaceContainerLow | (derived) | — | Cards on a list page |
| onSurface | ink | `#18181B` | Titles, values, primary text |
| onSurfaceVariant | muted ink | `#71717A` | Secondary text, labels, metadata |
| primary | ink | `#18181B` | Primary button, selected control |
| onPrimary | canvas | `#FAFAFA` | Text on primary |
| secondary, tertiary | slate | `#52525B` | Secondary emphasis only |
| outline | focus | `#A1A1AA` | Focus ring, disabled icon |
| outlineVariant | border | `#E4E4E7` | Card and divider borders |
| error | danger | `#DC2626` | Failure state only |

### Dark

| Role | Token | Hex |
|---|---|---|
| background | canvas | `#09090B` |
| surface | surface | `#18181B` |
| surfaceVariant | muted surface | `#27272A` |
| onSurface | ink | `#FAFAFA` |
| onSurfaceVariant | muted ink | `#A1A1AA` |
| primary | ink | `#FAFAFA` |
| onPrimary | canvas | `#18181B` |
| outline | — | `#71717A` |
| outlineVariant | border | `#2B2B32` |
| error | danger | `#FF6467` |

Black mode (`isBlackMode`) still overrides the surfaces to true black, as before.

## Token mapping

How the old and new colour use map. "Status colour" means any colour that used to say something about a state.

| Old use | New use |
|---|---|
| `StatusTone.POSITIVE.color()` (green) | `onSurface` text. The word carries the state. |
| `StatusTone.WARNING.color()` (amber) | `onSurface` text. The word carries the state. |
| `StatusTone.INFO.color()` (blue) | `onSurface` text. |
| `StatusTone.NEUTRAL.color()`, `OUTLINE` | `onSurfaceVariant` text. |
| `StatusTone.NEGATIVE.color()` | `error`. The only status colour kept. |
| `primaryContainer` / `secondaryContainer` tints on status pills | Removed. Plain text. |
| Tinted icon tile (`statusColor.copy(alpha = 0.1f)`) | `surfaceVariant` tile with `onSurfaceVariant` icon. Error tile keeps `error`. |
| `containerColor = statusColor.copy(alpha = 0.1f)` on a card | `surfaceContainerLow`. |
| Chart series colour (legend swatch) | Kept. A series colour is data, not status. |
| Quick-action chips (Performance, Update) | `surfaceContainerHigh` fill, `onSurface` label. Action, not status. |

`StatusTone` keeps its enum values so callers can still say what a state means. Only the colour it returns changed.

## Typography and shape

The type scale is centralised in `TrueHubTypography` (`ui/theme/AdaptiveTheme.kt`), which mirrors the reference app. Shapes are unchanged in this pass. See `visual-hierarchy.md` for how the roles are used.

## Open questions for the owner

1. Keep the other colour palettes (Ocean, Forest, Sunset, Lavender, Dynamic), or reduce the picker to Monochrome? This change removes only the TrueHub palette, as asked.
2. Is Dynamic (wallpaper colours) still wanted? It reintroduces hue by design.
3. Should `ui/components/expressive/ExpressiveStatus.kt`'s `StatusTone` be renamed to a neutral "State" concept once the colour roles are settled?
