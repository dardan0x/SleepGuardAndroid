# F11 — Settings and storage limits

A Settings tab in both brands, as on iOS, for the settings that already have a feature: detection sensitivity, sleep-talk detection, the storage limits (by size and by age), the microphone's permission, Delete All Recordings and the app's version. The preferences are stored with DataStore under iOS's keys; the recorder reads them when a night starts. A storage sweep (SleepCore's `StoragePlan`/`StorageSweep`) keeps the clips within the limits: the oldest nights lose their audio, the nights stay.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/settings/SleepPreferences.kt` | SleepCore's `SleepPreferences` (fields with a feature) and `StorageLimits` |
| `core/domain/…/port/PreferencesStore.kt` | `observe()`, `update(transform)` |
| `core/domain/…/storage/StoragePlan.kt`, `NightFiles.kt` | SleepCore's `StoragePlan`, `NightFiles`, `RawRecording`, `StorageSweep`, with their tests |
| `core/domain/…/usecase/SweepStorageUseCase.kt` | One sweep: clear the chosen nights' clip names, then remove their files and leftovers |
| `core/domain/…/storage/StorageSweeper.kt` | When to sweep, for the process's life |
| `core/domain/…/recording/NightRecorder.kt` | Detects with the settings stored when a night starts |
| `core/testing/` | `FakePreferencesStore`, `PreferencesStoreContract`, `ClipFileStoreContract`; the clip and night fakes gain the new functions |
| `adapter/persistence/…/datastore/` | `DataStorePreferencesStore` and `PreferencesCodec` (DataStore 1.3.0) |
| `adapter/persistence/…/files/FileClipStore.kt`, `room/` | Folder listing; `nightFiles()` and `clearClips()` queries |
| `feature/recording/…/PrestartViewModel.kt` | Offers the last delay chosen and stores each choice |
| `feature/settings/` | `SettingsViewModel`, `SettingsUiState`, `SettingsRoute`, `SettingsScreen`, rows, alerts, strings |
| `app/…` | `Tab.SETTINGS`, `SettingsKey`, the entry; `AppGraph` wiring; `SleepGuardApplication` starts the sweeper |
| `config/detekt/detekt.yml` | `AppGraph.kt` exempt from `TooManyFunctions` (ADR 0014) |

## Routes

| Intent | Navigation |
|--------|-----------|
| Settings tab | `SettingsKey`, a tab with its own back stack; Back from its root goes to the start tab |
| Microphone "Not Allowed" | The app's system settings (outside the app) |

## State

- `SettingsViewModel`: `Loading`, `Loaded(preferences)`; `microphoneAllowed` (checked on each resume); alerts as state: confirm Delete All, confirm a stricter size or day limit (lowered, or turned on), delete failed, save failed. `onAlertConfirmed()` acts on the alert that is due.
- Each change is written at once; the screen shows what the store holds.

## Ports and use cases

- `PreferencesStore` (new): invalid or unreadable values read as the defaults; `update` throws `IOException`.
- `ClipFileStore.files()`: names and sizes. `NightRepository.nightFiles()`, `clearClips(ids)`.
- `SweepStorageUseCase`: does nothing unless the recorder is idle once the folder is listed; a checkpointed night counts as referenced. A failure leaves stray files, never a night naming a missing clip.
- Delete All reuses `DeleteNightsUseCase` with every night's id.

## Brand differences

None in behaviour; both brands have the tab. Colours come from the brand's palette.

## Edge cases

- A night under way is never swept; the sweep runs when it ends.
- A failed sweep is retried at the next trigger or launch.
- A failed save keeps the old value and shows an alert.

## Differences from iOS

- Sleep talking defaults to off (SleepCore's default; Android had it on before F11).
- The sweep also runs on any limit change and when a night ends; lowering the day limit, or turning either limit on, asks too (iOS asks only for a lower size limit).
- Not here yet: Health, briefing, profile, Snore Interrupter, notifications, appearance (later features).

## Not yet

- Sensitivity's effect on snoring by sound (no snore recording).
- On a device: the sweep after a recorded night is saved, and deferral while recording (unit-tested).

## Tasks completed

- F11-T1 — Preferences and the Settings tab (2026-12-04)
- F11-T2 — Storage sweep (2026-12-04)
- F11-T3 — Follow-ups: limit-on confirmation, stable Activity test, remembered delay (2026-12-04)
