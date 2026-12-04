# TrueHub design docs

This folder is the design record for the TrueHub Android client. It describes how the UI should look and why, and it is the contract the code is brought in line with.

| Document | What it covers |
|---|---|
| [`visual-hierarchy.md`](visual-hierarchy.md) | Type scale, weight, spacing, grouping and emphasis rules. The rules every screen follows. |
| [`monochrome-theme.md`](monochrome-theme.md) | The neutral default palette, why the blue/teal TrueHub theme was removed, and the token mapping. |
| [`data-representation.md`](data-representation.md) | How status and data that used to be shown as dots and pills are now shown: words, values, section headers, rows. |
| [`screens/`](screens/) | One file per area: the current problems, the proposed layout and the hierarchy for that page. |

## Principles

1. **Neutral first.** The interface is ink on paper, with one muted tone for secondary text. Colour is reserved for errors. A grey-scale screen is the default, not a fallback.
2. **Words over symbols.** A state is written as a word ("Running", "Disabled", "Locked"). A dot, a coloured pill or a tinted tile is not a status and is not used to carry one.
3. **Hierarchy from the scale.** Screens pick a type role (`titleLarge`, `bodyMedium`, `labelMedium`), not a size or a weight. Emphasis comes from the role, not from ad hoc bold.
4. **Group, then label.** Related facts sit under one section header. A label-value row is the unit of data; a card is a unit of navigation or a group, not a decoration.
5. **Same pattern, same place.** A status, a tag, a count and a value look the same on every screen. A user who learns one page should not have to relearn the next.
6. **Behaviour stays put.** The redesign changes presentation. Navigation, actions and data stay where they were unless a change is required to make the new layout work.

## How the docs fit together

- The **visual-hierarchy** rules define the building blocks (type roles, spacing, grouping).
- The **monochrome-theme** document defines the colour tokens those rules use.
- The **data-representation** document turns each dot, pill and badge into one of the building blocks.
- Each **screen** doc applies the three above to one page and lists what to change.

## Reference

The gold-standard reference for these practices is the reference Android app (`ewt-app-android`). Its theme (`core/designsystem/.../EwtTheme.kt`, `EwtTokens.kt`) and its shared components (`EwtComponents.kt`) are the source of the type scale, spacing tokens and section and list patterns. TrueHub copies the structure and discipline, not the branding or content.

## Status of the work

- Done in code: monochrome default, TrueHub palette removed, status dots removed, status pills and tinted badges converted to text, type scale centralised.
- Not yet done: the per-screen layout reorganisation described in `screens/`. Each screen doc lists what is outstanding.
