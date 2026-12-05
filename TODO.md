# TrueHub — Backlog / TODO

Work items for future dev sessions. Pick these up in order when picking a new task.

1. **App-wide cache improvement**
   Improve caching across the app (API responses, pooled data, images, instance data) to reduce network chatter and speed up screens.

2. **Easier account switching and preloading of other accounts**
   Make switching between saved TrueNAS accounts smoother, and preload/prime data for the other accounts in the background so switching feels instant.

3. **More widgets**
   Add additional home-screen widgets beyond the existing Quick Launch / Apps Updates / Storage Pools ones.

4. **Fix search navigation**
   Search currently doesn't return to the previous page (it goes to the homepage by default, or doesn't close properly). Fix back-navigation and dismissal of the search overlay.

5. **Dynamic performance polling based on the selected filter**
   The performance screen should adjust its polling interval depending on which metric/timescale filter is selected (e.g. poll faster for short windows, slower for long ones).

6. **Fingerprint auth in the Privacy section**
   Add biometric (fingerprint) authentication option to the Settings → Privacy section (gate sensitive actions/info behind it).

7. **Add profile info for the user**
   Show the currently logged-in user's profile information (name, account details) somewhere sensible (Profile screen).

8. **Fix the Licenses page**
   The Licenses page is broken/incomplete; fix data loading and rendering of the open-source licenses.

9. **Figure out shares mounting or access from the app**
   Explore supporting mounting or direct access to TrueNAS shares from within the app (SMB/NFS) or opening them externally.

10. **Server setup: Cancel and Connect Now belong on the page**
    On the Server setup screen the Cancel and Connect Now buttons sit in a separate pinned bottom bar (a shadowed surface outside the scrolling content). Render them as part of the page itself, in the normal content flow, not as a floating bottom bar. See `ServerSetupScreen` in `ui/setup/ServerConfigBottomSheet.kt` (`actions` slot of `OnboardingScaffold`).

11. **Remove card shadows in selected areas**
    Cards currently sit on drop shadows, which makes some screens (Server setup especially) look heavy and dated. Remove the shadows from cards in the selected areas and use a flat surface with a 1 dp outline instead, matching the monochrome card style. This includes the Server setup cards (`ServerUrlCard`, `SecurityCard`, `InfoCard`, `ErrorCard` at `CardDefaults.cardElevation(2.dp)`) and the elevated surfaces around them (`shadowElevation` in `ServerConfigBottomSheet.kt` and `OnboardingScaffold.kt`).

12. **Login screen: surface colours, segmented control, and the form card**
    Three problems on the Login screen (`ui/login/LoginScreen.kt`):
    - **Surface colours.** The form card and fields show a lavender tint that clashes with the near-white page background. Cause: `MonochromeLightColors`/`MonochromeDarkColors` in `AppTheme.kt` leave the Material 3 `surfaceContainer*` tokens unset, so they fall back to Material's default lavender-neutral values. Define the full `surfaceContainer*` set (and any other unset M3 tokens) in zinc so every surface matches the monochrome palette.
    - **Password / API Key split button looks bad.** The selected segment uses `primaryContainer` with a checkmark and the unselected one is transparent with an outline; the result reads as two mismatched halves. Rework it as one clean, consistent control that matches the monochrome hierarchy (see `loginSegmentColors()` and the `SingleChoiceSegmentedButtonRow`).
    - **The card should not exist.** The `Card` wrapping the login fields (`surfaceContainerLow`, 24dp corners) should be removed entirely: put the fields directly on the page, with spacing and hierarchy only.

13. **Dashboard: render on the page, not on cards, and drop the tinted surfaces**
    The Dashboard still reads as cards on cards with odd colouring instead of one monochrome page:
    - **Colours are not monochrome.** The quick-action pills (Performance / Instance Settings / System Info in `PillChip`), the share rows (`surfaceContainerLow`), the system overview card and the floating bottom nav pill all carry a lavender tint. Same root cause as item 12: the `surfaceContainer*` tokens are unset in the monochrome scheme. Every surface must read as zinc/white or zinc/near-black, with no coloured fills.
    - **Too much separation.** Card-in-card nesting and the dividers between share sections create visual boxes for no reason. Use plain sections on the page: a section title, then the rows directly, with whitespace and a type scale for grouping.
    - **Render directly on the page.** Like `ewt-app-android`, static content (system overview, status, counts) should sit on the page itself rather than inside a bordered or filled container. Lists (e.g. the SMB/NFS share rows) can keep their row structure, but they must blend in colour-wise: same page surface, no tinted or filled row backgrounds, separation only by spacing or a hairline divider. This applies to the system overview, shares (SMB/NFS) and the navigation chrome.

