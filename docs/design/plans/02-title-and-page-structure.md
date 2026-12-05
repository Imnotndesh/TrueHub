# 02 — Title and page structure: retire the unified header on every page

Fixes the placement half of TODO 10, plus TODO 16 and TODO 18 — extended per the owner's
approval from "Home, Apps and Instance settings first" to **all pages**: `UnifiedScreenHeader`
(in `ui/components/UnitedScreenHeader.kt`) is retired app-wide and replaced by the reference
app's in-content lowered large title.

Reference implementation to copy the *structure* from (not the branding):
`~/Work/ewt-app-android/core/designsystem/src/main/kotlin/com/ewt/designsystem/components/EwtComponents.kt`
— `EwtCollapsingScreen` (lines 721–908), `EwtBackPill` (lines 640–710),
`EwtTopBar` (lines 420–461), and `EwtPullIndicator` in
`core/designsystem/.../components/MorphIndicator.kt`.

Note on one detail: TODO 18's prose says the reference hero uses `headlineLarge`. The hero item
it points at (`EwtCollapsingScreen`, line 822) actually renders the page title with
**`displaySmall`** (38 sp); `headlineLarge` (30 sp) belongs to the older `EwtTopBar` (line 452),
which the collapsing screen replaced. These plans follow the code: **`displaySmall`** for the
hero title, `bodyMedium` `onSurfaceVariant` for the subtitle, exactly as the reference renders
them. `headlineLarge` remains available for screens whose subject name needs a slightly smaller
hero (e.g. very long hostnames) — an opt-down, never the default.

Material guidance grounding the pattern:
- Large title that is part of the content and collapses on scroll is Material 3's large top app
  bar behaviour: https://m3.material.io/components/top-app-bar/guidelines (the reference renders
  it in-content instead of in a pinned bar).
- Back affordance plus the system gesture: https://developer.android.com/develop/ui/views/touch-and-input/gestures/gesturenav
- Pull-to-refresh in Compose (`PullToRefreshBox`, custom indicator):
  https://developer.android.com/develop/ui/compose/components/pulltorefresh
- The morphing expressive indicator: `androidx.compose.material3.LoadingIndicator`,
  https://developer.android.com/reference/kotlin/androidx/compose/material3/LoadingIndicator

## 1. What is being removed

`UnifiedScreenHeader` (`ui/components/UnitedScreenHeader.kt` lines 74–260) is a fixed,
non-scrolling `Surface(color = surface)` row pinned above the content. It renders:

1. optional `ExpressiveIconButton` back button (`onBackPressed`),
2. `headlineMedium` + `FontWeight.ExtraBold` title and animated `titleSmall` subtitle,
3. `trailingActions` slot, `AlertsBellButton` (`manager != null`), settings icon
   (`onNavigateToSettings`), power icon (`onShutdownInvoke`),
4. a `LinearProgressIndicator` bar whenever `isRefreshing = true` (the duplicate indicator,
   TODO 16),
5. an `errorContainer` card when `error != null`.

Why it goes: it consumes a fixed band of vertical space on every page, its title is a fixed
chrome element instead of page content (TODO 18: titles must read as part of the page, rendered
lower), and its progress bar double-indicates refresh (TODO 16).

**Call-site inventory (complete):** 72 call sites in 70 files (verified by scan; two files have
two calls each: `ApiKeyCreateScreen.kt`, `TrueNasConnectScreen.kt`). Every call passes
`manager` (bell). Four root tab pages have no back: `Homepage.kt` ("Dashboard"),
`AppsScreen.kt` ("Applications"), `ContainersScreen.kt` ("Containers"), `VmsScreen.kt`
("Virtual Machines"). `Homepage.kt` additionally passes `onNavigateToSettings` and
`onShutdownInvoke`. Four screens pass `trailingActions`: `AppsScreen.kt` (marketplace button),
`ShareInfoScreen.kt`, `CloudSyncDetailScreen.kt`, `GlobalVirtSettingsScreen.kt`. The full
per-screen table with destinations is §7.

