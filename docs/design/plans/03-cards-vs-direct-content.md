# 03 — Cards vs direct content

Fixes the structural half of TODO items 10, 11, 13, 14, 15, 19 (and the card side of 12).
The rule comes from the reference app and the repo's own design record
(`docs/design/visual-hierarchy.md` §3–5, `docs/design/README.md` principle 4): **static content
sits on the page; lists stay rows; a card is a unit of navigation or a group, never decoration.**

Reference implementations (`~/Work/ewt-app-android/core/designsystem/.../EwtComponents.kt`):
- `EwtCard` (lines 233–281): `surface` fill, `BorderStroke(1.dp, outlineVariant)`, radius
  `EwtRadius.xl` = 20 dp, **no elevation**; `tonal` flag uses `surfaceVariant`.
- `EwtSection` (lines 930–939): a section header is a `titleMedium` row on the page — no card.
- `EwtListRow` (lines 975–1013): a row is a transparent `Row` on the page with 12 dp vertical
  padding, optional 24 dp leading icon, title + muted subtitle, trailing slot — no container.
- `EwtProgress` (lines 1160–1180): 8 dp bar, `surfaceVariant` track, `secondary` fill.
- `EwtDivider` (lines 1182–1188): 1 dp `outlineVariant` line.
- `Nesting.kt` concentric rule: inner radius = outer radius − inset (floor 4 dp).

## 1. The rule

| Content kind | Renders as |
|---|---|
| A fact or a group of facts about the page's subject (status, counts, version, uptime, summary) | Directly on the page: section header + rows / text. No card, no border, no fill. |
| A list the user scans (shares, services, users, keys, pools, logs) | Rows directly on the page: transparent background, 12 dp vertical padding, hairline divider between rows only when the list is long (> 4 rows). |
| A unit of navigation (a tappable group that opens something: settings entries, catalog entries) | A card: `surface` + 1 dp `outlineVariant` (40% alpha) border, 20 dp radius, `cardElevation(0.dp)`, 20 dp inner padding. |
| A form | Directly on the page: label + field, 16 dp gaps; fields keep their own outlines. No wrapping card. |
| Sheets, dialogs, the floating nav pill, the back pill | Elevated surfaces — the only places shadows are allowed (1 dp chrome, 6–12 dp dialogs). |

Type roles for the flat page (grounded in `docs/design/visual-hierarchy.md` §1 and Material 3
type roles, https://m3.material.io/styles/typography/applying-type; Android layout basics on
consistent spacing, https://developer.android.com/design/ui/mobile/guides/layout-and-content/layout/basics):

- Section header: **`labelLarge` (14 sp Medium) in `onSurfaceVariant`**, 24 dp of space above,
  8–12 dp below. (This supersedes the older "section header = `titleMedium` `onSurface`" line in
  `visual-hierarchy.md` §1 and the `screens/home.md` outstanding note — TODO 15's finding is
  that `titleMedium` `onSurface` sits at the same size/weight as row titles and reads as body
  text. An eyebrow role — smaller, muted — restores the scan path: hero `displaySmall` 38 >
  row titles `titleMedium` 16 on ink > section labels `labelLarge` 14 muted. Task C4 updates
  the doc.)
- Row title: `titleMedium`, `onSurface`. Row subtitle: `bodySmall`, `onSurfaceVariant`.
- State word: `labelMedium` via `ExpressiveStatusText` (unchanged,
  `data-representation.md`).
- Count: plain text beside/after the section label ("Shares · 4"), never a pill.
- One emphasised element per group; `FontWeight.Bold` is removed wherever the scale already
  carries emphasis (audit in each screen task).

Spacing scale (`EwtSpacing` / `visual-hierarchy.md` §2): 4, 8, 12, 16, 20, 24, 32 dp. Sections
separated by ≥ 24 dp; rows inside a section by 8–12 dp.

## 2. Card treatment (TODO 11)

Every card on a page (post-migration):

```kotlin
Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
)
```

- **Remove every drop shadow on page cards.** Inventory of what currently violates this:
  - `ui/setup/ServerConfigBottomSheet.kt`: `ServerUrlCard` and `SecurityCard`
    `cardElevation(defaultElevation = 2.dp)` (lines 361, 429); the pinned action bar
    `Surface(shadowElevation = 8.dp)` (line 227) and the `ServerSetupScreen` actions
    `Surface(surfaceContainerLow, shadowElevation = 3.dp)` (lines 311–315) — both bars are
    deleted outright by TODO 10 (§4 below), not just de-shadowed.
  - `ui/login/LoginScreen.kt`: `ServerConfigurationPrompt`'s info card
    `cardElevation(defaultElevation = 2.dp)` (line 812) and its button
    `buttonElevation(default 4.dp, pressed 8.dp)` (lines 853–856) → flat card / default
    elevation removed.
  - `ui/homepage/instancesettings/service/ServicesScreen.kt` row cards
    `cardElevation(defaultElevation = 2.dp)` (line 156) → rows, see §6.
  - `ui/components/PullToRefreshContent.kt` pill `shadowElevation = 4.dp` (line 75) → removed by
    task C2 (`02` §3.3).
  - `ui/components/ModernToast.kt` `cardElevation(4.dp)` — toast is floating chrome; keep.
  - `ui/homepage/Homepage.kt` `ShutdownDialog` `shadowElevation = 12.dp`, `tonalElevation =
    6.dp` (lines 750–751) — dialog; keep.
- Buttons keep Material's default elevation behaviour except where a screen pins a custom one
  (login "Configure Server" above); the reference's buttons are flat shapes (`EwtPrimaryButton`
  has no elevation override).
