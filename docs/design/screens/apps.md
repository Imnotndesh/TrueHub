# Apps (catalog, details, marketplace, upgrade)

Files: `ui/services/apps/AppsScreen.kt`, `ui/services/apps/details/appdetails/` (AppInfoScreen, AppInfoPane, AppAdvancedInfoScreen, AppConfigScreen, AppResourceUsageScreen), `ui/services/apps/details/marketplace/`, `ui/services/apps/details/upgrade/`, `ui/services/apps/details/rollback/`.

## Current problems

- Grid cards (`AppsScreen`) showed the state as a dot in the top-right and the same state again in a chip in list mode. The two modes did not agree.
- The app info hero stacked the state badge, "Custom", "Migrated" and "From K8s" as three separate tinted pills.
- The version appeared as "v1.2.3" in muted text under the name, while the detail screens used "Version: …". Two formats for one fact.
- The "running" state used a green icon in the hero and a green dot in the card.

## Done in this pass

- Grid card: dot replaced by the state word (`ExpressiveStatusChip`) in the same position.
- Info hero: the state is a line of text; origin tags are one muted line joined with " · ".
- Both list and grid use `ExpressiveStatusChip` for the state word, so the two modes now show the same information.

## Proposed layout

- **Catalog**: a flat list. Row = app icon (kept: it identifies the app), name `titleMedium`, version `bodySmall` muted, state word on the trailing edge. Grid mode uses the same content in a card.
- **Detail**: hero = icon, name `titleLarge`, the state word, one muted line for the version and the origin tags. Then section headers: "Overview" (description), "Storage" (pool or volume), "Network" (ports), "Images" (bulleted image list kept as markers), "Actions" (start, stop, upgrade, rollback, delete).
- **Upgrade and rollback**: a summary with label-value rows (from version, to version, changes) and one primary action.

## Hierarchy

App name > state word > version > origin tags > section content. Resource numbers (CPU, memory) read as values in label-value rows under "Usage".

## Outstanding

- The advanced info screen still uses a dense mix of monospace values and tinted tiles; apply label-value rows and move monospace to values only.
- The app icon tile is `secondaryContainer`. It is an identity tile, not status; keep, but review against the monochrome palette once the owner decides on the palette question.