## 2. The replacement component

New file: `ui/components/CollapsingScreen.kt`. One component, used by every page. Port of
`EwtCollapsingScreen` with TrueHub's tokens. Keep comments minimal per `rules.md` §1.

```kotlin
@Composable
fun CollapsingScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showBack: Boolean = true,
    homeAction: (() -> Unit)? = null,          // root tab pages; replaces EwtCollapsingScreen's homeAction
    headerTrailing: (@Composable () -> Unit)? = null,
    error: String? = null,
    onDismissError: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,          // null disables pull-to-refresh
    refreshing: Boolean = false,
    contentKey: Any? = null,                   // scroll-to-top reset; null keeps position
    bottomBar: (@Composable () -> Unit)? = null,
    statusFade: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,       // static pages
    lazyContent: (LazyListScope.() -> Unit)? = null,             // long lists
)
```

Contract: exactly one of `content` / `lazyContent` is non-null.

### 2a. Page box

`Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))` containing, in
order (mirrors `EwtCollapsingScreen`):

1. the scroll list (§2b), optionally wrapped in `PullToRefreshBox` (§6),
2. the status-bar fade (§2e),
3. the floating back pill row (§2c),
4. `bottomBar` aligned bottom-centre with `navigationBarsPadding()` and
   `padding(horizontal = 16.dp, vertical = 12.dp)`.

### 2b. Scroll list and the hero item

One `LazyColumn(state = rememberLazyListState(), modifier = Modifier.fillMaxSize())`,
`contentPadding = PaddingValues(bottom = (if (bottomBar != null) 84.dp else 24.dp) + navBottom)`
where `navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()`
(reference lines 780–786). Items:

