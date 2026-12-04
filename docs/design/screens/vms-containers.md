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

- The list-card shape-box is still used in the grid; decide whether the grid keeps the icon (it is the only visual difference between object types).
- The VM and container forms were not reorganised; they should follow `visual-hierarchy.md` section headers.
