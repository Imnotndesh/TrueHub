# 01 — Theme and colours: the complete zinc Material 3 scheme

Fixes the colour half of TODO items 12, 13 and 17. Target file:
`app/src/main/java/com/imnotndesh/truehub/ui/theme/AppTheme.kt` (schemes) and
`app/src/main/java/com/imnotndesh/truehub/ui/theme/AdaptiveTheme.kt` (composition; no changes
needed beyond what exists).

## 1. Root cause, with sources

`MonochromeLightColors = lightColorScheme(...)` and `MonochromeDarkColors = darkColorScheme(...)`
in `AppTheme.kt` (lines 104–152) set only the "classic" roles. Every Material 3 role that is not
passed to `lightColorScheme()`/`darkColorScheme()` falls back to the library default, and the
defaults are **hue-tinted (purple/pink) neutrals**, not greys:

- Default values are defined in `androidx.compose.material3.ColorScheme.kt` →
  `lightColorScheme()`/`darkColorScheme()` parameter defaults, which read from
  `ColorLightTokens`/`ColorDarkTokens` → `PaletteTokens`.
  Sources (androidx-main, the line the app's `1.5.0-alpha23` dependency tracks):
  - https://android.googlesource.com/platform/frameworks/support/+/refs/heads/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/ColorScheme.kt
  - https://android.googlesource.com/platform/frameworks/support/+/refs/heads/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/ColorLightTokens.kt
  - https://android.googlesource.com/platform/frameworks/support/+/refs/heads/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/PaletteTokens.kt
- Material's guidance for these roles: surface containers are a five-step emphasis ramp
  (Lowest < Low < Container < High < Highest; the direction inverts in dark):
  https://m3.material.io/blog/tone-based-surface-color-m3 and https://m3.material.io/styles/color/roles.

### 1a. Exact default values currently leaking (light)

| Role | Default (leaks today) | Library basis |
|---|---|---|
| `surfaceContainerLowest` | `#FFFFFF` | `PaletteTokens.Neutral100` |
| `surfaceContainerLow` | `#F7F2FA` | `PaletteTokens.Neutral96` |
| `surfaceContainer` | `#F3EDF7` | `PaletteTokens.Neutral94` |
| `surfaceContainerHigh` | `#ECE6F0` | `PaletteTokens.Neutral92` |
| `surfaceContainerHighest` | `#E6E0E9` | `PaletteTokens.Neutral90` |
| `surfaceBright` | `#FEF7FF` | `PaletteTokens.Neutral98` |
| `surfaceDim` | `#DED8E1` | `PaletteTokens.Neutral87` |
| `inversePrimary` | `#D0BCFF` | `PaletteTokens.Primary80` |
| `inverseSurface` | `#322F35` | `PaletteTokens.Neutral20` |
| `inverseOnSurface` | `#F5EFF7` | `PaletteTokens.Neutral95` |
| `errorContainer` | `#F9DEDC` | `PaletteTokens.Error90` |
| `onErrorContainer` | `#410E0B` | `PaletteTokens.Error10` |
| `scrim` | `#000000` | `PaletteTokens.Neutral0` |

### 1b. Exact default values currently leaking (dark)

| Role | Default (leaks today) | Library basis |
|---|---|---|
| `surfaceContainerLowest` | `#0F0D13` | `PaletteTokens.Neutral4` |
| `surfaceContainerLow` | `#1D1B20` | `PaletteTokens.Neutral10` |
| `surfaceContainer` | `#211F26` | `PaletteTokens.Neutral12` |
| `surfaceContainerHigh` | `#2B2930` | `PaletteTokens.Neutral17` |
| `surfaceContainerHighest` | `#36343B` | `PaletteTokens.Neutral22` |
| `surfaceBright` | `#3B383E` | `PaletteTokens.Neutral24` |
| `surfaceDim` | `#141218` | `PaletteTokens.Neutral6` |
| `inversePrimary` | `#6750A4` | `PaletteTokens.Primary40` |
| `inverseSurface` | `#E6E0E9` | `PaletteTokens.Neutral90` |
| `inverseOnSurface` | `#322F35` | `PaletteTokens.Neutral20` |
| `errorContainer` | `#8C1D18` | `PaletteTokens.Error30` |
| `onErrorContainer` | `#F9DEDC` | `PaletteTokens.Error90` |
| `scrim` | `#000000` | `PaletteTokens.Neutral0` |

(The "lavender" reported on Login and the Dashboard is exactly `Neutral96/94/92`:
`#F7F2FA`, `#F3EDF7`, `#ECE6F0` — purple-tinted greys.)

### 1c. Blast radius (why this is task T1, before any screen work)

Usage counts in `app/src/main/java/com/imnotndesh/truehub/ui/` (grep `colorScheme.<role>`):

- `surfaceContainerLow`: 67 call sites — login form card, share rows (`SmbShareItem`,
  `NfsShareItem` in `Homepage.kt`), choice sheets (`ExpressiveChoiceSheet`), many list rows.
- `surfaceContainer`: 148 call sites — `ServerConfigurationPrompt` gradient, sheet tracks.
- `surfaceContainerHigh`: 60 call sites — quick-action pills (`PillChip` in `Homepage.kt`),
  floating nav bar (`FloatingBottomBar` in `MainScreen.kt`), action buttons
  (`ExpressiveActionButton`), disabled fills.
- `surfaceContainerHighest`: 17 call sites. `surfaceContainerLowest`: 1 (`ShutdownDialog` track).
- `errorContainer`: 27 call sites (error cards — the *error* tint is intended; only the
  `onErrorContainer` pairing needs to stay legible).

One edit to `AppTheme.kt` turns all of these zinc at once. No screen file needs a colour edit for
this defect.

## 2. The fix — `MonochromeLightColors` (light)

Keep every existing value in `AppTheme.kt` lines 104–127 unchanged, and add the following named
parameters. Basis: the Tailwind zinc ramp (https://tailwindcss.com/docs/colors — the same ramp the
reference app's `EwtColors`/`EwtDarkColors` are drawn from, `core/designsystem/.../EwtTokens.kt`),
plus three documented interpolations (marked ◆) that keep the M3 emphasis ordering
(https://m3.material.io/blog/tone-based-surface-color-m3) on-ramp:

| Parameter | Value | Basis |
|---|---|---|
| `surfaceTint` | `Color(0xFF18181B)` | explicit `primary`; stops tonal-elevation surprises |
| `surfaceBright` | `Color(0xFFFFFFFF)` | always brighter than `surface` |
| `surfaceDim` | `Color(0xFFDEDEE1)` ◆ | zinc tone ~87 (baseline `surfaceDim` is N87) |
| `surfaceContainerLowest` | `Color(0xFFFFFFFF)` | the flat card surface, equal to `surface` |
| `surfaceContainerLow` | `Color(0xFFFAFAFA)` | zinc-50 = the page; rows "blend into the page" (TODO 13) |
| `surfaceContainer` | `Color(0xFFF4F4F5)` | zinc-100 |
| `surfaceContainerHigh` | `Color(0xFFEBEBEF)` ◆ | midpoint zinc-100↔zinc-200; quick-action pills |
| `surfaceContainerHighest` | `Color(0xFFE4E4E7)` | zinc-200 |
| `inverseSurface` | `Color(0xFF18181B)` | zinc-900 |
| `inverseOnSurface` | `Color(0xFFFAFAFA)` | zinc-50 |
| `inversePrimary` | `Color(0xFFFAFAFA)` | reads on the dark inverse surface |
| `errorContainer` | `Color(0xFFFEE2E2)` | Tailwind red-100 |
| `onErrorContainer` | `Color(0xFF7F1D1D)` | Tailwind red-900; 4.5:1 on red-100 |
| `scrim` | `Color(0xFF000000)` | unchanged default, set explicitly |
| `primaryFixed` | `Color(0xFFE4E4E7)` | zinc-200 |
| `primaryFixedDim` | `Color(0xFFD4D4D8)` | zinc-300 |
| `onPrimaryFixed` | `Color(0xFF18181B)` | zinc-900 |
| `onPrimaryFixedVariant` | `Color(0xFF52525B)` | zinc-600 |
| `secondaryFixed`, `secondaryFixedDim`, `onSecondaryFixed`, `onSecondaryFixedVariant` | same four values | the scheme is monochrome |
| `tertiaryFixed`, `tertiaryFixedDim`, `onTertiaryFixed`, `onTertiaryFixedVariant` | same four values | the scheme is monochrome |

Ordering check (light): `#FFFFFF` (Lowest) < `#FAFAFA` (Low) < `#F4F4F5` (Container) < `#EBEBEF`
(High) < `#E4E4E7` (Highest) — strictly increasing emphasis, all neutral, all zinc-derived.

## 3. The fix — `MonochromeDarkColors` (dark)

Keep every existing value in `AppTheme.kt` lines 129–152 unchanged, and add:

| Parameter | Value | Basis |
|---|---|---|
| `surfaceTint` | `Color(0xFFFAFAFA)` | explicit `primary` |
| `surfaceBright` | `Color(0xFF3F3F46)` | zinc-700; always brighter than `surface` and every container |
| `surfaceDim` | `Color(0xFF09090B)` | zinc-950; always dimmer than `surface` |
| `surfaceContainerLowest` | `Color(0xFF09090B)` | zinc-950; darkest container |
| `surfaceContainerLow` | `Color(0xFF18181B)` | zinc-900 = `surface`; rows blend |
| `surfaceContainer` | `Color(0xFF1F1F23)` ◆ | midpoint zinc-900↔zinc-800 |
| `surfaceContainerHigh` | `Color(0xFF27272A)` | zinc-800 |
| `surfaceContainerHighest` | `Color(0xFF323236)` ◆ | midpoint zinc-800↔zinc-700 |
| `inverseSurface` | `Color(0xFFF4F4F5)` | zinc-100 |
| `inverseOnSurface` | `Color(0xFF18181B)` | zinc-900 |
| `inversePrimary` | `Color(0xFF18181B)` | reads on the light inverse surface |
| `errorContainer` | `Color(0xFF991B1B)` | Tailwind red-800 |
| `onErrorContainer` | `Color(0xFFFEE2E2)` | Tailwind red-100; 4.5:1 on red-800 |
| `scrim` | `Color(0xFF000000)` | set explicitly |
| `primaryFixed` … `onTertiaryFixedVariant` | identical values to light (§2) | "fixed" roles are mode-independent by definition |

Ordering check (dark, emphasis = lighter): `#09090B` (Lowest) < `#18181B` (Low) < `#1F1F23`
(Container) < `#27272A` (High) < `#323236` (Highest) < `#3F3F46` (Bright) — strictly increasing.

Contrast checks (WCAG 1.4.3, body text 4.5:1 — https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html):

- Light `onSurface` `#18181B` on `#FAFAFA` ≈ 16.1:1; `onSurfaceVariant` `#71717A` on `#FAFAFA` ≈ 4.7:1.
- Dark `onSurface` `#FAFAFA` on `#09090B` ≈ 18.4:1; `onSurfaceVariant` `#A1A1AA` on `#09090B` ≈ 7.3:1.
- `onErrorContainer` `#7F1D1D` on `#FEE2E2` ≈ 7.5:1; dark `#FEE2E2` on `#991B1B` ≈ 6.0:1.

## 4. Black mode and the other palettes

- `AdaptiveTheme.kt`'s `isBlackMode` override (lines 52–66) already sets its own container ramp
  on top of the scheme; leave it as is. It now only needs to override what a true-black scheme
  intends (it already sets `surface`, `background`, `surfaceDim/Bright`, all five containers and
  `surfaceVariant`).
- **`AppTheme.DYNAMIC`** needs nothing: `dynamicLightColorScheme`/`dynamicDarkColorScheme`
  derive a complete scheme from the system.
- **Ocean, Forest, Sunset, Lavender** have the same unset-token leak as Monochrome had. TODO 17
  scopes the fix to `MonochromeLightColors`/`MonochromeDarkColors`. Completing the other four
  palettes is an owner decision (open question 2 in `00-overview.md`); do **not** invent values for
  them in this work.

## 5. Hard-coded colour inventory (sweep targets, TODO 17's second half)

All remaining `Color(0x…)` literals in `app/src/main/java/com/imnotndesh/truehub/ui/` outside
`theme/`. Disposition per file (execute after T1 lands, in the screen's own migration task):

| File | Literal(s) | Disposition |
|---|---|---|
| `ui/components/expressive/ExpressiveStatus.kt` (line 36) | `0xFFFFB74D`, `0xFF9A5B00` (WARNING tone) | Keep. Warning ink for light/dark; the word carries the state. |
| `ui/alerts/AlertBellButton.kt` (line 63) | `0xFFD32F2F` (critical badge) | Replace with `MaterialTheme.colorScheme.error` — one hue for failure. |
| `ui/alerts/AlertsBottomSheet.kt` | 6 literals (level colours) | Map to `error` (critical/alert) or `onSurface`/`onSurfaceVariant`; no other hues. |
| `ui/settings/screens/ThemeScreen.kt` | 5 literals | Keep: they are the palette previews (a swatch is data, `data-representation.md`). |
| `ui/settings/logging/AppLoggingScreen.kt` | 1 literal | Replace with `onSurfaceVariant`. |
| `ui/utils/AppState.kt` | 1 literal | Inspect; replace with a theme lookup or keep if it is a chart swatch (chart series colour is data). |
| `ui/services/apps/details/marketplace/MarketplaceScreen.kt` | 4 | App icon fallbacks/chart data may keep; UI chrome literals must go. |
| `ui/services/apps/details/appdetails/AppInfoScreen.kt`, `AppInfoPane.kt`, `AppAdvancedInfoScreen.kt` | 4, 2, 2 | Same rule: app icons and chart series are data; surfaces/text go through the scheme. |
| `ui/homepage/instancesettings/apikeys/CreditCardView.kt` | 3 | Decorative credit-card gradient; neutralise to `primary`/`onPrimary` or `surfaceVariant`. |
| `ui/widgets/**` (PoolsWidget, AppUpdatesWidget, QuickLaunchWidget) | 8 | **Out of scope** — Glance widgets have their own colour system (`users-containers-misc.md`). |

Also sweep these non-literal leftovers (they are default-derived or alpha tints on hue):

- `ui/homepage/Homepage.kt`: `StatusTone.WARNING.color()` on the storage status word and the
  warning detail line (lines 522, 562) — allowed (the word carries the state; warning ink only).
- `ui/components/PullToRefreshContent.kt` line 73: `primaryContainer` pill — restyled away in
  task C2 (`02-title-and-page-structure.md` §6).
- `ui/setup/ServerConfigBottomSheet.kt` line 492: `tertiaryContainer.copy(alpha = 0.3f)` on
  `InfoCard` — becomes `surface` + 1 dp outline (TODO 11, see `03` §4).
- `ui/login/LoginScreen.kt` line 711: `surfaceVariant.copy(alpha = 0.3f)` on
  `ServerInfoSection`'s card — becomes a plain row (TODO 12, see `03` §5).
- Any `.copy(alpha = 0.1f/0.12f)` tint on a status colour that remains after the screen tasks
  must be either `error`-based (failure) or removed. Verify with the §6 checks.

## 6. Verify

1. Build: `./gradlew :app:compileGithubDebugKotlin` (repo rule `rules.md` §6: `github` only).
2. Install `assembleGithubDebug`, theme = Monochrome, and check in **both** system light and dark:
   - Login form area, Dashboard quick-action pills, SMB/NFS share rows, floating nav bar, and
     Instance settings surfaces: **no lavender/pink cast** anywhere. Zoom-in or use Layout
     Inspector's colour picker on: login card (before removal), `PillChip`, `SmbShareItem`,
     `FloatingBottomBar`, `InstanceConfigCard` — each must sample a pure grey (R=G=B or
     R=G=B±1 like `#FAFAFA`, `#EBEBEF`, `#27272A`).
   - Dark mode: same pages; containers ascend from `#09090B` to `#323236`, no purple sheen
     (compare against the old `#211F26`/`#2B2930` which carry a blue/violet bias).
   - Black mode (Settings → Theme → Black mode): unchanged behaviour of the true-black override.
3. Error surfaces: force a disconnected state (airplane mode + pull-to-refresh on the Dashboard):
   the error card uses the new `errorContainer`/`onErrorContainer` pairing and remains legible.
4. Grep gates (all must return nothing outside the approved list in §5):
   - `grep -rn "Color(0x" app/src/main/java/com/imnotndesh/truehub/ui --include=*.kt | grep -v theme/ | grep -v widgets | grep -v ThemeScreen` → only the approved files.
5. Dynamic colour sanity: pick `AppTheme.DYNAMIC` with a wallpaper colour; confirm the app still
   follows the system (this task must not have touched it).

## 7. Done means

- `MonochromeLightColors` and `MonochromeDarkColors` define every parameter in §2/§3 (including
  all `*Fixed*` roles), compile clean, and the §6 checks pass in light, dark and black mode.
- No screen file was edited for colour in this task (except the §5 sweep items scheduled into
  their own screen tasks).
