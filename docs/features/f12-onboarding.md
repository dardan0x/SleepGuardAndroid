# F12 — Onboarding and permissions

A first-launch onboarding in both brands, as on iOS: Welcome, Features, Privacy, Microphone and Start, with iOS's text, Skip, Back, the page dots and swiping. Android adds two pages: Notifications (Android 13+; the notification keeps a night recording) and Battery (guidance so the system doesn't stop the night). The app shows onboarding until it is finished (iOS's `hasCompletedOnboarding`). Battery guidance uses no special permission: the system's battery-optimisation list opens from onboarding, a Settings row and a prestart tip.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/onboarding/OnboardingPages.kt` | SleepCore's `OnboardingPages`/`OnboardingPage`, with its tests; Android's pages are values the app passes |
| `core/domain/…/settings/SleepPreferences.kt`, `adapter/persistence/…/PreferencesCodec.kt` | `hasCompletedOnboarding` under iOS's key |
| `feature/onboarding/` | `OnboardingViewModel`, `OnboardingUiState`, `OnboardingRoute`, `OnboardingScreen`, the pages, strings, icons |
| `core/designsystem/…/RecordingButtons.kt` | Start and Stop recording buttons, shared by the prestart, the bedside clock and onboarding |
| `feature/settings/…/SettingsPermissions.kt` | Microphone and background battery rows |
| `feature/recording/…/Prestart*.kt` | Permissions passed in; the battery tip |
| `app/…/platform/NightPermissions.kt` | The one Android-version branch: which permissions a night and onboarding ask for |
| `app/…/MainActivity.kt`, `AppGraph.kt`, `navigation/AppNavDisplay.kt` | The first-launch gate, the page list, the battery-settings intent |

## Routes

| Intent | Navigation |
|--------|-----------|
| First launch | Onboarding instead of the tabs, until finished |
| Start Recording (last page) | Finishes; the prestart over the dashboard |
| Just browsing (last page) | Finishes; the start tab, or a link that arrived meanwhile |
| Battery button, Settings row, prestart tip | The system's battery-optimisation list (the app's settings where a maker dropped it) |
| System Back in onboarding | A page back; from the first page, leaves the app |

## State

- `OnboardingViewModel`: the page, Skip and Back offered, each permission page's state (not asked, requesting, granted), and how it was finished. Granted shows for 0.8 s then moves on; refused moves on at once; a check on resume can grant or take back.
- The app reads `hasCompletedOnboarding` once at launch; afterwards only finishing ends onboarding.
- `SettingsUiState.access` (`SettingsAccess`: microphone, battery unrestricted); `PrestartUiState.batteryRestricted`. Both checked on each resume.

## Ports and use cases

None new. `PreferencesStore` stores the flag; a failed write shows onboarding again at the next launch.

## Brand differences

None in behaviour; the battery text names the brand's app; colours from the brand's palette.

## Edge cases

- A link that arrives during onboarding opens once it is finished.
- Permissions changed in the system's settings show on return (onboarding, Settings, prestart).
- Pages scroll on screens too short for them.

## Differences from iOS

- No Health page until Health Connect (F13).
- The Notifications and Battery pages are Android's, with new text.

## Not yet

- On a device: the fallback where the battery list is missing; Android 12 and older (no Notifications page).

## Tasks completed

- F12-T1 — Onboarding flow (2026-12-04)
- F12-T2 — Notifications and battery guidance (2026-12-04)