- Nested tiles: concentric rule — inner radius = outer − (padding + border), floor 4 dp
  (`EwtRadius.inner`, `Nesting.kt`). Only relevant where a tile genuinely remains (e.g. app icon
  tiles on Apps, kept per `screens/apps.md`).

## 3. Dashboard (TODO 13) — `ui/homepage/Homepage.kt`

Today: hero card → `SystemOverviewCard` (lines 367–488) wraps the host identity in
`ExpressiveScreenBackground` + a bordered card; storage is one `StorageCard` per pool
(lines 505–566); shares in one `SharesCard` (lines 581–652) with tinted
`surfaceContainerLow` rows; dividers between SMB/NFS sections; quick-action `PillChip`s on
`surfaceContainerHigh` (lines 963–993).

Target structure (hero title comes from `02`; everything below is page content):

1. **System overview — directly on the page.** Remove the `Card` wrapper and
   `ExpressiveScreenBackground` around it (the outstanding item in `screens/home.md`); the
   hostname block renders as the first body content under the hero:
   - hostname `headlineSmall` `onSurface` (drop `FontWeight.Bold` if present);
   - version `bodyMedium` `onSurfaceVariant`; uptime `bodySmall` `onSurfaceVariant`;
   - connection word `ExpressiveStatusText` (unchanged).
   - the 64 dp `surfaceVariant` computer tile is removed with the card (it is decoration);
     if the owner wants a leading identity icon, it becomes a plain 24 dp icon — default: none.
2. **Actions — one row of chips, on the page.** `PillChip` restyled: `Surface(shape =
   RoundedCornerShape(50), color = surfaceContainerHigh)` (now zinc after T1) with `1 dp
   outlineVariant` border, `labelLarge` `onSurface` label, 16 dp icon; or convert to the
   reference's `EwtSecondaryButton` look (transparent + outline). Keep order: Update (when
   present), Performance, Instance Settings, System Information. Keep the existing
   `LazyRow` + `Arrangement.spacedBy(8.dp)`.
3. **Storage (TODO 14) — section header + one row per pool.** Replace `state.poolDetails.forEach
   { StorageCard(...) }` with a single section under a "Storage" header, one compact row per
   pool (all pools, no per-pool cards):
   - row: pool name `titleMedium` `onSurface`; health word `labelMedium` right-aligned
     (error only when unhealthy, warning ink for warnings — matches `data-representation.md`);
   - one bar per pool: `LinearProgressIndicator(height = 8.dp, clip = RoundedCornerShape(4.dp),
     color = secondary, trackColor = surfaceVariant)` (the `EwtProgress` pattern; keep the
     existing animated progress and the > 90% `error` fill rule);
   - used/free/total/fragmentation `ExpressiveKeyValueRow`s are **deleted** from the Dashboard
     (TODO 14: they repeat the pool detail pane one tap away). The tap-through
     (`onPoolClick(pool)`) stays: the whole row is clickable.
   - "Storage details missing" line stays as a muted `bodyMedium` when `size == null`.
4. **Shares — section header + rows on the page.** Un-card `SharesCard`; split into two
   sections ("SMB shares · n", "NFS shares · n" with counts as text, not pills):
   - `SmbShareItem`/`NfsShareItem` rows: remove the `surfaceContainerLow` fill and the 16 dp
     corner `Surface` (rows become transparent `Row`s, 12 dp vertical padding, min height
     56 dp); keep the 40 dp icon tile only if neutralised — default: drop the tile, keep
     name `titleMedium`, path `bodySmall` muted, state word trailing `labelMedium`;
   - the `HorizontalDivider` between SMB and NFS sections is deleted (two sections, spacing
     only);
   - "+ n more…" line and the count in the section header stay;
   - the create-share `ExpressiveIconButton` moves to the section header's trailing slot.