14. **Home storage card: minimise to a bar and health, support multiple pools**
    The storage card repeats information that is available one tap away in the pool detail pane (used / free / total / fragmentation values as separate rows). Reduce each pool to a compact row: pool name, health status, and a single storage bar, keeping the tap-through to the pool detail. Because each pool becomes a row, show all pools in that block (multiple pools) instead of a full card per pool. See `StorageCard` and the `Storage` section in `ui/homepage/Homepage.kt` (`state.poolDetails.forEach`).

15. **Dashboard titles do not read as titles**
    Section titles ("Storage", "SMB shares", "NFS shares") and the card-level headings do not establish hierarchy: they sit at a similar weight and size to body content, so the page has no clear scan path. Research current practice for typographic hierarchy on mobile (type scale, weight and colour contrast, spacing between sections, eyebrow/label vs title vs value roles) and apply it to the Dashboard first, then to the rest of the app. Sources should be cited in the design docs (`docs/design/visual-hierarchy.md`). See `ExpressiveSectionHeader` (`titleMedium`, `onSurface`) and the headings in `ui/homepage/Homepage.kt`.

16. **Pull to refresh shows two indicators**
    Pulling to refresh shows the Material 3 morphing pull indicator and also pops up a linear progress bar. Keep only the morphing pull indicator and remove the extra progress bar. The bar comes from `UnifiedScreenHeader` (`LinearProgressIndicator` shown when `isRefreshing = true`, `ui/components/UnitedScreenHeader.kt`); audit screens that pass `isRefreshing = true` so the duplicate does not reappear elsewhere.

17. **Tinted surfaces also affect Instance settings and dark mode**
    The same lavender/non-monochrome surfaces reported on Login and the Dashboard appear in Instance settings and in dark mode as well. Treat this as one app-wide fix, not per screen: define the complete Material 3 colour scheme (at minimum `surfaceContainer` variants plus any other unset tokens) for both `MonochromeLightColors` and `MonochromeDarkColors` in `AppTheme.kt` in zinc, and then sweep every screen for hard-coded or leftover default-derived colours. Covers items 12 and 13 on every screen.

18. **In-content titles for every page; retire the unified header**
    Every page should adopt the reference app's title treatment (`~/Work/ewt-app-android`): a large title that is part of the page content and rendered a little lower down, not a fixed top-bar title. In the reference this is the "hero" item at the top of the scrolling list, offset below the status bar (`.padding(top = 96.dp)`), using `MaterialTheme.typography.headlineLarge` with the subtitle as `bodyMedium` in `onSurfaceVariant`; actions sit on the title row at the right.
    The owner has explicitly approved dropping the unified header app-wide: remove `UnifiedScreenHeader`/`UnitedScreenHeader` from all pages so the content itself gets the space. Start with Home, Apps and Instance settings, then convert the rest. See `EwtCollapsedHeader`/`EwtCollapsingScreen` in `core/designsystem/.../EwtComponents.kt` in the reference.

19. **Instance settings lists: icons without circular backgrounds**
    In the Instance settings lists, the symbolic icons sit inside a circular (or rounded) tinted background. Remove the circular background and render the icon directly on the card/row, and make the icons larger. The icon should read as part of the row, not as a badge on top of it.

20. **Adopt Material 3 Expressive for graphs and stat presentation**
    Move the performance/graph screens and stat blocks to the Material 3 Expressive language (reference: the M3 Expressive steps screen — rounded, tall, wavy-topped bars with a shape marker on the highlighted bar; a big figure with a small unit caption; segmented pill filters; value rows with pill containers and status glyphs).
    - Replace the plain MPAndroidChart line/bar rendering in `ui/homepage/details/PerformanceScreen.kt` (and any other chart hosts) with an expressive presentation: smooth curved lines or rounded wavy bars, gradient fills in zinc, rounded caps, a highlighted point/bar marked with a `MaterialShapes` shape, no gridline clutter.
    - Restyle the Day/Week/Month/Year filters as the expressive segmented pill bar (selected segment on a surface pill), replacing the current `SingleChoiceSegmentedButtonRow`.
    - Present the headline metric as a large figure with a quiet unit caption and a one-line summary, and present breakdown values as expressive rows (pill container, muted label, large value, optional check glyph).
    - Keep it monochrome: no coloured series unless it is an error. Apply the same treatment to app resource usage and any other graph surfaces.
    - Verify light and dark, and on the Pixel 8a.
