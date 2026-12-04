# Home (system overview)

Files: `ui/homepage/Homepage.kt`, `ui/homepage/HomepageViewModel.kt`, `ui/homepage/HomeSkeleton.kt`.

## Current problems (before this pass)

- The system hero had a 10 dp status dot in its top-right corner. The state had no word.
- The hero's action row was four coloured pills ("Update (n)" in amber, "Performance" in primary, "Instance Settings", "System Information"). Two of them were tinted to look like status.
- The storage card's "Healthy / Warning / Error" was a tinted pill. The same information was already in the text below.
- Each share row ended in a tinted "Active" or "Off" chip, and the section title had a count in a pill.
- Share rows mixed a tinted icon tile (primary or secondary) with the chip, so each row carried three competing accents.

## Done in this pass

- Status dot removed. The hero shows "Connected" or "Disconnected" as a word under the uptime line (`ExpressiveStatusChip`, error only when disconnected).
- Hero actions are neutral (`surfaceContainerHigh`, `onSurface`). The Update action keeps its count in the label.
- Storage status is a word under the pool name. Error uses the error colour.
- Share state is a plain `labelMedium` word ("Active", "Off"). Count is plain text.

## Proposed layout

1. **Hero** (one card): hostname as `headlineSmall`; version as `bodyMedium` muted; uptime as `bodySmall`; connection word as `labelMedium`.
2. **Actions**: a single row of neutral chips, in the order Update (only when present), Performance, Instance settings, System information.
3. **Storage** (section header "Storage"): pool name as `titleMedium`; the state word; a value row for Used, Free, Total, Fragmentation; the progress bar. The "Storage details missing" line stays.
4. **Shares** (section header "Shares" with a count as text): one row per share. Row: title `titleMedium`, path `bodySmall` muted, state word on the trailing edge. No icon tile, or a neutral one.
5. **Empty** states keep their centred icon and text, with the icon in `outline`.

## Hierarchy

Hostname > connection word > storage state > primary storage value (used) > share names > secondary paths and metadata.

## Outstanding

- The section headers ("Storage", "Shares") are still the card titles in `primary` colour. Move to `titleMedium` in `onSurface` to match the header rule.
- The hero still uses `FontWeight.Bold` on the hostname; switch to the role's weight.
- The glass-style card background (`surface.copy(alpha = 0.35f)`) and the gradient border are decorative and do not match the reference's flat card. Decide whether to keep them.
