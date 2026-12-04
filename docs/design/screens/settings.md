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

- The theme picker still uses preview cards; convert to rows (the decision is the owner's; see `monochrome-theme.md`).
- The settings root has not been restructured into section headers yet.
