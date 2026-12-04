# F13 — Health Connect

Health Connect in the brands that have it (SleepGuard; not Lite), as Apple Health on iOS. Each saved night is written out as a sleep session titled with the app's name, with its snoring in the notes. When a night opens, a wearable's sleep stages are read in, saved with the night and rescored, and shown on a sleep-stages card. Two switches in Settings, as on iOS: Sync to Health Connect (write nights) and Enhanced Sleep Tracking (read stages). Onboarding has a Health page. Client `androidx.health.connect:connect-client` 1.1.0 (stable).

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/port/HealthStore.kt` | The port: available, may write, write a night, read other apps' stages |
| `core/domain/…/usecase/CommitNightUseCase.kt` | Writes a saved night after the save and the checkpoint clear; a failure there is `SAVED_NOT_IN_HEALTH` |
| `core/domain/…/usecase/AddHealthStagesUseCase.kt` | Adds a wearable's stages to a night without any, saved rescored |
| `core/domain/…/rules/SleepStageBreakdown.kt` | SleepCore's breakdown: time, share and status per stage, the penalty |
| `core/domain/…/settings/SleepPreferences.kt`, `adapter/persistence/…/PreferencesCodec.kt` | `syncToHealth`, `enhancedSleepTracking` under iOS's keys |
| `core/testing/…/FakeHealthStore.kt` | The fake |
| `adapter/health/` | `HealthAdapters` (the module's public surface), `HealthConnectStore`, `SleepSessions` (night to session), `HealthStages` (stages to the night's), `SleepAccess` (permissions and the request contract) |
| `feature/onboarding/` | The Health page |
| `feature/settings/` | The two switches, the request, the "unavailable" alert |
| `feature/nightdetail/…/SleepStages*.kt`, `StageStyle.kt` | The stages card and its sheet, and what they show |
| `core/designsystem/…/Palette.kt` | Stage colours |
| `app/…/BrandConfiguration.kt`, `app/src/<brand>/…/Brand.kt` | `HealthCapability` (store and request), or `null` |
| `app/src/sleepguard/` | Health Connect's privacy screen (`HealthPrivacyActivity`, an alias for Android 14+) and the manifest entries |

## Routes

| Intent | Navigation |
|--------|-----------|
| Connect (onboarding's Health page) | Health Connect's permission screen; back to onboarding, which moves on |
| A Health switch turned on in Settings | Health Connect's permission screen, when access isn't given yet |
| Privacy policy link in Health Connect | The app's privacy screen |
| Info button on the stages card | The stages sheet, over the night detail |

## State

- `OnboardingUiState`: the Health page's permission state; granting turns both switches on.
- `SettingsUiState.hasHealth`, `askingHealth` (the switch waiting for Health Connect's answer), `SettingsAlert.HealthUnavailable`.
- `NightDetailUiState.Loaded.stages` (`SleepStagesCard`, or `null` without stages). The card's collapse and the sheet are visual state in the screen.

## Ports and use cases

- `HealthStore` (stateless towards the app: no contract; the mappings are unit-tested and the store was checked on the emulator).
- `CommitNightUseCase` gains preferences and the health store; `AddHealthStagesUseCase` is new.

## Brand differences

- SleepGuard links `:adapter:health`; Lite doesn't (checked by a Lite-only test), and has no Health page, switches, stages card, permissions or privacy screen.

## Edge cases

- Access taken back in the system's settings: nothing is written or read; the night is still saved.
- Health Connect missing or out of date: onboarding moves on; Settings says it's unavailable.
- A wearable's session that starts before the recording: the query starts a day early and the stages are cut to the night.
- A night opened before the wearable's data arrived asks again the next time it opens.

## Differences from iOS

- No launch-time sync of the switches with Health Connect's access (iOS's "explicitly set" flags).
- Awake in bed counts as awake; stages are cut to the night.
- No stages card on the Statistics tab yet.

## Not yet

- Android 11–13 (Health Connect as an app); a phone without Health Connect on a device; a real wearable and a real recorded night.
- An install prompt for Health Connect on Android 11–13.

## Tasks completed

- F13-T1 — Nights out to Health Connect (2026-12-04)
- F13-T2 — Sleep stages in, and the stages card (2026-12-04)
