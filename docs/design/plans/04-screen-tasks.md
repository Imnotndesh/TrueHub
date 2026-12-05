# 04 — Screen tasks

Granular, ordered task list. Each task names files and symbols, the exact target style, and its
acceptance criteria. Specs live in the companion documents; this file points at them so a
worker needs no other context:

- Theme values: `01-theme-and-colours.md` (T1)
- Page scaffold/hero/back pill/PTR: `02-title-and-page-structure.md` (C1–C3, migration table §7)
- Card/row/section rules and per-defect transformations: `03-cards-vs-direct-content.md`

**Parallel groups.** Tasks with the same group letter have disjoint file sets and can run
concurrently on separate workers. Phases must complete in order (0 → 1 → 2 → 3 → 4).
Build gate for every task: `./gradlew :app:compileGithubDebugKotlin` (`rules.md` §6).

---

## Phase 0 — Theme

### T1 · Complete zinc schemes
- File: `ui/theme/AppTheme.kt` (`MonochromeLightColors`, `MonochromeDarkColors`).
- Change: add every parameter listed in `01` §2 (light) and §3 (dark), values verbatim.
- Acceptance: `01` §6 checks pass in light, dark, black mode; no screen file changed.
- Group: **solo** (blocks everything).

## Phase 1 — Shared components

### C1 · Create `CollapsingScreen`
- New file `ui/components/CollapsingScreen.kt`, spec `02` §2 (API, hero item, back pill, error
  item, body slots, status fade, progress derivation).
- Acceptance: compiles with zero callers; a temporary `@Preview` (removed before finishing)
  shows hero, pill and fade in light + dark.

### C2 · Restyle the morphing pull indicator
- File: `ui/components/PullToRefreshContent.kt` (`MorphingRefreshIndicator`, lines 52–94).
- Change: `02` §3.3 — drop the pill `Surface`/refresh icon/`primaryContainer` fill/4 dp shadow;
  keep `LoadingIndicator(40.dp, primary)` with the scale/alpha graphics layer.
- Acceptance: pull on any PTR screen shows one morphing indicator under the status bar; no
  rounded pill appears; `PullToRefreshContent` API unchanged (callers compile untouched).

### C3 · Extract `ExpressiveIconButton`
- Move `ExpressiveIconButton` (`UnitedScreenHeader.kt` lines 345–383) to new file
  `ui/components/ExpressiveIconButton.kt`; `UnitedScreenHeader.kt` re-imports it (or the five
  external users update their import: `Homepage.kt`, `homepage/details/ShareInfoScreen.kt`,
  `instancesettings/cloudsync/CloudSyncDetailScreen.kt`,
  `instancesettings/globalvirt/GlobalVirtSettingsScreen.kt`,
  `services/apps/details/appdetails/AppInfoScreen.kt`).
- Acceptance: compiles; `ExpressiveIconButton` survives the later header deletion.