- **`item(key = "hero")`** — `Box(fillMaxWidth(), TopCenter)` wrapping a
  `Column(widthIn(max = 840.dp), fillMaxWidth(), statusBarsPadding(),
  padding(horizontal = 20.dp), padding(top = 96.dp, bottom = 24.dp))`
  (reference lines 787–830; the 96 dp lower offset is the "rendered a little lower down" of
  TODO 18). Inside, when `subtitle` or actions exist:
  - `Row(fillMaxWidth(), CenterVertically)`:
    - title `Text(title, style = MaterialTheme.typography.displaySmall,
      modifier = Modifier.semantics { heading() })` wrapped in `AnimatedContent` over `title`
      with the reference's fade/slide transition, `Modifier.weight(1f).graphicsLayer { alpha =
      1f - progress; translationY = -progress * 16.dp.toPx() }`. `displaySmall` = 38 sp
      SemiBold, already defined in `TrueHubTypography` (`AdaptiveTheme.kt` line 18) — same role
      the reference's hero uses (`EwtComponents.kt` line 822).
    - `headerTrailing?.invoke()` at the right, level with the title (TODO 18: "actions sit on
      the title row at the right").
  - `subtitle?.let { Text(it, style = bodyMedium, color = onSurfaceVariant) }` under the row
    (TODO 18 wording; `EwtTopBar` lines 452–459 use the same roles).
- **error card item** (only when `error != null`): an `errorContainer` card as the first body
  item, same layout as today's header error card (`UnitedScreenHeader.kt` lines 212–257:
  `Card(containerColor = errorContainer, shape = RoundedCornerShape(16.dp))`, 16 dp padding,
  `Icons.Default.Error`, message `bodyMedium` `onErrorContainer`, trailing "Dismiss" TextButton)
  + `semantics { liveRegion = LiveRegionMode.Polite }`. Add `padding(horizontal = 20.dp,
  bottom = 12.dp)` and the 840 dp cap.
- **body**:
  - `content` (static pages): one `item(key = "body")` — `Box(fillMaxWidth(), TopCenter)` →
    `Column(widthIn(max = 840.dp), fillMaxWidth(), padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }` (reference lines 832–846;
    12 dp = `EwtSpacing.md`).
  - `lazyContent` (long lists): emitted directly into this `LazyListScope`, after the hero and
    error items. Long-list screens **must** use this slot (no nested `LazyColumn`; see
    `00-overview.md` risks).

Scroll-progress derivation (drives pill, fade, hero collapse — reference lines 752–760):

```kotlin
val travel = with(LocalDensity.current) { 160.dp.toPx() }
val progress by remember { derivedStateOf {
    if (listState.firstVisibleItemIndex > 0) 1f
    else (listState.firstVisibleItemScrollOffset / travel).coerceIn(0f, 1f)
} }
```

`contentKey` resets scroll (`LaunchedEffect(contentKey) { if (contentKey != null)
listState.scrollToItem(0) }`).

### 2c. The floating back pill

Port `EwtBackPill` (`EwtComponents.kt` lines 640–710) unchanged in behaviour, in TrueHub tokens:

- 48 dp `Surface(shape = CircleShape, color = surface,
  border = BorderStroke(1.dp, outlineVariant), shadowElevation = 1.dp, onClick = onLeading)`.
- Leading icon: `Icons.AutoMirrored.Filled.ArrowBack` when `showBack`; `Icons.Default.Home`
  when `homeAction != null`; none otherwise.
- Visibility: `showBack` → always; `homeAction != null` → `progress > 0.15f`; title-only root
  pages → `progress > 0.5f` (reference lines 767–777).
- Expansion: at `progress > 0.5f` the pill widens to `| Title` — 1 dp divider, then the title in
  `titleMedium`, fading in with `titleAlpha = ((progress - 0.5f) / 0.5f)`.
- Position: `Row(fillMaxWidth().statusBarsPadding().padding(start = 16.dp, top = 12.dp))` at the
  box's top-start (reference lines 875–895).

Back behaviour is unchanged: `onBack` receives exactly what screens pass today as
`onBackPressed` (usually `navController.popBackStack()`), and the system back gesture keeps
working (https://developer.android.com/develop/ui/views/touch-and-input/gestures/gesturenav).
The pill is a second affordance, not new behaviour.

Shadow note: the pill and the bottom nav pill may keep a 1 dp shadow — they are floating chrome,
exactly like the reference's `EwtBackPill`/`EwtPillBar` (both `shadowElevation = 1.dp`). Page
cards get no shadows; see `03-cards-vs-direct-content.md`.

### 2d. Title/subtitle/actions per page type

| Page type | Back pill | Hero | `headerTrailing` |
|---|---|---|---|
| Root tab (Home, Apps, Containers, VMs) | none (or `homeAction` variant if requested) | `title` (+ `subtitle` if present) | bell (+ page-specific: Home also settings icon and power icon) |
| Settings root | back pill | "Settings" + subtitle | bell |
| List page (users, services, datasets…) | back pill | title (+ count subtitle as today) | bell (default; see open question 1) |
| Detail page | back pill | subject name (existing title string) | the screen's existing `trailingActions` content |
| Form/wizard page | back pill | title | (none) |

### 2e. Status-bar fade

Reference lines 860–873, port as is: a top gradient `Brush.verticalGradient(page.copy(alpha =
0.92f), page.copy(alpha = 0f))`, height = status bar inset + 28 dp, `alpha` animated to 1 when
`progress >= 1f`, colour = `background`.

### 2f. Hero when there is no title to show

Not used in this migration — every call site has a title (inventory §7).

## 3. Pull-to-refresh: one indicator only (TODO 16)

Current duplication: `UnifiedScreenHeader` shows a `LinearProgressIndicator` when
`isRefreshing = true` (lines 192–210) while the page below simultaneously runs Material's
morphing indicator inside `PullToRefreshBox`/`PullToRefreshContent`. Screens that pass
`isRefreshing = uiState.isRefreshing` today (Apps, Datasets, most instance-settings lists —
see §7 table) show both at once.

Rules after migration:

1. The `LinearProgressIndicator` block disappears **with the header**; no page re-implements it.
   The audit gate is: `grep -rn "LinearProgressIndicator" ui/components/UnitedScreenHeader.kt`
   must fail after deletion, and no migrated screen adds one for refresh.
2. `CollapsingScreen` wraps the list in `PullToRefreshBox(isRefreshing = refreshing,
   onRefresh = onRefresh, state = rememberPullToRefreshState(), indicator = {
   MorphingRefreshIndicator(state, refreshing, Modifier.align(Alignment.TopCenter)) })`
   when `onRefresh != null` — reusing the existing public component from
   `ui/components/PullToRefreshContent.kt`.
3. **Task C2 — restyle `MorphingRefreshIndicator`** (`PullToRefreshContent.kt` lines 52–94) to
   the reference's `EwtPullIndicator` (`MorphIndicator.kt` lines 39–53):
   - remove the `Surface` pill, the `Icons.Default.Refresh` icon, `primaryContainer` fill and
     `shadowElevation = 4.dp`;
   - keep only the morphing `LoadingIndicator(modifier = Modifier.size(40.dp),
     color = MaterialTheme.colorScheme.primary)`;
   - placement: `.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp)`,
     `graphicsLayer { val s = if (refreshing) 1f else
     state.distanceFraction.coerceIn(0f, 1f); scaleX = s; scaleY = s; alpha = s }`.
   `PullToRefreshContent`'s public API is unchanged, so its existing callers keep compiling.
4. Screens that today have no pull-to-refresh (detail/form pages: `DiskInfoScreen`,
   `AlertServiceCreateScreen`, `VmFormScreen`, settings screens, etc. — the "PTR" column in §7)
   simply pass `onRefresh = null`.

## 4. Long-list screens: use `lazyContent`

These screens own a `LazyColumn` today and must pass their items through `lazyContent` so the
hero and the list share one scroll container: `AppsScreen` (apps), `UserListScreen`,
`ApiKeyListScreen`, `AlertServicesListScreen`, `ServicesScreen`, `AuditLogsScreen`,
`DatasetExplorerScreen`, `DockerImageListScreen`, `IxVolumeListScreen`, `CloudSyncScreen`,
`BootEnvironmentsScreen`, `NetworkScreen`, `SystemUpdateScreen` (if it lists updates),
`MarketplaceScreen`, `ContainersScreen`, `VmsScreen` and their detail lists
(`ContainerDevicesScreen`, `ContainerVolumesScreen`, `VmDevicesScreen`).

Everything else uses `content` and keeps its inner `Column`/sections.

## 5. Interaction with existing scaffolds

- `AdaptiveDetailScreen` (`ui/components/expressive/DetailScaffold.kt` lines 123–163) stays for
  two-pane (expanded) layouts; its `header` slot receives the same `CollapsingScreen` pieces or
  `MinimalBackHeader`. Do not rebuild it in this pass; only the screens listed in §7 change.
- `ListDetailLayout` (`ui/adaptive/ListDetail.kt`) users (`UserListScreen`, etc.) keep their
  list/detail split; the hero moves above the split, the header goes away.
- `OnboardingScaffold` (login/setup) is out of this component's scope — it gets its own
  treatment in `03` §5 and `04` (TODO 10's action bar moves into the content flow).

## 6. Order of work (mechanical)

1. **C1** — create `CollapsingScreen.kt` (this doc §2). No callers yet.
2. **C2** — restyle `MorphingRefreshIndicator` (§3.3). No API change.
3. **C3** — extract `ExpressiveIconButton` from `UnitedScreenHeader.kt` into
   `ui/components/ExpressiveIconButton.kt` (5 external users: `Homepage.kt`,
   `ShareInfoScreen.kt`, `CloudSyncDetailScreen.kt`, `GlobalVirtSettingsScreen.kt`,
   `AppInfoScreen.kt`); leave a re-export or update imports so everything compiles.
4. Migrate screens phase by phase (§7 table + `04-screen-tasks.md` groups). Each migration is:
   replace the `UnifiedScreenHeader(...)` call with `CollapsingScreen(...)`; move its
   title/subtitle/error/actions into the new parameters; delete the now-unused imports
   (`UnitedScreenHeader`, `LinearProgressIndicator` if unused, `FontWeight` if unused).
5. **Z1** — when zero imports of `UnitedScreenHeader` remain, delete
   `ui/components/UnitedScreenHeader.kt`. `MinimalBackHeader` and `ExpressiveIconButton` must
   already live elsewhere (C3 moves `ExpressiveIconButton`; move `MinimalBackHeader` to
   `ui/components/MinimalBackHeader.kt` in the same change, restyled flat:
   `Surface(shape = CircleShape, color = surface, border = BorderStroke(1.dp, outlineVariant),
   shadowElevation = 1.dp)` instead of the `surfaceContainerHigh` gradient circle at lines
   262–343; its error card keeps `errorContainer`).

## 7. Migration inventory — every call site and where each header part goes

Legend — **Pill**: `back` = floating back pill via `onBack`; `root` = no back pill (tab root).
**Hero title** = the exact string passed today. **Bell** = `AlertsBellButton` in
`headerTrailing` (default policy: root tabs + settings only; see open question 1 in
`00-overview.md`). **PTR** = file already uses `PullToRefreshBox`/`PullToRefreshContent`
(→ `onRefresh`); `—` = pass `onRefresh = null`.

| # | File (under `ui/`) | Hero title | Pill | Bell | Other header parts → destination |
|---|---|---|---|---|---|
| 1 | `homepage/Homepage.kt` | Dashboard | root | yes | settings icon + power icon → `headerTrailing` (power keeps `Icons.Default.PowerSettingsNew`, error-tinted) |
| 2 | `services/apps/AppsScreen.kt` | Applications | root | yes | marketplace `IconButton` (primaryContainer) → `headerTrailing`, restyled flat (`ExpressiveIconButton`, transparent container) |
| 3 | `services/containers/ContainersScreen.kt` | Containers | root | yes | — |
| 4 | `services/vm/VmsScreen.kt` | Virtual Machines | root | yes | — |
| 5 | `settings/SettingsScreen.kt` | Settings | back | yes | — |
| 6 | `homepage/instancesettings/InstanceConfigScreen.kt` | Configuration | back | no (inner) | — |
| 7 | `homepage/instancesettings/advanced/AdvancedSystemSettingsScreen.kt` | Advanced Settings | back | no | — |
| 8 | `homepage/instancesettings/advanced/AdvancedSystemSettingsEditScreen.kt` | Edit Advanced Settings | back | no | — |
| 9 | `homepage/instancesettings/alertservice/AlertClassesConfigScreen.kt` | Alert Categories | back | no | — |
| 10 | `homepage/instancesettings/alertservice/AlertServiceCreateScreen.kt` | New Alert Service | back | no | — |
| 11 | `homepage/instancesettings/alertservice/AlertServiceDetailScreen.kt` | (service name) | back | no | — |
| 12 | `homepage/instancesettings/alertservice/AlertServicesListScreen.kt` | Alert Services | back | no | — |
| 13 | `homepage/instancesettings/apikeys/ApiKeyCreateScreen.kt` (×2 call sites) | Create API Key | back | no | — |
| 14 | `homepage/instancesettings/apikeys/ApiKeyDetailsScreen.kt` | (key name) | back | no | — |
| 15 | `homepage/instancesettings/apikeys/ApiKeyListScreen.kt` | API Keys | back | no | — |
| 16 | `homepage/instancesettings/appimages/AppImageManagementScreen.kt` | App Image Management | back | no | — |
| 17 | `homepage/instancesettings/appimages/DockerImageListScreen.kt` | Docker Images | back | no | — |
| 18 | `homepage/instancesettings/appimages/IxVolumeListScreen.kt` | iX Volumes | back | no | — |
| 19 | `homepage/instancesettings/audit/AuditConfigScreen.kt` | Audit Configuration | back | no | — |
| 20 | `homepage/instancesettings/audit/AuditLogsScreen.kt` | Audit Logs | back | no | — |
| 21 | `homepage/instancesettings/boot/BootScreen.kt` | Boot | back | no | — |
| 22 | `homepage/instancesettings/boot/BootEnvironmentsScreen.kt` | Boot Environments | back | no | — |
| 23 | `homepage/instancesettings/boot/BootEnvironmentDetailScreen.kt` | Boot Environment | back | no | — |
| 24 | `homepage/instancesettings/boot/BootPoolScreen.kt` | Boot Pool | back | no | — |
| 25 | `homepage/instancesettings/cloudsync/CloudSyncScreen.kt` | Cloud Sync | back | no | — |
| 26 | `homepage/instancesettings/cloudsync/CloudSyncDetailScreen.kt` | Cloud Sync Task | back | no | trailing actions → `headerTrailing` |
| 27 | `homepage/instancesettings/cloudsync/CloudSyncFormScreen.kt` | Cloud Sync | back | no | — |
| 28 | `homepage/instancesettings/cloudsync/CloudSyncCredentialWizard.kt` | Cloud Sync · step n of 3 | back | no | — |
| 29 | `homepage/instancesettings/general/GeneralSystemSettingsScreen.kt` | General Settings | back | no | — |
| 30 | `homepage/instancesettings/general/GeneralSystemSettingsEditScreen.kt` | Edit General Settings | back | no | — |
| 31 | `homepage/instancesettings/globalvirt/GlobalVirtSettingsScreen.kt` | Global Virt settings | back | no | trailing actions → `headerTrailing` |
| 32 | `homepage/instancesettings/network/NetworkScreen.kt` | Network | back | no | — |
| 33 | `homepage/instancesettings/network/NetworkEditScreen.kt` | Edit Network | back | no | — |
| 34 | `homepage/instancesettings/service/ServicesScreen.kt` | Services | back | no | — |
| 35 | `homepage/instancesettings/service/ServiceDetailScreen.kt` | Service Details | back | no | — |
| 36 | `homepage/instancesettings/systeminformation/SystemInformationScreen.kt` | System Information | back | no | — |
| 37 | `homepage/instancesettings/systeminformation/HardwareInformationScreen.kt` | Hardware Information | back | no | — |
| 38 | `homepage/instancesettings/systeminformation/SoftwareInformationScreen.kt` | Software Information | back | no | — |
| 39 | `homepage/instancesettings/systeminformation/TrueCommandScreen.kt` | TrueCommand | back | no | — |
| 40 | `homepage/instancesettings/systeminformation/TrueNasConnectScreen.kt` (×2) | TrueNAS Connect | back | no | — |
| 41 | `homepage/instancesettings/users/UserListScreen.kt` | Users | back | no | — |
| 42 | `homepage/instancesettings/users/UserDetailScreen.kt` | (username) | back | no | — |
| 43 | `homepage/instancesettings/users/UserCreateScreen.kt` | Create User | back | no | — |
| 44 | `homepage/instancesettings/users/LocalAdminSetupScreen.kt` | Setup Local Administrator | back | no | — |
| 45 | `homepage/dataset/DatasetExplorerScreen.kt` | Datasets | back | no | — |
| 46 | `homepage/details/DiskInfoScreen.kt` | Disks | back | no | — |
| 47 | `homepage/details/PerformanceScreen.kt` | (metric title) | back | no | — |
| 48 | `homepage/details/ShareInfoScreen.kt` | (share name) | back | no | trailing actions → `headerTrailing` |
| 49 | `homepage/shares/CreateShareScreen.kt` | Create share | back | no | — |
| 50 | `homepage/systemupdate/SystemUpdateScreen.kt` | System Updates | back | no | — |
| 51 | `services/apps/details/appdetails/AppAdvancedInfoScreen.kt` | Advanced Information | back | no | — |
| 52 | `services/apps/details/appdetails/AppConfigScreen.kt` | App Configuration | back | no | — |
| 53 | `services/apps/details/appdetails/AppResourceUsageScreen.kt` | App Resource Usage | back | no | — |
| 54 | `services/apps/details/marketplace/MarketplaceScreen.kt` | (app title) | back | no | — |
| 55 | `services/apps/details/marketplace/MarketplaceAppInstallScreen.kt` | Deployment Wizard | back | no | — |
| 56 | `services/containers/create/ContainerCreateScreen.kt` | Create container | back | no | — |
| 57 | `services/containers/devices/ContainerDeviceAddScreen.kt` | (device type) | back | no | — |
| 58 | `services/containers/devices/ContainerDevicesScreen.kt` | Container devices | back | no | — |
| 59 | `services/containers/edit/ContainerEditScreen.kt` | Container configuration | back | no | — |
| 60 | `services/containers/volumes/ContainerVolumesScreen.kt` | Container volumes | back | no | — |
| 61 | `services/vm/details/VmConsoleScreen.kt` | Console | back | no | — |
| 62 | `services/vm/devices/VmDeviceAddScreen.kt` | (device label) | back | no | — |
| 63 | `services/vm/devices/VmDevicesScreen.kt` | VM devices | back | no | — |
| 64 | `services/vm/form/VmFormScreen.kt` | (form title) | back | no | — |
| 65 | `settings/logging/AppLoggingScreen.kt` | App Logging | back | no | — |
| 66 | `settings/screens/AboutScreen.kt` | About | back | no | — |
| 67 | `settings/screens/AppUpdateScreen.kt` | App Updates | back | no | — |
| 68 | `settings/screens/LicensesScreen.kt` | Licenses | back | no | — |
| 69 | `settings/screens/ThemeScreen.kt` | Theme | back | no | — |
| 70 | `settings/sheets/ChangePasswordBottomSheet.kt` | Security | back | no | — |

Pages 6–70 lose the bell from their title row under the default policy; pages 1–5 keep it in
`headerTrailing`. If the owner chooses "bell everywhere", add `AlertsBellButton(manager)` to
`headerTrailing` on every row above — mechanical, one line per screen.

Subtitle strings (e.g. "Welcome back" on Home, "N Applications" on Apps, "Current TrueNAS
instance Settings" on Instance settings) move to the `subtitle` parameter verbatim; they are
page content, not chrome. The Homepage's "Welcome back" auto-hide animation
(`UnifiedScreenHeader` lines 87–95) is **not** ported — the hero subtitle is static content.

## 8. Component moves before deletion (summary)

| Symbol | Today | After |
|---|---|---|
| `UnifiedScreenHeader` | `UnitedScreenHeader.kt` | deleted (last step) |
| `MinimalBackHeader` | `UnitedScreenHeader.kt` | moved to `ui/components/MinimalBackHeader.kt`, restyled flat (§6 step Z1) |
| `ExpressiveIconButton` | `UnitedScreenHeader.kt` | moved to `ui/components/ExpressiveIconButton.kt` (task C3, before any screen migration) |
| `AlertsBellButton` | `ui/alerts/AlertBellButton.kt` | unchanged; called from `headerTrailing` |

## 9. Verify (per migrated screen)

1. Build gate: `./gradlew :app:compileGithubDebugKotlin`.
2. On device, light and dark:
   - the large title sits in the content, offset below the status bar (~96 dp + status inset);
   - scrolling collapses the hero and the back pill appears (or expands to show the page title);
   - the fixed header band is gone; content starts at the top edge under the status bar;
   - pull-to-refresh shows **only** the morphing indicator (no linear bar), and it sits under
     the status bar without covering the title;
   - back pill pops navigation exactly as the old header's back button did; system back gesture
     unchanged;
   - error state (where the screen has one) shows the inline error card below the hero.
3. Sweep gates after each group: the file no longer imports `UnifiedScreenHeader`; after Z1,
   `grep -rn "UnifiedScreenHeader\|UnitedScreenHeader" app/src/main/java` returns nothing.
