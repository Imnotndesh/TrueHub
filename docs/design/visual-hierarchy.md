# Visual hierarchy

The rules that decide what a reader sees first, what belongs together, and what is secondary. They apply to every screen. A screen doc may narrow them, but it does not override them.

## Sources

- Material 3 type roles (display, headline, title, label, body): https://m3.material.io/styles/typography/applying-type
- Material 3 type scale tokens: https://m3.material.io/styles/typography/type-scale-tokens
- Material 3 colour roles (surface and container roles, "on" pairs): https://m3.material.io/styles/color/roles
- Material 3 tone-based surfaces ("surface container" as the default container role): https://m3.material.io/blog/tone-based-surface-color-m3
- Android layout basics (consistent spacing between like elements): https://developer.android.com/design/ui/mobile/guides/layout-and-content/layout-basics
- WCAG 2.2, 1.4.1 Use of Color (do not rely on colour alone to convey information): https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html
- WCAG 2.2, 1.4.3 Contrast (Minimum), 4.5:1 for body text: https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html

The reference app's `EwtTheme.kt` (type scale) and `EwtTokens.kt` (spacing, radius) are the working source for the numbers below.

## 1. Type roles

Use a role; do not set a size. Weight comes from the role.

| Role | Use on TrueHub | Weight |
|---|---|---|
| `displaySmall` | Page hero title, rendered in the content at the top of every page (the subject name) | SemiBold |
| `headlineSmall` | Smaller hero title where the subject name is long (for example a long hostname); an opt-down, never the default | SemiBold |
| `titleLarge` | Card title in a hero; sheet and dialog title | SemiBold |
| `titleMedium` | List-row title | Medium |
| `bodyLarge` | List-row primary text when the row has no subtitle | Normal |
| `bodyMedium` | Values in label-value rows, descriptions, empty-state text | Normal |
| `bodySmall` | Secondary line under a title (path, id, version) | Normal |
| `labelLarge` | Section header (an eyebrow, not a title) | Medium |
| `labelMedium` | Status word, tag, count, metadata | Medium |
| `labelSmall` | Field label above a value, uppercase-style captions | SemiBold |

Rules:

- One emphasised element per group. If a title is SemiBold, its subtitle is Normal.
- Do not use `FontWeight.Bold` on screens. The scale already carries the emphasis. The remaining explicit `Bold` overrides are candidates for removal.
- Monospace is for values a user copies or compares (IDs, paths, hashes, IPs), and nothing else.
- Never put two text roles of the same size side by side to differentiate them. Change the role.
- **Section header: an eyebrow, not a title.** Use `labelLarge` (14 sp Medium) in `onSurfaceVariant`, with 24 dp of space above the group and 8–12 dp below. It must read smaller and muted against the row titles (`titleMedium` 16 sp `onSurface`) and the hero (`displaySmall` 38 sp), never at the same size and weight as body text. This supersedes the earlier "section header = `titleMedium` `onSurface`" wording in this document and in the screen docs; the source of truth is [`plans/03-cards-vs-direct-content.md`](plans/03-cards-vs-direct-content.md) §1 (TODO 15). The page hero title rule comes from [`plans/02-title-and-page-structure.md`](plans/02-title-and-page-structure.md) §2b: `displaySmall` in the content, not a fixed header.

## 2. Spacing

Use one scale. The reference app's tokens (`EwtSpacing`) are the model: 4, 8, 12, 16, 20, 24, 32 dp.

| Token | dp | Use |
|---|---|---|
| xs | 4 | Gap between a label and its value, icon to text |
| sm | 8 | Gap between tags, between the title and subtitle |
| md | 12 | Row inner vertical padding; gap between items in a list |
| lg | 16 | Gap between a card's title and its content; screen gutter inside a card |
| xl | 20 | Card inner padding; screen horizontal gutter (`EwtSizes.screenGutter`) |
| xxl | 24 | Gap between sections |
| huge | 32 | Gap before a destructive or footer block |

Rules:

- Gaps between sections are larger than gaps between items in a section. The ratio is at least 2:1 (24 dp between sections, 8 to 12 dp between items).
- Like elements get the same spacing everywhere (Android layout basics). A row on one screen and a row on another use the same padding.
- Content width is capped at 840 dp on large windows so a desktop-sized window does not stretch rows.

## 3. Grouping

A group is a set of facts about one thing. Grouping is what makes a page scannable.

- **Section header** above each group. Use `labelLarge` in `onSurfaceVariant` (an eyebrow, not a title), one line, no decoration. The header names the group ("Status", "Network", "Storage"), not the field.
- **Label-value row** for facts. The label is `bodyMedium` in `onSurfaceVariant`, the value is `bodyMedium` in `onSurface` and right-aligned or in its own line. Use a divider between rows only when the list is long (more than four rows).
- **Card** around a group only when the group is a unit of navigation (it opens something) or when it needs a boundary on a list page. A card that only holds two lines of text is a section header with a row, not a card.
- **Hero** at the top of a detail page: the subject (name, icon, one state word, one or two tags). One hero per page. It carries no action buttons beyond the page's primary action.

## 4. Emphasis

Emphasis is ranked, and the ranking is the same on every page:

1. The subject's name (hero title or list-row title).
2. The state, as a word (`labelMedium`, `onSurface` for normal, `error` only for a failure).
3. The primary value the user came to read (a size, a count, a percentage).
4. Secondary metadata (ids, paths, versions, timestamps) in `bodySmall`, `onSurfaceVariant`.

Rules:

- Do not colour text to emphasise it. Colour is for errors only (see `monochrome-theme.md`).
- Do not use an icon in front of every row. An icon earns its place when it tells the user something the text does not, such as the kind of object (disk, share, VM) on a list whose rows are mixed.
- A count goes in a section header as text ("Shares · 4"), not in a pill.

## 5. Cards and surfaces

- Card container: `surface` with a 1 dp `outlineVariant` border at 40% opacity, radius 20 dp (`largeIncreased`). The reference uses the same radius for entry cards.
- Nested tiles use the concentric-corner rule from the reference (`EwtRadius.inner`): inner radius = outer radius minus the gap.
- No elevation shadows on page cards. Elevation is for sheets, dialogs and floating chrome (the back pill and the nav pill). See [`plans/03-cards-vs-direct-content.md`](plans/03-cards-vs-direct-content.md) §2.
- A tinted surface (any colour other than neutral) signals an error and nothing else.

## 6. Touch and density

- Minimum touch target 48 dp (`EwtSizes.touch`). Rows that are tappable are at least 56 dp tall.
- Dense lists (more than about 12 rows, such as logs and services) use the dense row (8 dp vertical padding). All other lists use 12 dp.

## 7. Checks for a screen

Before a screen is done, confirm:

- Every heading is a role from section 1, not a size.
- Every group has a section header, and the header is above the group, not inside it.
- No status is shown by colour or shape alone; each has a word.
- Only error-state text or icons are coloured.
- No dots, pills, or tinted badges remain (see `data-representation.md`).
- The primary value of the page is the first thing read after the subject.