### C4 · Update the design docs
- `docs/design/visual-hierarchy.md` §1: add the section-header role row
  ("section header: `labelLarge`, `onSurfaceVariant`, 24 dp above / 8–12 dp below; eyebrow, not
  a title") and note it supersedes the `titleMedium` section-header wording.
- `docs/design/screens/home.md`, `screens/instances-system.md`, `screens/settings.md`:
  strike the matching "Outstanding" lines these plans resolve.
- Acceptance: docs state the rules this code now follows.

Phase 1 is **solo-ordered** (C1 → C2/C3/C4 may interleave); no screen task may start before
C1+C2 land.

---

## Phase 2 — Flagship screens (F1–F5 fully parallel)

### F1 · Home / Dashboard  (TODO 13, 14, 15, 16, 18)
Files: `ui/homepage/Homepage.kt`, `ui/MainScreen.kt`.
1. Replace `UnifiedScreenHeader(title = "Dashboard", …)` (Homepage.kt line 118) with
   `CollapsingScreen(title = "Dashboard", subtitle = "Welcome back", onBack = {},
   showBack = false, headerTrailing = { AlertsBellButton(manager); settings icon; power icon },
   onRefresh = { viewModel.refresh() }, refreshing = isRefreshing, error = …,
   onDismissError = …)`; body content from `03` §3. The `PullToRefreshBox` at line 129 is
   removed (the scaffold owns refresh now). `HomeUiState.Loading/Error` branches render in the
   body slots.
2. De-card the system overview, actions chips, storage rows (all pools, one bar each), share
   rows, empty states — exactly `03` §3 items 1–5. Delete `AdaptiveGridLayout` +
   `SectionItem` (lines 321–364, 995–998) and the per-pool `StorageCard` card body.
3. Section headers "Storage", "SMB shares · n", "NFS shares · n" as `labelLarge` eyebrows
   (`03` §1) via `ExpressiveSectionHeader` (restyle `ui/components/expressive/ExpressiveSection.kt`
   lines 34–57: `labelLarge` + `onSurfaceVariant`, keep `semantics { heading() }`).
4. `MainScreen.kt` chrome: `FloatingBottomBar` pill `Surface(surfaceContainerHigh,
   shadowElevation = 3.dp)` → keep shape/height, `color = surface`,
   `border = BorderStroke(1.dp, outlineVariant)`, `shadowElevation = 1.dp`;
   `FloatingNavItem` selected fill `secondaryContainer` → `primary` with `onPrimary` content;
   search button `primaryContainer` → `primary`/`onPrimary`. (Zinc after T1 makes these neutral
   anyway; this pins them.)
5. Acceptance: `03` §8 all pass on Home in light + dark; pull-to-refresh shows one indicator;
   hero title collapses; storage lists **every** pool as a row with one bar; no
   used/free/total/fragmentation rows on the Dashboard; power dialog still opens from the hero
   row; grep: `Homepage.kt` no longer imports `UnifiedScreenHeader`, `Card` (unless the shutdown
   dialog keeps it — it does), or `surfaceContainerLow`.

### F2 · Apps  (TODO 18)
Files: `ui/services/apps/AppsScreen.kt`.
1. Replace `UnifiedScreenHeader` (line 360) with `CollapsingScreen(title = "Applications",
   subtitle = selection-count string as today, onBack = {}, showBack = false,
   headerTrailing = { AlertsBellButton(manager); marketplace button (flat) },
   lazyContent = { … })`. The marketplace `IconButton` loses its `primaryContainer` container →
   `ExpressiveIconButton` transparent with `onSurfaceVariant` tint.
2. `ExpressiveFilterBar` (line 384) becomes the first body item under the hero (its own
   `contentPadding(horizontal = 16.dp)` stays).
3. `PullToRefreshContent` call (line 392) is removed; its `when` branches move into
   `lazyContent` (skeleton/empty/`AppsContent`) — the scaffold's `PullToRefreshBox` replaces it
   (`onRefresh = { appsScreenViewModel.refresh() }`, `refreshing = uiState.isRefreshing`).
4. `ServiceCard` (line 799) already matches the card rule (`03` §2) — no change except keeping
   it that way; selected/selection borders unchanged (selection state, not decoration).
5. Acceptance: apps list scrolls under the hero; one PTR indicator; grid/list modes unchanged
   in behaviour; FAB and selection menu untouched; grep: no `UnifiedScreenHeader` import.

### F3 · Instance settings root  (TODO 18, 19)
Files: `ui/homepage/instancesettings/InstanceConfigScreen.kt`.
1. Replace `UnifiedScreenHeader` (line 90) with `CollapsingScreen(title = "Configuration",
   subtitle = "Current TrueNAS instance Settings", onBack = onNavigateBack,
   showBack = true, content = { sections })`. Keep the 840 dp cap behaviour the scaffold
   provides; remove the local `widthIn(max = 840.dp)`/`systemBars` paddings that the scaffold
   now owns (lines 101–110).
2. `InstanceConfigCard`: remove the 48 dp `CircleShape` tile; icon 28 dp `onSurfaceVariant`
   directly in the row (`03` §6.1); keep 20 dp padding, chevron, switch.
3. `InstanceConfigSection` title: `titleMedium` `primary` → `labelLarge` `onSurfaceVariant`.
4. Acceptance: rows show large bare icons; section titles read as labels; back pill pops;
   `03` §8 pass; grep: no `UnifiedScreenHeader` import.

### F4 · Login + setup  (TODO 10, 11, 12)
Files: `ui/login/LoginScreen.kt`, `ui/setup/ServerConfigBottomSheet.kt`,
`ui/setup/OnboardingScaffold.kt`, `ui/setup/WelcomeScreen.kt`.
1. `ServerConfigBottomSheet.kt`: actions into the flow, flat cards, `InfoCard`/`ErrorCard`
   re-tint — all six changes of `03` §4.
2. `LoginScreen.kt`: remove the form card; restyle the segmented control (or its colours) per
   `03` §5.2; fields directly on the page; `ServerInfoSection` un-carded; `TotpScreen`
   un-carded; `ServerConfigurationPrompt` flattened — `03` §5 items 1–6.
3. `OnboardingScaffold.kt`: no structural change (its `actions` slot simply stops being used by
   `ServerSetupScreen`); the medium-window `primaryContainer` brand panel becomes
   `surfaceVariant` (zinc after T1) — leave the layout alone.
4. `WelcomeScreen.kt`: `WelcomeFeature` tiles `surfaceContainerHigh` → `surfaceVariant`
   (zinc after T1; no code change needed) — verify only.
5. Acceptance: Cancel/Connect Now render at the end of the scrolling content on both the screen
   and the sheet (no pinned bar); no card shadows anywhere in setup; the login page shows
   fields directly on the page with one consistent segmented control; light + dark.
   Grep: no `cardElevation(defaultElevation = 2.dp)` left in `ui/setup`, `ui/login`.

### F5 · Instance settings list wave 1  (TODO 18, 19)
Files (all under `ui/homepage/instancesettings/`): `users/UserListScreen.kt`,
`apikeys/ApiKeyListScreen.kt`, `service/ServicesScreen.kt`,
`alertservice/AlertServicesListScreen.kt`, `cloudsync/CloudSyncScreen.kt`,
`boot/BootScreen.kt`, `boot/BootEnvironmentsScreen.kt`, `network/NetworkScreen.kt`,
`audit/AuditLogsScreen.kt`, `appimages/DockerImageListScreen.kt`,
`appimages/IxVolumeListScreen.kt`.
Per screen, the same mechanical recipe (symbols per `03` §6.1):
1. `UnifiedScreenHeader` → `CollapsingScreen` (title/subtitle from the `02` §7 table; back via
   existing `onBackPressed` callback; `onRefresh`/`refreshing` wired to the screen's existing
   `PullToRefreshBox` state; `lazyContent` for the list).
2. Delete circular icon tiles; icons 24–28 dp on the row, `onSurfaceVariant` (error only for
   failed states).
3. Row fills removed (transparent rows, 12 dp padding, divider when > 4 rows).
4. Section titles (if any) → `labelLarge` eyebrows.
Acceptance per screen: `03` §8; list scrolls under hero; one PTR indicator; no
`UnifiedScreenHeader` import; no `CircleShape` icon tile remains (grep `CircleShape` in the
file and justify any survivor, e.g. an avatar).

---

## Phase 3 — Remaining header retirement (G1–G5 fully parallel)

**Universal recipe** for every task below (details in `02`):
replace the `UnifiedScreenHeader(...)` call with `CollapsingScreen(...)`; move title/subtitle
verbatim; `onBack` = the existing `onBackPressed` lambda; bell dropped (default policy,
`00` open question 1); wire `onRefresh`/`refreshing` if the file already has
`PullToRefreshBox`/`PullToRefreshContent`, else `onRefresh = null`; `error`/`onDismissError`
move to the scaffold's inline card; `trailingActions` content moves to `headerTrailing`
(restyle any `primaryContainer` container flat). Delete unused imports. Lists use
`lazyContent`; static pages use `content`. Verify per `02` §9 and `05`.

### G1 · Homepage detail pages
- `homepage/details/DiskInfoScreen.kt` ("Disks") — static body.
- `homepage/details/PerformanceScreen.kt` (metric title) — static body; charts untouched.
- `homepage/details/ShareInfoScreen.kt` (share name) — trailing actions → `headerTrailing`.
- `homepage/dataset/DatasetExplorerScreen.kt` ("Datasets") — `lazyContent`.
- `homepage/shares/CreateShareScreen.kt` ("Create share") — static body.
- `homepage/systemupdate/SystemUpdateScreen.kt` ("System Updates") — list or static as its
  content dictates.
Also in G1 (no header change, listed for completeness): `homepage/pools/PoolDetailsScreen.kt`
uses `MinimalBackHeader` — it is restyled only in Z1; do not convert it here.

### G2 · Instance settings wave 2 (details, forms, wizards)
`advanced/AdvancedSystemSettingsScreen.kt` + `AdvancedSystemSettingsEditScreen.kt`,
`alertservice/AlertClassesConfigScreen.kt` + `AlertServiceCreateScreen.kt` +
`AlertServiceDetailScreen.kt`, `apikeys/ApiKeyCreateScreen.kt` (both call sites) +
`ApiKeyDetailsScreen.kt`, `appimages/AppImageManagementScreen.kt`,
`audit/AuditConfigScreen.kt`, `boot/BootEnvironmentDetailScreen.kt` + `BootPoolScreen.kt`,
`cloudsync/CloudSyncDetailScreen.kt` (trailing → `headerTrailing`) + `CloudSyncFormScreen.kt`
+ `CloudSyncCredentialWizard.kt`, `general/GeneralSystemSettingsScreen.kt` +
`GeneralSystemSettingsEditScreen.kt`, `globalvirt/GlobalVirtSettingsScreen.kt` (trailing →
`headerTrailing`), `network/NetworkEditScreen.kt`, `service/ServiceDetailScreen.kt`,
`systeminformation/` ×5 (SystemInformation, Hardware, Software, TrueCommand, TrueNasConnect ×2
call sites), `users/UserDetailScreen.kt` + `UserCreateScreen.kt` + `LocalAdminSetupScreen.kt`.
While in each file: remove any remaining tinted hero tile (`statusColor.copy(alpha = 0.12f)`
pattern flagged in `screens/instances-system.md` outstanding), `FontWeight.Bold` → role weight.

### G3 · Apps detail + marketplace
`services/apps/details/appdetails/AppAdvancedInfoScreen.kt`, `AppConfigScreen.kt`,
`AppResourceUsageScreen.kt`, `services/apps/details/marketplace/MarketplaceScreen.kt`
(`lazyContent`), `MarketplaceAppInstallScreen.kt`.
These files' `MinimalBackHeader`-based siblings (`AppInfoScreen.kt`, `MarketplaceAppDetailsScreen.kt`,
`RollbackVersionScreen.kt`, `UpgradeSummaryScreen.kt`, `ContainerInfoScreen.kt`, `VmInfoScreen.k`,
`PoolDetailsScreen.kt`) are untouched in this phase (restyled in Z1 only).

