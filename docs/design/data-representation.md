# Data representation

How status and data that used to be shown as dots, coloured pills and tinted badges are now shown. The rule: **a state is a word; a fact is a label-value row; a group has a section header; a tag is a line of muted text.** Nothing is conveyed by shape or colour alone.

Sources for the principle that colour must not be the only cue: WCAG 2.2, 1.4.1 Use of Color (https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html). Material 3 colour roles for the neutral container choices: https://m3.material.io/styles/color/roles.

## The components

| Component | Where it lives | What it renders now |
|---|---|---|
| `ExpressiveStatusChip(label, tone, icon?)` | `ui/components/expressive/ExpressiveStatus.kt` | The state word in `labelMedium`, in the tone's text colour. An optional small icon before it. No container. |
| `StatusTone.color()` | same | `onSurface` for positive, warning and info; `onSurfaceVariant` for neutral and outline; `error` for negative. |
| `ExpressiveBadge(label)` | `ui/components/expressive/ExpressiveCards.kt` | A tag in `labelMedium`, `onSurfaceVariant`. No container. Tags are joined with " · " when there are several. |
| `ExpressiveStatusDot` | removed | — |

## Mapping: old to new

| Old element | Where it was | New representation |
|---|---|---|
| Green/amber/red dot beside a row | Apps, Containers, VMs cards (top-right) | The state word as `ExpressiveStatusChip`, in the same position. |
| Dot inside a status pill | Alert services, API keys, users | `ExpressiveStatusChip` with the same label. |
| Dot + "Enabled"/"Disabled" pill in a hero | Alert service detail, API key detail, user detail | `ExpressiveStatusChip` as the hero's only state line. |
| Top-right status dot on the system hero | Homepage | Removed. The state is a `Connected` / `Disconnected` word under the uptime line. |
| "Healthy" / "Warning" / "Error" pill | Homepage storage card | Plain `labelMedium` word under the pool name. Error uses `error`. |
| "Active" / "Off" tinted chip | Homepage shares list, share detail | Plain word. Share detail uses `ExpressiveStatusChip`. |
| Tinted status card with icon | Pool details "Status & Health" | Neutral `surfaceContainerLow` card. The icon and the status word carry the meaning. Error keeps the error tint on the icon and word. |
| "Enabled" pill | Cloud sync task rows | `ExpressiveStatusChip`. |
| Level pill ("INFO", "ERROR") with dot | Alert class config | Plain `labelMedium` word in the level's colour (`error` only for critical). |
| "ON"/"OFF" pill | Disk detail SMART toggle | Plain `labelMedium` word, bold removed. |
| Disk type / size / bus pills | Disk detail hero | One `ExpressiveBadge` line: "SSD · 512 GB · SATA". |
| Metric pills ("Processor", "12 pts", "Snapshot") | Performance hero | One `ExpressiveBadge` line joined with " · ". |
| "SMB"/"NFS" + Active/Disabled pills | Share detail hero | `ExpressiveStatusChip` for the state, `ExpressiveBadge` for the protocol, on separate lines. |
| Count pill ("4") beside a section title | Homepage shares header | Plain `labelLarge` count in `onSurfaceVariant`. |
| Service name pill | Audit log rows | Plain `labelMedium` in `onSurfaceVariant`. |
| App tags ("Custom", "Migrated", "From K8s") | App info hero | State word on one line, tags on the next as one `ExpressiveBadge`. |
| Login connection status | Login | Neutral card. Words only, with the error tint kept for disconnected and error states. Retry stays. |
| Tinted icon tile (status) | Services list, users list, alert services list, audit log | Neutral `surfaceVariant` tile with `onSurfaceVariant` icon. Error tile keeps `error`. |

## Kept on purpose

- **Chart legend swatch** (dataset usage): a colour key that maps a series to a label. It is data, not status.
- **List bullet** (app image list): a marker, not status.
- **Navigation badge** (bottom bar): a count of unread items, not a status. Revisit with the navigation redesign.
- **✓ / ✗** before "Success" / "Failed" in the audit log: a glyph that repeats the word. Kept; the word is the source of truth.

## Patterns for new data

- A **state** is one word from a fixed vocabulary (Running, Stopped, Error; Enabled, Disabled; Active, Revoked; Locked). Use `ExpressiveStatusChip` so every screen uses the same word and the same colour rule.
- A **fact** is a label-value row: `labelSmall` caption above a `bodyMedium` value, or `bodyMedium` label with a right-aligned value. The label is muted.
- A **tag** is metadata about the object (type, protocol, origin). It is `ExpressiveBadge` and sits on one line, never in a container.
- A **count** belongs in the section header, as text.
- An **error** is the only case that is coloured. Use `error` for the word or the icon, and say what went wrong in the text.
