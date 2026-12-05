# 00 — Overview: monochrome finish + in-content titles (TODO items 10–19)

This is the execution plan for TODO items 10–19 plus the owner-approved extension:
**`UnifiedScreenHeader`/`UnitedScreenHeader` is retired on every page**, not only Home, Apps and
Instance settings. Every page moves to the reference app's in-content lowered large title (the
"hero" title that is the first item of the scrolling content).

Companion documents in this folder:

| Document | Covers |
|---|---|
| [`01-theme-and-colours.md`](01-theme-and-colours.md) | Complete zinc Material 3 colour scheme (light + dark), the unset-token root cause, hard-coded colour inventory, verification. Fixes TODO 12 (colours), 13 (colours), 17. |
| [`02-title-and-page-structure.md`](02-title-and-page-structure.md) | The new `CollapsingScreen` page scaffold, the hero title pattern, back pill, actions on the title row, pull-to-refresh, and the app-wide `UnifiedScreenHeader` retirement inventory. Fixes TODO 10 (placement), 16, 18. |
| [`03-cards-vs-direct-content.md`](03-cards-vs-direct-content.md) | What renders directly on the page vs in a card; card shadows/outlines; per-defect transformations. Fixes TODO 11, 13 (structure), 14, 15, 19. |
| [`04-screen-tasks.md`](04-screen-tasks.md) | Granular per-screen task list: files, symbols, exact styles, acceptance criteria, parallel groups. |
| [`05-verification.md`](05-verification.md) | Build gates, light/dark checks, screenshot checks, "done" definitions. |

## Goal

Bring every TrueHub screen to the reference app's (`~/Work/ewt-app-android`) visual discipline:

1. **One complete zinc colour scheme** — every Material 3 role set, in light and dark, so no
   component can fall back to Material's lavender-tinted defaults (`AppTheme.kt`).
2. **One page pattern** — a large in-content title at the top of the scrolling content, a floating
   back pill, actions on the title row, one morphing pull-to-refresh indicator, no fixed header bar.
3. **One surface language** — static content directly on the page, lists as rows that blend into
   the page, cards only as navigation/grouping units with a 1 dp outline and no shadow.