### G4 · Containers + VMs
`services/containers/ContainersScreen.kt` (root tab: `showBack = false`, bell in
`headerTrailing`, `lazyContent`), `create/ContainerCreateScreen.kt`, `devices/` ×2,
`edit/ContainerEditScreen.kt`, `volumes/ContainerVolumesScreen.kt`,
`services/vm/VmsScreen.kt` (root tab), `form/VmFormScreen.kt`, `devices/` ×2,
`details/VmConsoleScreen.kt`.

### G5 · Settings
`settings/SettingsScreen.kt` (bell stays in `headerTrailing` per policy),
`settings/logging/AppLoggingScreen.kt`, `settings/screens/` ×4 (About, AppUpdate, Licenses,
Theme), `settings/sheets/ChangePasswordBottomSheet.kt`.
`ThemeScreen` swatch literals stay (`01` §5). While in `SettingsScreen`: its
`SettingsSection` rows follow `InstanceConfigCard`'s F3 treatment if they share the pattern;
check and apply the same no-circle/large-icon rule.

---

## Phase 4 — Retirement and sweep

### Z1 · Delete the unified header
- Precondition: `grep -rn "UnifiedScreenHeader(" app/src/main/java` returns only
  `UnitedScreenHeader.kt` itself.
- Move `MinimalBackHeader` (restyled flat, `02` §8) to `ui/components/MinimalBackHeader.kt`
  and update its 10 users' imports (`homepage/pools/PoolDetailsScreen.kt`,
  `services/apps/details/**` ×6, `services/containers/details/ContainerInfoScreen.kt`,
  `services/vm/details/VmInfoScreen.kt`, `ui/homepage/Homepage.kt`? — re-grep at execution time).
