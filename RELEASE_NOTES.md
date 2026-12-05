## TrueHub v0.9.0-Alpha

This release is the big UI pass: a flatter, more expressive TrueNAS client with
detail pages that behave the way you expect.

### Highlights

- **Expressive redesign across the app** — new page scaffold with collapsing
  hero titles, flat cards, bare list icons and consistent spacing on every
  screen.
- **Play Store-style marketplace** — app pages open with an immersive feature
  screenshot carousel that runs under the status bar and back button, with a
  readability gradient, an icon-led header and an in-app WebView for homepages.
- **New search experience** — the search field lives at the bottom of the page,
  with recent searches above shaped quick actions, proper IME handling and
  results that keep the field in place.
- **Reworked install flow** — installing an app now uses the same app-edit
  layout: a clear title, flat configuration sections and a floating
  cancel/install toolbar.

### Apps and marketplace

- App details: icon to the left of the title, no icon container, no redundant
  "By …" or health line, shortened version strings and formatted update dates.
- Marketplace app cards, category rows and the featured carousel got stable
  keys and smoother paging.

### Instance settings and API keys

- API key details no longer display the key hash.
- Creating a key now picks the owner from your real TrueNAS users instead of
  free text; built-in system accounts are excluded, administrators are allowed.
- The expiry date uses a calendar picker (past dates disabled) and is written
  as an ISO `yyyy-MM-dd` value.

### Performance and polish

- Scrolling detail pages no longer recompose the whole screen on every frame;
  the back pill and status-bar fade only redraw when their state changes.
- Removed redundant size animations and shadows from the floating back pill,
  bottom navigation and search button.
- Fixed home skeleton scrolling inside the page list and retired leftover
  tint/badge styling.

### Documentation

- README now carries a generated banner and three feature screenshots, and
  notes that the GitHub repository is a mirror of the Forgejo repository.
- Release builds are marked as pre-releases when the tag contains `Alpha`.

### Download

Choose the APK matching your device architecture (ARM64 for most modern
phones): `armv7a`, `arm64`, or `x86_64`.

If your existing install was signed with a different certificate, uninstall it
before installing this build.
