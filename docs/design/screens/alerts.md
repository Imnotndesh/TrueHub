# Alerts

Files: `ui/alerts/AlertsBottomSheet.kt`, `ui/alerts/AlertBellButton.kt`, `ui/alerts/AlertsViewModel.kt`, `ui/homepage/instancesettings/alertservice/` (AlertServicesListScreen, AlertServiceDetailScreen, AlertServiceCreateScreen, AlertClassesConfigScreen).

## Current problems

- The alert service list used a 44 dp tinted circle (green when enabled, grey when not), a tinted pill with a 6 dp dot, and a chevron. Three indicators for one state.
- The alert service detail hero had a tinted leading tile and a tinted pill with a dot.
- Alert classes config showed each level as a tinted pill with a dot (INFO blue, WARNING amber, ERROR red, CRITICAL red).

## Done in this pass

- Service list: pill and dot replaced by `ExpressiveStatusChip` ("Active" / "Off"). The icon tile is neutral.
- Service detail: badge replaced by `ExpressiveStatusChip` ("Enabled" / "Disabled").
- Alert classes config: each level is a plain `labelMedium` word in its colour. Only critical is `error`; warning and info are ink or muted.

## Proposed layout

- **List**: row = service name `titleMedium`, type as `bodySmall` muted, state word trailing. No icon tile needed: the type is the useful cue, and it is text.
- **Detail**: hero = name, type, state word. Section headers: "Delivery" (type and destination as value rows), "Levels" (per-class rows: class name left, level word right), "Actions" (test, edit, delete).
- **Bell and sheet**: the unread count stays a count; alert rows use the same row style as the list (title, muted detail, time trailing).

## Hierarchy

Service name > state word > destination > per-class levels > actions.

## Outstanding

Source of truth: [`plans/02-title-and-page-structure.md`](../plans/02-title-and-page-structure.md)
(in-content hero titles, header retired) and
[`plans/03-cards-vs-direct-content.md`](../plans/03-cards-vs-direct-content.md) §1 and §6
(section-header role, direct rows, icon treatment).

- The alert classes config list was not reorganised into section headers. Use the `labelLarge`
  `onSurfaceVariant` eyebrow (`03` §1); list rows are transparent with icons on the row, 24–28 dp
  neutral, no circle (`03` §6).
- The bell badge (`AlertBellButton`) is a count, kept as is.