- Delete `ui/components/UnitedScreenHeader.kt`.
- Acceptance: compile clean; `grep -rn "UnitedScreenHeader\|UnifiedScreenHeader"` → nothing.

### Z2 · Final audit sweep
- `grep -rn "LinearProgressIndicator" app/src/main/java/com/imnotndesh/truehub/ui` → only
  legitimate progress bars (storage bars, resource usage meters), none driven by refresh state.
- `grep -rn "CircleShape" app/src/main/java/com/imnotndesh/truehub/ui/homepage/instancesettings`
  → only justified survivors (avatars, the shutdown segment track is `RoundedCornerShape`).
- `grep -rn "cardElevation(defaultElevation = [^0]" app/src/main/java/com/imnotndesh/truehub/ui`
  → only dialogs/sheets/toasts.
- Hard-coded literal audit per `01` §5 (approved list only).
- Full light/dark screenshot pass over the flagship screens (`05` §2).

## Task dependency summary

```
T1 ──────────────────┐
C1 → C2 ─┬─ F1 ──────┤
C3 (any) ├─ F2 ──────┼─ G1..G5 (parallel) ─ Z1 → Z2
         ├─ F3 ──────┤
         ├─ F4 ──────┤
         └─ F5 ──────┘
```

File-conflict rules:

- `ui/components/UnitedScreenHeader.kt`: touched only by C3 and Z1.
- `ui/components/PullToRefreshContent.kt`: touched only by C2.
- `ui/components/expressive/ExpressiveSection.kt`: touched only by F1 (restyle) — G-groups must
  not edit it in parallel; if a G-screen needs the new eyebrow immediately, it lands after F1.
- `ui/MainScreen.kt`: touched only by F1.
- Every G-group owns whole directories; no file appears in two groups.
- `docs/design/visual-hierarchy.md` + `screens/*.md`: only C4 and the doc updates listed there.
