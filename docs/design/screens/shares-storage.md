# Shares, storage, pools and disks

Files: `ui/homepage/pools/PoolDetailsScreen.kt`, `ui/homepage/details/DiskInfoScreen.kt`, `ui/homepage/details/ShareInfoScreen.kt`, `ui/homepage/details/PerformanceScreen.kt`, `ui/homepage/dataset/` (DatasetExplorerScreen, DatasetPickerSheet, ServerPathPickerSheet), `ui/homepage/shares/CreateShareScreen.kt`.

## Current problems

- Pool details showed the health status as a full tinted card (green, amber or red background) with an icon and a title. The card was the loudest element on the page for a state that was usually "healthy".
- The disk hero had three tinted pills (type, size, bus) and a fourth pill for the SMART ON/OFF state. The same information was in four containers.
- The share hero had SMB/NFS, Active/Disabled and any feature chips, all as pills.
- The dataset explorer used a 10 dp colour dot as a chart legend (correct: it maps a series).

## Done in this pass

- Pool status: the card is neutral. The icon and status word carry the meaning; error keeps the error tint.
- Disk hero: type, size and bus are one muted tag line. The SMART state is a plain word (no pill).
- Share hero: the state is an `ExpressiveStatusChip`; the protocol is an `ExpressiveBadge` on its own line; feature chips are kept as given.
- Performance hero: the three metric labels are one muted tag line.
- Chart legend swatch: kept (it is data).

## Proposed layout

- **Pool detail**: hero = pool name `titleLarge`, state word, and one muted line for the topology. Section headers: "Capacity" (used, free, total, fragmentation as value rows, with the bar under them), "Health" (state word and status detail text), "Datasets", "Actions".
- **Disk detail**: hero = disk name, the tag line. Section headers: "Identity" (serial, model, firmware as label-value rows), "Health" (SMART state word, temperature), "Actions".
- **Share detail**: hero = share name, path as muted subtitle, state word and protocol tag. Section headers: "Access" (path, hosts, users), "Options" (toggles), "Actions".
- **Dataset explorer**: a list of rows; the usage bar sits under each row, with the legend under the bar.

## Hierarchy

Name > state word > primary capacity value > health details > secondary capacity values > actions.

## Outstanding

Source of truth: [`plans/02-title-and-page-structure.md`](../plans/02-title-and-page-structure.md)
(in-content hero titles, header retired) and
[`plans/03-cards-vs-direct-content.md`](../plans/03-cards-vs-direct-content.md) §1–2 (section
headers, flat cards, no state tint).

- The disk and share screens still use `FontWeight.Bold` on values and some titles.
- The health banners on the disk and performance screens still tint their container by state.
  Convert to neutral content with the error tint only for failure; page cards keep no elevation
  and carry a 1 dp `outlineVariant` border at 40% (`03` §2).
- Create-share form was not restructured; it needs label-value summary and section headers. Forms
  sit directly on the page with no wrapping card, and section headers use the `labelLarge`
  `onSurfaceVariant` eyebrow (`03` §1).
- Detail page titles (pool, disk, share, dataset) move into the content as the `displaySmall`
  hero (`02` §2b).
