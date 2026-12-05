# Settings, theme and about

Files: `ui/settings/SettingsScreen.kt`, `ui/settings/SettingsScreenViewModel.kt`, `ui/settings/screens/` (ThemeScreen, AboutScreen, AppUpdateScreen, LicensesScreen), `ui/settings/logging/AppLoggingScreen.kt`, `ui/settings/sheets/ChangePasswordBottomSheet.kt`.

## Current problems

- The theme screen showed a row of eight preview cards, each with its own palette and a tinted surface. The choice was made by colour before the user read the name.
- The TrueHub preview was one of those cards and was the default.
- Settings rows used coloured leading tiles per group; the tiles were decoration more than navigation.
- Toggles (Black mode, compact nav) sat in cards with mixed padding.

## Done in this pass

- TrueHub palette removed from the theme picker. Monochrome is the first option and the default. The picker has six options now.
- Preview cards keep their swatch (the swatch is the preview of the scheme, so it stays) but the TrueHub swatch is gone.

## Proposed layout

- **Settings root**: section headers "Appearance", "Navigation", "Account", "Data and logs", "About". Each row is label left, value or chevron right. Leading icons are optional and neutral.
- **Theme**: a list of schemes as rows (name `titleMedium`, description `bodySmall` muted, selected marked with a trailing check). The swatch can stay as a small leading preview. Black mode is a label-value row with a switch.
- **About**: label-value rows for version, build, licenses.

## Hierarchy

Section header > row label > value. The selected theme is the trailing check, not a highlighted card.

## Outstanding

Source of truth: [`plans/02-title-and-page-structure.md`](../plans/02-title-and-page-structure.md)
(in-content hero titles, header retired) and
[`plans/03-cards-vs-direct-content.md`](../plans/03-cards-vs-direct-content.md) §1 and §7
(section-header role, what stays carded).

- The theme picker keeps its preview cards: the swatch is data, and `03` §7 deliberately leaves
  the theme picker preview swatches carded. The earlier "convert to rows" proposal is
  superseded; the decision to review colour is the owner's (see `monochrome-theme.md`).
- The settings root has not been restructured into section headers yet. Section headers use the
  `labelLarge` `onSurfaceVariant` eyebrow, not `titleMedium` (`03` §1).
- The page title moves into the content as the `displaySmall` hero (`02` §2b).
