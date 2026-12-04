# Instance settings and system information

Files: `ui/homepage/instancesettings/` (general, advanced, systeminformation, network, service, users, apikeys, boot, cloudsync, audit, alertservice, appimages, globalvirt), `ui/homepage/systemupdate/`.

## Current problems

- Users, API keys and alert services each carried the same three-part pattern: tinted icon tile, name, and a tinted pill with a dot. The pattern was repeated, not shared.
- Detail heroes (`DetailHeroCard`) used a tinted leading tile and a tinted badge for the same state, so colour was doubled.
- Boot environments showed a dot for the active environment and the word "Active" beside it.
- Service list rows used a tinted circular icon in the state colour (green/grey/red/amber). The icon was the only status cue for some states.
- Mixed `FontWeight.Bold` and `SemiBold` on titles of the same role.

## Done in this pass

- Users list and user detail: pills replaced by `ExpressiveStatusChip` ("Locked" in error; "Admin", "System", "Active" neutral).
- API key list and detail: pills replaced by `ExpressiveStatusChip` ("Revoked" in error; "Active" neutral).
- Alert service list and detail: pills replaced by `ExpressiveStatusChip` ("Active"/"Off", "Enabled"/"Disabled").
- Alert class level: pill replaced by a plain word in the level colour (error only for critical).
- Cloud sync task rows: "Enabled" pill replaced by `ExpressiveStatusChip`.
- Boot environments: the dot removed. The word "Active" stays.
- Service rows: icon tile is neutral except failed or error (which keeps `error`).

## Proposed layout

- **Lists** (users, keys, services, alerts): row = leading neutral icon tile (optional), title `bodyLarge` SemiBold, subtitle `bodySmall` muted, trailing state word. One row style for all lists.
- **Detail pages**: hero with the subject name (`titleLarge`), a one-line subtitle, the state word. Below it: section headers "Details", "Permissions" or "Configuration", each with label-value rows. Toggles and destructive actions go in a final "Actions" section.
- **System information**: section headers "Hardware", "Software", "Version"; value rows only. No tinted tiles.
- **Audit log**: one row per entry; the service name is a muted tag; the outcome word leads the line; the ✓/✗ glyph stays.

## Hierarchy

Subject name > state word > primary value > section header > row labels > metadata. Within a row the title is the subject, the trailing word is the state.

## Outstanding

- Detail hero icon tiles still use the state colour (`statusColor.copy(alpha = 0.12f)`). Change to neutral; keep `error` for locked or revoked.
- Several screens still use `FontWeight.Bold` on titles. Remove in favour of the scale.
- The Advanced and General settings screens were not restructured in this pass; they need section headers and label-value rows.
- The network and boot screens still have `CircleShape` icon tiles in primary tints.
