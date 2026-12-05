# Virtual machines and containers

Files: `ui/services/vm/` (VmsScreen, details/VmInfoScreen, VmInfoPane, devices, form), `ui/services/containers/` (ContainersScreen, details/ContainerInfoScreen, ContainerInfoPane, create, edit, volumes, devices), `ContainerVisuals.kt`, `VmVisuals.kt`.

## Current problems

- The list cards each had a 64 dp shape-box in a tone colour (the VM shape box was tertiary, containers used a per-type container colour) plus a status dot. Two different tints and a dot for one object.
- `ContainerVisuals` and `VmVisuals` mapped each state to a `StatusTone`, so every state had a colour. Running was green, suspended was blue, and the words were not always visible in the list.
- Detail heroes showed a status chip with an icon that repeated the state word.

## Done in this pass

- List cards: dot replaced by the state word (`ExpressiveStatusChip`) on the top row. Words are visible in both list and grid.
- Detail heroes: the chip keeps its word; the colour is now neutral except for error.
- `StatusTone` mapping is unchanged, but all non-error tones now render as ink or muted text.

## Proposed layout

- **List**: row = object name `titleMedium`, a muted line with the description or id, and the state word trailing. The 64 dp shape-box is removed from list rows (it is decoration); the type is written as a muted tag ("VM", "Docker", "LXC").
- **Detail**: hero = name `titleLarge`, state word, image or type as a muted line. Section headers: "Overview", "Resources" (vCPU, memory, disk as value rows), "Devices", "Storage", "Actions".
- **Console and power actions**: in an "Actions" section, not in the hero.

## Hierarchy

Name > state word > type or image > resource values > devices and volumes > actions.

## Outstanding

Source of truth: [`plans/02-title-and-page-structure.md`](../plans/02-title-and-page-structure.md)
(in-content hero titles, header retired) and
[`plans/03-cards-vs-direct-content.md`](../plans/03-cards-vs-direct-content.md) §1 and §7
(section-header role, what stays carded, icon treatment).

- The list-card shape-box is still used in the grid. `03` §7 keeps the catalog grid cards and the
  icon tile as identity, neutral; the type is also written as a muted tag ("VM", "Docker",
  "LXC"), so the grid keeps its icon.
- The VM and container forms were not reorganised; they should follow the form pattern in
  `visual-hierarchy.md`, with section headers as the `labelLarge` `onSurfaceVariant` eyebrow and
  fields directly on the page (`03` §1).
- Detail page titles move into the content as the `displaySmall` hero (`02` §2b).