5. Empty states keep their centred icon + text but sit on the page (no `NoStorageCard` card;
   `EmptyShareState` unchanged minus card).

The adaptive (`FlowRow`) branch (`AdaptiveGridLayout`, lines 321–364) is deleted in favour of
the same single-column structure — sections and rows behave the same at all widths because the
body is capped at 840 dp (`02` §2b). (If the owner wants a two-column dashboard on tablets,
that is a separate request; this pass only removes the card-in-card layout.)

## 4. Server setup (TODO 10 + 11) — `ui/setup/ServerConfigBottomSheet.kt`, `ui/setup/OnboardingScaffold.kt`

1. **Actions into the page (TODO 10).** In `ServerSetupScreen` (lines 244–350): the
   `actions` slot of `OnboardingScaffold` renders `Surface(surfaceContainerLow,
   shadowElevation = 3.dp)` → `ActionButtons`. Move `ActionButtons(isConfiguring, isValid,
   showChangeUrlOption, onDismiss, onConfigure)` into the `content` column as the last element,
   after `InfoCard`, separated by `Spacer(24.dp)` (`huge`-adjacent spacing for a footer block).
   Pass `actions = null`. Same for `ServerConfigBottomSheet`'s bottom pinned
   `Surface(surface, shadowElevation = 8.dp)` (lines 224–237): the buttons move into the
   scrolling column, after the cards. `OnboardingScaffold`'s `actions` parameter stays in the
   API (other flows may use it later) but receives nothing here.
2. **Flat cards (TODO 11).** `ServerUrlCard` and `SecurityCard`: remove
   `cardElevation(defaultElevation = 2.dp)`, add `border = BorderStroke(1.dp,
   outlineVariant.copy(alpha = 0.4f))`, keep 20 dp radius and `surface` fill. Card titles
   ("Server Address", "Security Settings") drop the `primary` colour → `onSurface`, role
   `titleMedium` (title colour rule: `visual-hierarchy.md` §4).
3. **`ErrorCard`**: keep `errorContainer` (failure is the one tinted surface,
   `monochrome-theme.md`), drop the `.copy(alpha = 0.3f)` → full `errorContainer`, 16 dp
   radius, no elevation.
4. **`InfoCard`**: `tertiaryContainer.copy(alpha = 0.3f)` → `surface` + 1 dp outline, radius
   16 dp (align with the other cards), keep content.
5. **`ActionButtons`**: keep `OutlinedButton`/`Button` sizes (56 dp) and shapes; remove the
   custom `buttonElevation(4.dp/8.dp)`; primary stays `primary`/`onPrimary`.

## 5. Login (TODO 12) — `ui/login/LoginScreen.kt`

1. **The form card goes away.** `LoginContent`'s `Card(surfaceContainerLow, 24 dp)` (lines
   262–268) is removed; its contents (segmented control, fields, autologin switch) render
   directly in the `OnboardingScaffold` content column with `Arrangement.spacedBy(16.dp)`.
   The `HorizontalDivider` under the segmented row (line 296) is deleted with it.
2. **Segmented control.** Replace `SingleChoiceSegmentedButtonRow` + `loginSegmentColors()`
   (lines 273–294, 507–514) with the reference's `EwtSegmentedChoice` pattern
   (`EwtComponents.kt` lines 1088–1131): a `Row(spacedBy(8.dp))` of two equal-weight `Surface`s,
   `shape = CircleShape`, selected = `primary`/`onPrimary`, unselected =
   `surfaceVariant`/`onSurfaceVariant`, `labelLarge` text, animate colour with
   `MaterialTheme.motionScheme.fastEffectsSpec()`. One consistent control, no half-outline
   look, no checkmark. (If a worker prefers to keep the Material `SegmentedButton` row, the
   minimum acceptable form is `SegmentedButtonDefaults.colors(activeContainerColor = primary,
   activeContentColor = onPrimary, activeBorderColor = primary, inactiveContainerColor =
   surfaceVariant, inactiveContentColor = onSurfaceVariant, inactiveBorderColor =
   outlineVariant)` — both selected and unselected get a fill; never transparent halves.)
3. **Fields.** `loginFieldColors()` (lines 497–504) keeps `surface` containers (now zinc via
   T1); field shape stays `RoundedCornerShape(14.dp)`. Fields sit directly on the page.
4. **TotpScreen**: same treatment — remove the `surfaceContainerLow` card (lines 561–627),
   put the title/field/button column directly in the scaffold content.