Presentation only. No behaviour, navigation-destination, data-flow or naming changes beyond what
the layout requires (the header's own slots move into the page; nothing is added or removed from
the app's features — see the bell note in `02-title-and-page-structure.md`).

## Principles (from the repo's design record and the reference)

- `docs/design/README.md` principles 1–6: neutral first, words over symbols, hierarchy from the
  type scale, group then label, same pattern same place, behaviour stays put.
- The reference's structure is the model: `EwtCollapsingScreen` (hero title as first list item),
  `EwtCard` (1 dp outline, no elevation), `EwtSection`, `EwtListRow`, `EwtProgress`
  (`core/designsystem/src/main/kotlin/com/ewt/designsystem/components/EwtComponents.kt`).
- Repo working rules apply to all workers: `rules.md` §1 (minimal comments), §4 (follow existing
  patterns), §6 (build the `github` variant only), §5 (never commit/push unless instructed).

## Workstreams and order

Dependencies run strictly top to bottom. Items inside a phase are independent of each other.

### Phase 0 — Theme completeness (blocks all visual verification)

- **T1.** `AppTheme.kt`: add the full zinc token set to `MonochromeLightColors` and
  `MonochromeDarkColors` (`01-theme-and-colours.md` §2–3). One file, no other file changes.
  This single change de-lavenders every `surfaceContainer*` consumer (67 usages of
  `surfaceContainerLow`, 148 of `surfaceContainer`, 60 of `surfaceContainerHigh`, 17 of
  `surfaceContainerHighest` across `app/src/main/java/.../ui/`).

### Phase 1 — Shared components (blocks all screen migration)

- **C1.** New `ui/components/CollapsingScreen.kt` (spec in
  `02-title-and-page-structure.md` §3): hero title item, back pill, `headerTrailing` slot,
  morphing pull-to-refresh, optional inline error card.
- **C2.** Restyle `MorphingRefreshIndicator` in `ui/components/PullToRefreshContent.kt` to the
  reference's `EwtPullIndicator` form (`02-title-and-page-structure.md` §6). Remove nothing else.
- **C3.** Extract `ExpressiveIconButton` from `UnitedScreenHeader.kt` into
  `ui/components/ExpressiveIconButton.kt` (it has 5 external users and must survive the header's
  later deletion). Keep `UnitedScreenHeader.kt` compiling by importing from the new location.
- **C4.** Update `docs/design/visual-hierarchy.md` §1 with the section-header role rule and
  `docs/design/screens/*.md` "Outstanding" notes that these plans supersede (see
  `03-cards-vs-direct-content.md` §2). Documentation only.

### Phase 2 — Flagship screens (parallel; file-disjoint)

These five groups touch disjoint files and can run as parallel workers after Phase 1:

- **F1. Home** — `ui/homepage/Homepage.kt` (hero title, storage rows, shares as page rows,
  title hierarchy) + `ui/MainScreen.kt` (floating nav chrome de-tint). TODO 13, 14, 15, 16, 18.
- **F2. Apps** — `ui/services/apps/AppsScreen.kt` (hero title, filter bar placement). TODO 18.
- **F3. Instance settings root** — `ui/homepage/instancesettings/InstanceConfigScreen.kt`
  (hero title, list rows without circular icon badges, larger icons). TODO 18, 19.
- **F4. Login + setup** — `ui/login/LoginScreen.kt`, `ui/setup/ServerConfigBottomSheet.kt`,
  `ui/setup/OnboardingScaffold.kt`, `ui/setup/WelcomeScreen.kt` (actions into the page flow,
  flat cards, form directly on the page, segmented control restyle). TODO 10, 11, 12.
- **F5. Instance settings sub-screens, wave 1** — the ten list screens under
  `ui/homepage/instancesettings/**` that are pure list pages (users, API keys, services, alerts,
  cloud sync, boot, network, audit logs, docker images, iX volumes): hero title + flat rows +
  icons without circular backgrounds. TODO 18, 19. Disjoint from F3's file.

### Phase 3 — Remaining header retirement (parallel; file-disjoint groups)

After Phase 2, migrate every remaining `UnifiedScreenHeader` call site, group by group. Groups
are chosen so no two workers ever edit the same file:

- **G1.** `ui/homepage/details/` + `ui/homepage/dataset/` + `ui/homepage/shares/` +
  `ui/homepage/systemupdate/` (DiskInfoScreen, PerformanceScreen, ShareInfoScreen,
  DatasetExplorerScreen, CreateShareScreen, SystemUpdateScreen).
- **G2.** `ui/homepage/instancesettings/**` remaining detail/form screens (advanced, alertservice
  detail/create/config, apikeys detail/create, appimages management, audit config, boot detail,
  cloudsync detail/form/wizard, general + general edit, globalvirt, network edit, service detail,
  systeminformation ×5, users detail/create/setup).
- **G3.** `ui/services/apps/details/**` + `ui/services/apps/details/marketplace/**`
  (AppAdvancedInfoScreen, AppConfigScreen, AppResourceUsageScreen, MarketplaceScreen,
  MarketplaceAppInstallScreen).
- **G4.** `ui/services/containers/**` + `ui/services/vm/**` (ContainersScreen, create/edit/
  volumes/devices, VmsScreen, form/devices/console).
- **G5.** `ui/settings/**` (SettingsScreen, logging, about, app update, licenses, theme,
  ChangePasswordBottomSheet).

### Phase 4 — Retire the header component and sweep

- **Z1.** Delete `ui/components/UnitedScreenHeader.kt` (only when every import is gone; contains
  `UnifiedScreenHeader`, `MinimalBackHeader`, `ExpressiveIconButton` — see `02` §8 for what moves
  where). `MinimalBackHeader` itself is kept (10 users among detail screens) but restyled flat
  (task C2-adjacent, listed in `04`).
- **Z2.** Audit sweeps: no `UnifiedScreenHeader` references, no `LinearProgressIndicator`
  refresh bars, no remaining `CircleShape` icon badges in instance settings, no hard-coded
  non-neutral hex outside the approved list (`01` §5, `05` §3).

## Parallelism summary

| Phase | Parallelisable | Conflict rule |
|---|---|---|
| 0 | T1 alone | `AppTheme.kt` only |
| 1 | C1–C4 in sequence or together | C1, C2, C4 create/own files; C3 edits `UnitedScreenHeader.kt` — nobody else may touch that file until Phase 4 |
| 2 | F1–F5 fully parallel | disjoint file sets; F1 owns `Homepage.kt` + `MainScreen.kt`; F3 owns `InstanceConfigScreen.kt`, F5 owns the instance-settings subfolders |
| 3 | G1–G5 fully parallel | each group owns whole directories; nobody edits `UnitedScreenHeader.kt` (imports only disappear from their own files) |
| 4 | Z1 then Z2 | single worker |

## Risks and notes

- **Theme-first ordering is not optional.** Every screen task's light/dark acceptance check
  depends on T1; a worker verifying colours before T1 lands will chase phantom defects.
- **`UnitedScreenHeader.kt` is a shared file.** Only Phase 1 (C3, the extraction) and Phase 4
  (Z1, the deletion) may modify it. Screen workers must not "improve" it in passing.
- **Nested scrolling.** Screens that own a `LazyColumn` (Apps, Users, Services, Datasets, Audit
  logs, Containers, VMs, Marketplace) must use `CollapsingScreen`'s `lazyContent` slot so the
  hero and the list share one scroll container (`02` §4). A `LazyColumn` inside the static
  `content` slot is a defect.
- **The 840 dp content cap** (`EwtSizes.contentMax`, mirrored by `AdaptiveTokens.ReadingMaxWidth`
  = 840 dp) applies to the hero and body; several screens already apply their own `widthIn(max…)`
  and must not double-apply it.
- **Flavours.** `rules.md` §6 pins the build gate to the `github` variant; `playstore` is only
  built if the owner asks (`05` §1).
- **Scope guard.** Widgets (`ui/widgets/**`, Glance, own colour system) and the chart legend
  swatches stay untouched (`docs/design/screens/users-containers-misc.md`, `data-representation.md`).

## Open questions for the owner (defaults chosen so work can proceed)

1. **Alerts bell after the header retires.** Default in these plans: the bell stays in the hero
   title row on the four root tab pages (Home, Apps, Containers, VMs) and Settings; inner and
   detail pages drop it from the title row (it stays reachable from every root tab and the
   alerts sheet). Alternative: keep it on every page's title row. One-line change per screen
   either way — flagged in `02` §7 and `04`.
2. **The other colour palettes** (Ocean, Forest, Sunset, Lavender) have the same unset-token leak
   (only `Monochrome*` is fixed by T1, per TODO 17's wording). Complete them the same way, or
   reduce the picker to Monochrome (already an open question in
   `docs/design/monochrome-theme.md`)? These plans fix Monochrome only.
3. **Setup flow branding.** `OnboardingBrand`'s animated `MaterialShapes.Cookie9Sided` mark is
   decorative; the plans keep it (identity, not status) and only fix its colours. Remove it too?
4. **`ExpressiveShapeBox`/`MaterialShapes` usage elsewhere** follows the same rule (kept as
   identity decoration, colours neutralised). Confirm.
