# Network and services

Files: `ui/homepage/instancesettings/network/` (NetworkScreen, NetworkEditScreen, NetworkSummaryViewModel), `ui/homepage/instancesettings/service/` (ServicesScreen, ServiceDetailScreen).

## Current problems

- Network interface rows used a `CircleShape` icon tile in a tone colour and a status word beside it. The tile and the word said the same thing.
- Services list used a tinted icon (green for running, amber for paused, red for failed, grey otherwise). Four colours for four words the list already shows.
- The service detail hero showed the state with a chip that repeats the icon and the word.
- The start-on-boot toggle sat in its own card below the hero, with no section header.

## Done in this pass

- Services list: icon tile is neutral, error keeps `error` for failed and error states.
- Service detail: the state chip is text (`ExpressiveStatusChip`) with the icon kept (the icon adds the kind of state: play, stop, pause).

## Proposed layout

- **Network list**: row = interface name `titleMedium`, the address as `bodySmall` muted, the state word trailing. Section headers group interfaces by kind (physical, bridge, VLAN, bond).
- **Network detail/edit**: section headers "Addressing" (IPv4, IPv6, gateway as value rows), "Routing", "Options". The edit form uses label-value summary above the fields.
- **Service list**: row = service name `titleMedium`, the state word trailing, PIDs as `bodySmall` muted when running. Neutral icon tile only if the icon adds meaning.
- **Service detail**: hero = service name, state word. Section header "Configuration" with the start-on-boot toggle as a label-value row (label left, switch right). Section header "Actions" for start, stop, restart.

## Hierarchy

Service or interface name > state word > address or PIDs > configuration > actions.

## Outstanding

Source of truth: [`plans/02-title-and-page-structure.md`](../plans/02-title-and-page-structure.md)
(in-content hero titles, header retired) and
[`plans/03-cards-vs-direct-content.md`](../plans/03-cards-vs-direct-content.md) §1 and §6
(section-header role, direct rows, icon treatment).

- The network edit form was not reorganised. Forms sit directly on the page with no wrapping
  card, 16 dp gaps between label and field (`03` §1).
- The toggle card on service detail should become a row inside a "Configuration" section.
  Section headers use the `labelLarge` `onSurfaceVariant` eyebrow (`03` §1).
- Network and service rows drop the `CircleShape` icon tile: the icon sits on the row at 24–28 dp,
  `onSurfaceVariant`, with `error` only for failed states (`03` §6).
- Page and subject titles move into the content as the `displaySmall` hero (`02` §2b).
