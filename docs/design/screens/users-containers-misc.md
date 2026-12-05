# Remaining areas: users, cloud sync, boot, certificates, support, widgets

Short list of areas that were touched by the status cleanup but not otherwise reorganised.

- **Users** (`instancesettings/users/`): list row and detail hero now use `ExpressiveStatusChip`. Detail should use section headers "Account", "Permissions", "Access" with label-value rows. Edit form not restructured.
- **Cloud sync** (`instancesettings/cloudsync/`): "Enabled" pill is now `ExpressiveStatusChip`. Task rows should show the provider and path as muted metadata; the credential wizard is not restructured.
- **Boot** (`instancesettings/boot/`): active-environment dot removed; "Active" word kept. Boot pool and environment detail need label-value rows (size, used, created).
- **Certificates, KMIP, SNMP, SSH, FTP, NFS, SMB** (`instancesettings/…` and `ui/homepage/instancesettings/…` forms): not reviewed in this pass. Apply the form pattern in `visual-hierarchy.md`.
- **Widgets** (`ui/widgets/`): Glance widgets have their own colour system; excluded from this pass.
- **Toasts** (`ui/components/ModernToast.kt`): icon tint now comes from `StatusTone.color()`, so success, info and warning toasts are neutral. Error toasts keep the error colour. Review whether the toast needs a word to distinguish success from info.

Where the replication plans change the approach, they are the source of truth:
[`plans/02-title-and-page-structure.md`](../plans/02-title-and-page-structure.md) for in-content
`displaySmall` hero titles and the retired header, and
[`plans/03-cards-vs-direct-content.md`](../plans/03-cards-vs-direct-content.md) §1 and §6 for the
`labelLarge` `onSurfaceVariant` section-header eyebrow, direct rows, icon treatment and the
removal of circular icon tiles.
