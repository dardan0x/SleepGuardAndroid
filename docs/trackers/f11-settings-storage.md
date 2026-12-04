# F11 — Settings and storage limits

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-04 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

A Settings tab, as on iOS, for the settings that already have a feature: detection sensitivity, sleep-talk detection, the storage limits (by size and by age), the microphone's permission, deleting all data, and the app's version. The preferences are stored with DataStore and read by the recorder. The storage sweep (SleepCore's `StoragePlan`/`StorageSweep`) removes old nights' audio (the nights themselves stay) at launch, after a night is saved, and when a limit changes. Both brands have the tab.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F11-T1 | Preferences and the Settings tab | Feature | In Progress | F10-T1 | :core:domain, :core:testing, :adapter:persistence, :feature:settings, :app | 2026-12-04 | — |
| F11-T2 | Storage sweep | Feature | Backlog | F11-T1 | :core:domain, :core:testing, :adapter:persistence, :feature:settings, :app | — | — |

## Task Details

### F11-T1 — Preferences and the Settings tab

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md` (ports), `data-layer.md` (DataStore), `presentation-layer.md`, `navigation.md` (tabs) |
| Status | In Progress |
| Started | 2026-12-04 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain`: SleepCore's `SleepPreferences`, limited to the fields that have a feature (sensitivity, sleep talking, the storage limits and their switches), and `StorageLimits` (options and defaults), ported with their tests. A `PreferencesStore` port (a cold `Flow` of the whole value; `update`). A fake and a contract in `:core:testing`
- [ ] `:adapter:persistence`: a Preferences DataStore implementation, `internal`, with the factory exposing it; the contract passes; unknown or invalid stored values fall back to the defaults (as `PreferencesDefaults` does)
- [ ] A `DeleteAllDataUseCase`: every night and every clip removed; the KDoc says what happens if it fails halfway
- [ ] `:feature:settings`: `SettingsViewModel` (state from the store, intents for each setting, the delete confirmation as state) tested with fakes; `SettingsScreen` with sections for recording, storage, permissions, data and about, with Compose tests
- [ ] `:app`: a Settings tab for both brands; the recording session takes the stored sensitivity and sleep-talk setting; `AppGraph` built for both brands with the new factory
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator, both brands: settings changed, kept after the app is killed, a night recorded with the new sensitivity; delete all data empties History

**Prompt Used:**
"continue" (F10 merged, pull request #11): plan F11. Owner: two tasks; delete all data in F11; both brands.

**Notes:**
- Ported from SleepGuardShared at `c20f796` (2026-11-30): `SleepCore/Settings/SleepPreferences.swift`, `SleepCore/Storage/StoragePlan.swift` (`StorageLimits`), `SleepSettings/PreferencesDefaults.swift` (stored keys' validity).
- **Not in F11:** Health sync (F13), briefing and profile (F15), Snore Interrupter (F14), the onboarding flag and notifications (F12), appearance (Android has only the dark palette), preserving raw audio (debug-only on iOS; no raw recording on Android yet).

### F11-T2 — Storage sweep

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md` (clips), `concurrency.md` (app scope) |
| Status | Backlog |
| Started | — |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain`: SleepCore's `StoragePlan` and `StorageSweep` (with `NightFiles`) ported with their tests; a use case that sweeps: reads the limits, the nights' clips and the clip folder, clears the chosen nights' clip names and then deletes their files and the leftovers (the night being recorded is never touched); the KDoc says how a failure leaves a consistent state
- [ ] The ports gain what the sweep needs (the clip folder's files and sizes; clearing a night's clip names), with fakes, contracts and adapter tests
- [ ] The sweep runs at launch, after a night is saved, and when a limit changes, on the app scope
- [ ] Settings: lowering a limit asks first, as on iOS
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator: with a low limit, the oldest nights lose their clips and keep their rows

**Notes:**
- Ported from SleepGuardShared at `c20f796`: `SleepCore/Storage/StoragePlan.swift`, `NightFiles.swift`, `Tests/SleepCoreTests/StorageSweepTests.swift`.
