# F11 — Settings and storage limits

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-04 |
| **Completed** | 2026-12-04 |
| **Feature Doc** | [f11-settings-storage.md](../features/f11-settings-storage.md) |

## Summary

A Settings tab, as on iOS, for the settings that already have a feature: detection sensitivity, sleep-talk detection, the storage limits (by size and by age), the microphone's permission, deleting all data, and the app's version. The preferences are stored with DataStore and read by the recorder. The storage sweep (SleepCore's `StoragePlan`/`StorageSweep`) removes old nights' audio (the nights themselves stay) at launch, after a night is saved, and when a limit changes. Both brands have the tab.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F11-T1 | Preferences and the Settings tab | Feature | Done | F10-T1 | :core:domain, :core:testing, :adapter:persistence, :feature:settings, :app | 2026-12-04 | 2026-12-04 |
| F11-T2 | Storage sweep | Feature | Done | F11-T1 | :core:domain, :core:testing, :adapter:persistence, :feature:settings, :app | 2026-12-04 | 2026-12-04 |
| F11-T3 | Follow-ups: limit-on confirmation, stable Activity test, remembered delay | Feature | Done | F11-T2 | :core:domain, :adapter:persistence, :feature:settings, :feature:recording, :app | 2026-12-04 | 2026-12-04 |

## Task Details

### F11-T1 — Preferences and the Settings tab

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md` (ports), `data-layer.md` (DataStore), `presentation-layer.md`, `navigation.md` (tabs) |
| Status | Done |
| Started | 2026-12-04 |
| Completed | 2026-12-04 |

**Acceptance Criteria:**
- [x] `:core:domain`: SleepCore's `SleepPreferences`, limited to the fields that have a feature (sensitivity, sleep talking, the storage limits and their switches), and `StorageLimits` (options and defaults), ported with their tests. A `PreferencesStore` port (a cold `Flow` of the whole value; `update`). A fake and a contract in `:core:testing`
- [x] `:adapter:persistence`: a Preferences DataStore implementation, `internal`, with the factory exposing it; the contract passes; unknown or invalid stored values fall back to the defaults (as `PreferencesDefaults` does)
- [x] Delete all: every night and every clip removed (changed while building: `DeleteNightsUseCase` with every night's id, see the notes; no new use case)
- [x] `:feature:settings`: `SettingsViewModel` (state from the store, intents for each setting, the delete confirmation as state) tested with fakes; `SettingsScreen` with sections for recording, storage, permissions, data and about, with Compose tests
- [x] `:app`: a Settings tab for both brands; the recording session takes the stored sensitivity and sleep-talk setting; `AppGraph` built for both brands with the new factory
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Emulator, both brands (partly: see the notes): settings changed, kept after the app is killed, a night recorded with the stored settings; delete all data empties History

**Prompt Used:**
"continue" (F10 merged, pull request #11): plan F11. Owner: two tasks; delete all data in F11; both brands. AppGraph over detekt's function count: "Exempt AppGraph + ADR". Approved with "go on".

**Notes:**
- Ported from SleepGuardShared at `c20f796` (2026-11-30): `SleepCore/Settings/SleepPreferences.swift`, `SleepCore/Storage/StoragePlan.swift` (`StorageLimits`), `SleepSettings/PreferencesDefaults.swift` (stored keys' validity).
- **Built (2026-12-04):** `SleepPreferences` (the fields with a feature) and `StorageLimits` in `core/domain/settings`; `PreferencesStore` port (`observe()`, `update(transform)`), `FakePreferencesStore`, `PreferencesStoreContract`. `DataStorePreferencesStore` (DataStore 1.3.0, iOS's keys and raw values; invalid values read as defaults; unreadable storage reads as defaults) exposed as `PersistenceAdapters.preferences`. `NightRecorder` takes the store and reads it when a night starts recording. `:feature:settings`: `SettingsViewModel`, sections Permissions (microphone, checked on resume; not allowed opens the app's system settings), Detection, Storage, Data (Delete All Recordings, confirmed), About (version). `Tab.SETTINGS` for both brands.
- **Deviations:** no `DeleteAllDataUseCase`: it would only forward every id to `DeleteNightsUseCase` (records first, then clips), a one-call use case `AGENTS.md` forbids; the ViewModel passes `DeleteNightsUseCase` every night's id. Settings are kept by Delete All, as on iOS. **Sleep talking now defaults to off** (SleepCore's default); before F11 the Android recorder had it on.
- **ADR 0014:** detekt's `TooManyFunctions` excludes `AppGraph.kt` (owner's decision): the twelfth factory, `settingsViewModel()`, crossed the limit of 11.
- **Manual checks (emulator, API 36, 2026-12-04):** SleepGuard: sensitivity High, sleep talking on, 250 MB, day limit off; force-stopped and relaunched: all kept. Microphone revoked: "Not Allowed", a tap opened the app's system settings; granted there, back: "Allowed". Delete All (12 sample nights): History empty. Two nights through the speech stand-in (`docs/emulator-audio.md`): sleep talking on → 2 sleep-talking events in the checkpoint; off → 0. Lite: Low, storage limit off, kept after a kill, Lite's colours. **Not checked:** sensitivity's effect on snoring by sound (no snore recording; covered by unit tests); a DataStore read failure (unit-tested only).
- **Follow-ups:** `MainActivityTest`'s night-link test failed once in a full `check` (passed alone and in later runs): it reads the real app's database on a background thread the test doesn't wait for; predates F11. The recording delay isn't stored (iOS remembers the last choice); not asked for.
- **Not in F11:** Health sync (F13), briefing and profile (F15), Snore Interrupter (F14), the onboarding flag and notifications (F12), appearance (Android has only the dark palette), preserving raw audio (debug-only on iOS; no raw recording on Android yet).

### F11-T2 — Storage sweep

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md` (clips), `concurrency.md` (app scope) |
| Status | Done |
| Started | 2026-12-04 |
| Completed | 2026-12-04 |

**Acceptance Criteria:**
- [x] `:core:domain`: SleepCore's `StoragePlan` and `StorageSweep` (with `NightFiles`) ported with their tests; a use case that sweeps: reads the limits, the nights' clips and the clip folder, clears the chosen nights' clip names and then deletes their files and the leftovers (the night being recorded is never touched); the KDoc says how a failure leaves a consistent state
- [x] The ports gain what the sweep needs (the clip folder's files and sizes; clearing a night's clip names), with fakes, contracts and adapter tests
- [x] The sweep runs at launch, after a night is saved, and when a limit changes, on the app scope
- [x] Settings: lowering a limit asks first, as on iOS
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Emulator: with a low limit, the oldest nights lose their clips and keep their rows

**Prompt Used:**
"go on" (F11-T1 approved): build F11-T2. Approved with "go on".

**Notes:**
- Ported from SleepGuardShared at `c20f796`: `SleepCore/Storage/StoragePlan.swift`, `NightFiles.swift`, `Tests/SleepCoreTests/StorageSweepTests.swift`.
- **Built (2026-12-04):** `StoragePlan`, `NightFiles`/`RawRecording`/`StorageSweep` in `core/domain/storage`, with SleepCore's `StoragePlanTests` (6) and `StorageSweepTests` (2) unchanged. `ClipFileStore.files()` (names and sizes); `NightRepository.nightFiles()` (one `LEFT JOIN` read) and `clearClips(ids)` (one `UPDATE`); `ClipFileStoreContract` (new: the store is now stateful) and two new `NightRepositoryContract` cases, passed by the fakes and the adapters. Room schema unchanged (queries only). `SweepStorageUseCase`: lists the folder, does nothing unless the recorder is idle, then clears the chosen nights' clip names and removes their files and the leftovers. `StorageSweeper.run()`, started by `SleepGuardApplication` on the app scope: sweeps at start and whenever the limits, the saved nights or the recorder's idleness change, one sweep at a time, deferred while a night is under way.
- **Deviations from iOS:** iOS sweeps at launch, after a save and after a confirmed lower size limit; Android also sweeps whenever a limit changes in any way, and when a night ends. So lowering the **day** limit asks too (iOS's text fits it; on iOS it waits for the next launch). Turning a limit on doesn't ask, as on iOS, but takes effect at once. `SettingsViewModel`'s two confirm intents became one, `onAlertConfirmed()` (acts on the alert that is due), to stay within detekt's function count. `RawRecording`'s names are ported although Android records no raw audio, so both platforms sweep the same files.
- **Manual check (emulator, API 36, SleepGuard, 2026-12-04):** 12 sample nights given one 20 MB clip each (240 MB) and a stray file. Launch: the stray file went, every clip stayed (limit 250 MB). Max Size → 100 MB: "Delete Old Audio?" shown, nothing removed before confirming; Delete: the 7 oldest nights' clips removed (files and names), the 5 newest (100 MB) kept, all 12 nights and their events kept. **Not checked on a device:** the sweep after a recorded night is saved, and deferral while recording (both unit-tested); Lite (same code, assembled and tested).

### F11-T3 — Follow-ups

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `testing-strategy.md` |
| Status | Done |
| Started | 2026-12-04 |
| Completed | 2026-12-04 |

**Acceptance Criteria:**
- [x] Settings: turning a storage limit on asks first (it deletes at once), with its own message; turning one off doesn't ask
- [x] `MainActivityTest` no longer depends on threads the test doesn't wait for
- [x] The last recording delay chosen is stored (iOS's `recordingDelayMinutes`) and offered first on the next night
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Emulator: turning the day limit on asks; the delay survives the app being killed

**Prompt Used:**
Owner, on F11's open questions: "1. Ask for storage before deleting, 2. Do whatever is needed 3. Yes 4. ok" (4: drop the old stash, done). Approved with "go on".

**Notes:**
- **Limit on:** the alerts became `ConfirmStorageLimit(megabytes, turningOn)` and `ConfirmDayLimit(days, turningOn)`; confirming stores the limit on with that value. The turning-on message is new text (iOS doesn't ask): "Turning on the limit will permanently delete old session audio files beyond it. Session summaries are kept."
- **MainActivityTest:** it ran the real app (Room and files on background threads Compose's idling doesn't track), so the night-not-found screen could be checked before the read finished. It now runs on `TestApplication`, the real app with every port a fake (`fakeInfrastructure()`, shared with `AppGraphTest`), via `@Config(application = …)`. `SleepGuardApplication` became `open` with a `protected open fun infrastructure()` for this. Three runs of both brands' app tests: 6/6 each.
- **Recording delay:** `SleepPreferences.recordingDelayMinutes` (default 0, must be an option); the codec reads an unknown value as off (`RecordingDelay.valid`, as `PreferencesDefaults`). `PrestartViewModel` takes the store: it offers the stored delay unless one was already picked, and stores each choice; a failed write leaves tonight's choice in place, not remembered.
- **Manual check (emulator, API 36, SleepGuard, 2026-12-04):** Settings, "Delete Old Audio" switched on: "Delete Old Audio?" with the turning-on message; Delete: Max Age shown. Prestart: 30m chosen, Cancel, app force-stopped, prestart reopened: 30m selected.

