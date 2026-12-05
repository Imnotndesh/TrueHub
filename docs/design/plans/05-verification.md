# 05 — Verification

What every worker runs, and what "done" means. Repo rule first: build the `github` variant
only; `playstore` only if the owner explicitly asks (`rules.md` §6,
`DEV-RULES.md` rule 5). The owner's "both flavours" note is resolved as: the standard gate is
`github`; a `playstore` compile is an owner-requested extra check (open question in
`00-overview.md`).

## 1. Build gates

Per task (cheap, catches import/API drift):

```bash
./gradlew :app:compileGithubDebugKotlin
```

Per completed group/phase (catches resources, manifests, Hilt graphs):

```bash
./gradlew :app:assembleGithubDebug
```

Optional deeper gate before Phase 4 (Z1) and at the end:

```bash
./gradlew :app:assembleGithubRelease
```

Compile to verify, not as a loop (`DEV-RULES.md` rule 5): reason through types/imports before
running. Never commit or push (`rules.md` §5); work stays in the tree until the owner approves.

## 2. On-device checks (the owner tests finally; workers self-check on an emulator/device)

For every screen a task touches, check in **system light** and **system dark** (and for theme
tasks also **Black mode**, Settings → Theme):

1. **Structure** (`02` §9):
   - the large title is part of the content, below the status bar, and collapses on scroll;
   - no fixed header band; content scrolls edge to edge under the status bar;
   - back pill appears (inner pages) / expands with the title on scroll; root tabs have no pill;
   - system back gesture and the pill both navigate exactly as before.
2. **Refresh**: pull down — **only the morphing indicator** appears, under the status bar; no
   linear bar anywhere; it morphs while the refresh runs and clears when done.
3. **Colour** (`01` §6): no lavender/pink cast on any surface (login fields, dashboard pills,
   share rows, nav pill, instance settings). Layout Inspector colour-sampling: pure greys.
4. **Cards/rows** (`03` §8): no shadows on page cards; static content sits on the page; rows
   transparent with hairline dividers only on long lists; section headers smaller and muted vs
   row titles; icons on instance rows bare and larger.
5. **Behaviour unchanged**: every action that existed before still exists and works — bell,
   settings, power, marketplace, trailing actions, create/delete, wizards, FAB menus. Nothing
   was added.

Screenshot the screen before and after each task (light + dark) and attach both to the task's
report so the owner can compare without rebuilding.

## 3. Grep gates (run per task; Z2 runs all)

| Gate | Command | Expected |
|---|---|---|
| Header retired (after Z1) | `grep -rn "UnifiedScreenHeader\|UnitedScreenHeader" app/src/main/java` | nothing |
| No refresh LinearProgressIndicator | `grep -rn "LinearProgressIndicator" app/src/main/java/.../ui` | only storage/usage bars, none bound to `isRefreshing` |
| No circular icon badges in instance settings | `grep -rn "CircleShape" app/src/main/java/.../ui/homepage/instancesettings` | only justified survivors (avatars) |
| No card shadows on pages | `grep -rn "cardElevation(defaultElevation = [^0]" app/src/main/java/.../ui` | dialogs/sheets/toasts only |
| Hard-coded colours | `grep -rn "Color(0x" app/src/main/java/.../ui \| grep -v theme/ \| grep -v widgets` | only the approved list in `01` §5 |
| No pinned action bar in setup | `grep -n "actions = {" app/src/main/java/.../ui/setup/ServerConfigBottomSheet.kt` | no `Surface(surfaceContainerLow, shadowElevation` behind `ActionButtons` |
| Old section-title style | `grep -rn "color = MaterialTheme.colorScheme.primary" app/src/main/java/.../ui/homepage/instancesettings/InstanceConfigScreen.kt` | nothing on section titles |

## 4. Done means (per task kind)

- **T1 (theme)**: both schemes define every role in `01` §2–3; light/dark/black visual checks
  pass; Dynamic and the other palettes untouched; no screen file edited.
- **C1 (scaffold)**: compiles standalone; hero/pill/fade/PTR behaviours match `02` §2 in light
  and dark; exactly one of `content`/`lazyContent` enforced.
- **C2 (indicator)**: single morphing indicator; pill surface gone; existing callers compile.
- **C3**: `ExpressiveIconButton` importable from its new file; header still compiles.
- **F1–F5**: the screen's acceptance bullets in `04` all pass, the §3 greps for that file pass,
  and the before/after screenshots are attached. No `UnifiedScreenHeader` import remains in the
  group's files.
- **G1–G5**: the universal recipe applied per `02` §7 row for that screen; the screen still
  performs its old actions; screenshots attached.
- **Z1**: file deleted; zero references; `MinimalBackHeader` restyled flat and all users
  compile.
- **Z2**: all gates in §3 green; full build `assembleGithubDebug` green; final screenshot pass
  over Home, Apps, Instance settings, Login, Server setup, one detail page, Settings in light
  and dark.

## 5. Regression watch-list (things this work could silently break)

- Two-pane/expanded layouts (`ListDetailLayout`, `AdaptiveDetailScreen`): verify a tablet-width
  emulator or rotation for `UserListScreen`, `AppsScreen`, VM/container info panes.
- `floatingNavBottomClearance()` still reserves scroll space above the floating nav on every
  migrated list.
- `contentKey` scroll reset: screens that previously re-created their list state on argument
  change keep that behaviour.
- The bell still opens `AlertsBottomSheet` with the unread badge intact on every screen that
  keeps it.
- Keyboard: setup/login forms still resize (`imePadding` in `OnboardingScaffold`) with the
  action buttons visible in the flow (TODO 10 outcome).
- Widgets and Glance previews are untouched (`ui/widgets/**` excluded).
