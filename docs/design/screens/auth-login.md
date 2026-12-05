# Login, setup and accounts

Files: `ui/login/LoginScreen.kt`, `ui/login/LoginScreenViewModel.kt`, `ui/setup/` (WelcomeScreen, ServerConfigBottomSheet, OnboardingScaffold), `ui/account/AccountSwitcherScreen.kt`, `ui/profile/ProfileScreen.kt`.

## Current problems

- The connection card on the login screen had a tinted background (blue for connected, amber for connecting, red for disconnected) and an 8 dp dot before the word. The tint and the dot both repeated the word.
- The account switcher used a `CircleShape` avatar and a dot for the active account.
- The profile screen used a badge icon beside the user's role.

## Done in this pass

- Connection card: dot removed; the word is the state (`Connected`, `Connecting…`, `Disconnected`, `Connection Error`, `Checking connection…`); background is neutral; text keeps the tone colour, which is error only for disconnected and error states; Retry remains.

## Proposed layout

- **Login**: title `headlineSmall`; the server host as `bodySmall` muted; the fields; the primary button. The connection word sits under the server field as a line of text, not in a card.
- **Setup/welcome**: one title, one line of explanation, one primary action. No decorative tinted surfaces.
- **Account switcher**: rows with name `titleMedium`, server as `bodySmall` muted, "Active" as a trailing word. Avatar stays (it identifies the account).
- **Profile**: section headers "Account" (username, full name, email) and "Security" (change password, sign-out) as label-value rows.

## Hierarchy

Title > server > fields > primary action > connection word. On the profile, the account name > role > security actions.

## Outstanding

Source of truth: [`plans/02-title-and-page-structure.md`](../plans/02-title-and-page-structure.md)
(in-content hero titles, header retired) and
[`plans/03-cards-vs-direct-content.md`](../plans/03-cards-vs-direct-content.md) §5 (login and
setup flattening).

- The connection card is still a card; the proposal is to make it a text line under the server
  field. `03` §5 removes the login form card as well, so the segmented control, fields and
  autologin switch sit directly on the page with 16 dp gaps.
- The page title moves into the content as the `displaySmall` hero (`02` §2b), not the header's
  `headlineSmall`; the header is retired.
- The account switcher avatar and the active dot have not been changed yet (the active marker is
  still a dot).