5. **`ServerInfoSection`** (lines 703–745): remove the `surfaceVariant.copy(alpha = 0.3f)`
   card + 8 dp radius; render as a plain row: "Accessing from:" `labelMedium` muted, server URL
   `bodyMedium` `onSurface` (drop `primary`), tappable as today.
6. **`ServerConfigurationPrompt`** (lines 747–895): the gradient `surface → surfaceContainer`
   background becomes flat `background`; the `primaryContainer` icon tile stays (identity mark,
   see open question 3 in `00-overview.md`) but pairs with `onPrimaryContainer` (zinc after
   T1); the info card flattens per §2; the "First time?" hint line drops `primary` →
   `onSurfaceVariant`.
7. **`ConnectionStatusCard`** (lines 667–700) is already a text line; keep (it matches
   `screens/auth-login.md`'s proposal).

## 6. Instance settings (TODO 19 + 18) — `ui/homepage/instancesettings/**`

1. **Icons without circular backgrounds, larger.** `InstanceConfigCard` (lines 294–315 of
   `InstanceConfigScreen.kt`): delete the 48 dp `CircleShape` `surfaceVariant` tile; render the
   icon directly in the row at **28 dp**, `tint = onSurfaceVariant`, then
   `Spacer(16.dp)`, then the text column (unchanged `bodyLarge` Medium + `bodySmall` muted).
   Keep the 20 dp card padding and the trailing chevron/switch. The same change applies to
   every list row in `instancesettings/**` that uses a `CircleShape` tile — verified call sites:
   - `services/ServicesScreen.kt` line 171 (44 dp circle, `surfaceVariant`/error tint)
   - `users/UserListScreen.kt` line 475; `apikeys/ApiKeyListScreen.kt` line 229
     (`sc.value.copy(alpha = 0.1f)` tint); `alertservice/AlertServicesListScreen.kt` line 327;
     `audit/AuditLogsScreen.kt` line 306; `boot/BootScreen.kt` lines 200/291,
     `boot/BootEnvironmentsScreen.kt` line 253; `network/NetworkScreen.kt` line 302;
     `systeminformation/SystemInformationScreen.kt` line 112;
     `appimages/IxVolumeListScreen.kt` line 165 (`secondaryContainer`);
     `alertservice/AlertClassesConfigScreen.kt` line 256; `cloudsync/CloudSyncScreen.kt`
     line 227.
   In every case: tile deleted, icon 24–28 dp on the row, `onSurfaceVariant` tint (error tint
   only where the state is a failure, matching `data-representation.md`).
2. **Section titles.** `InstanceConfigSection` titles (line 266: `titleMedium` `primary`)
   → `labelLarge` `onSurfaceVariant` eyebrow (§1) — they are section labels, not content.
3. **List rows blend.** Where a list screen fills rows with `surfaceContainerLow`, remove the
   fill (transparent rows + spacing; divider when > 4 rows). Cards remain only for the
   settings-entry pattern (`InstanceConfigCard`) and detail heroes (`DetailHeroCard`), which are
   navigation units.
4. The hero title/back pill come from `02` (InstanceConfigScreen is a flagship, task F3).

## 7. What deliberately stays carded

- `DetailHeroCard` on detail pages (a navigation/grouping unit, `screens/*.md` proposals).
- `ExpressiveEntryCard`-style settings rows and `InstanceConfigCard` (navigation units).
- App/VM/container catalog entry cards (`screens/apps.md`, `screens/vms-containers.md`:
  the grid keeps its cards; the icon tile is identity, kept neutral).
- Sheets and dialogs (`ExpressiveChoiceSheet`, `ShutdownDialog`, `AlertsBottomSheet`).
- Theme picker preview swatches (data, `screens/settings.md`).

## 8. Verify

Per screen after its task, in light and dark:

1. No drop shadows on any page card (long-press/scroll and look for the halo; Layout Inspector
   shows `elevation` 0).
2. Static blocks (system overview, about info, summaries) have no border and no fill — they sit
   on `background`.
3. Rows: transparent, 12 dp padding, hairline dividers only on long lists; tap targets ≥ 48 dp
   (56 dp rows).
4. Section headers read as labels: smaller and muted vs row titles; one emphasised element per
   group; no `FontWeight.Bold` remains on migrated screens.
5. Storage block: every pool appears as a row with a single bar; no used/free/total/
   fragmentation rows on the Dashboard (they remain on the pool detail screen).
6. Instance settings rows: icons sit on the row (no circle behind), visibly larger than 24 dp
   (28 dp), neutral tint.
