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

- The network edit form was not reorganised.
- The toggle card on service detail should become a row inside a "Configuration" section.
