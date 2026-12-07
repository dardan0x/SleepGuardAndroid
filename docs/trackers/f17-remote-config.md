# F17 — Remote config

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-06 |
| **Completed** | 2026-12-07 |
| **Feature Doc** | [f17-remote-config.md](../features/f17-remote-config.md) |

## Summary

Firebase Remote Config, with iOS's keys and schema (`feature_flags`, `tabs`, `feature_learn`, `minimum_version`, `recommended_version`), in both brands, each with its own Firebase app. Values resolve as on iOS: a debug override (debug builds only), else the last good fetch, else the brand's built-in default. The app works offline and before the first fetch. The first feature that needs the network: an ADR covers `INTERNET`, Firebase's installation ID, and the reversal of "static per-brand configuration" and "Firebase out of scope".

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F17-T1 | Remote config and the Learn tab | Data + UI | Done | F16 | :core:domain, :core:testing, :adapter:remoteconfig, :app, :feature:learn | 2026-12-06 | 2026-12-07 |
| F17-T2 | Feature flags, held through a night | UI | Done | F17-T1 | :core:domain, :app, :feature:briefing, :feature:settings | 2026-12-07 | 2026-12-07 |
| F17-T3 | Update gate | UI | Done | F17-T1 | :core:domain, :adapter:persistence, :feature:update, :app | 2026-12-07 | 2026-12-07 |
| F17-T4 | Debug Config screen (debug builds) | UI | Done | F17-T1 | :core:domain, :core:testing, :adapter:persistence, :feature:debugconfig, :feature:settings, :app | 2026-12-07 | 2026-12-07 |

## Task Details

### F17-T1 — Remote config and the Learn tab

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md`, `brands.md`, `security-and-privacy.md` |
| Status | Done |
| Started | 2026-12-06 |
| Completed | 2026-12-07 |

**Acceptance Criteria:**
- [x] ADR: `INTERNET`, Firebase (installation ID, what is sent), remote config over static per-brand values; roadmap's out-of-scope line and CLAUDE.md's "Nothing leaves the device" updated
- [x] A remote config port in the domain (iOS's values: flags, tabs, Learn, update gate), its fake and a contract
- [x] `:adapter:remoteconfig` behind it: Firebase Remote Config, fetched at launch and when the app comes to the front (1 h in release, every time in debug), last good fetch kept, built-in defaults
- [x] iOS's decoding rules ported with their cases: unknown keys ignored, missing keys default, `feature_learn` as an object or a plain boolean, bad JSON falls back
- [x] The Learn tab follows `feature_learn` (visibility, URL, order); the brand's value is the default
- [x] `tabs` hides and orders tabs; a set that hides every tab falls back to all, in their order (iOS); moved here from T2, as iOS places Learn and the tabs in one rule (`visibleTabsInOrder`)
- [x] Both brands; works offline and with no Firebase file (each brand's `google-services.json` comes later from the owner)
- [x] Every brand variant assembles; `./gradlew check` green; emulator checked

**Prompt Used:**
"I want to add remote config for android aswell" → F17 planned with the owner (Firebase as iOS, both brands, all four parameter groups); "ok continue with f17 now, i merged f16" → built and verified; owner added SleepGuard's `google-services.json` ("i will handle only sleepguard for now"); owner: "go on" (2026-12-07).

**Notes:**
- Scope: `tabs` moved here from T2, as iOS orders Learn and the tabs in one rule; T2 became flags held through a night.
- `google-services.json` for SleepGuard is committed (Firebase's ids and an API key that isn't secret; it ships in the APK anyway).
- The first fetch after a fresh install failed once on the emulator and succeeded on the next launch; a failed fetch keeps the values in effect.
- The project also has `sleep_score_config`, which Android doesn't read (its score uses the ported constants); a separate decision if wanted.
- Firebase is set up for SleepGuard only, by the owner's choice (2026-12-06): `app/src/sleepguard/google-services.json`, project `sleepguard-a7ca0` (iOS's). On the emulator it fetched the project's values (Learn moved last, `feature_learn`'s page). Lite isn't registered in Firebase for now: it has no file, the plugin warns at build time, and it runs on its built-in values. Registering Lite later is one Android app (`com.dardan.sleepguard.lite`) in the same project and its file in `app/src/lite/`; no code change.
- A link to a tab remote config hides does nothing. A bad `feature_learn` keeps the brand's value (iOS: no Learn tab).


### F17-T2 — Feature flags, held through a night

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `concurrency.md` |
| Status | Done |
| Started | 2026-12-07 |
| Completed | 2026-12-07 |

**Acceptance Criteria:**
- [x] `sleepBriefing` off: no morning briefing, and no briefing switch in Settings (iOS's `BriefingController` and Settings)
- [x] `notifications` off: onboarding has no Notifications page; the prestart still asks before a night, which needs the recording notification (owner, 2026-12-07)
- [x] Every other flag is read and changes nothing yet (owner, 2026-12-07: only these two, although iOS also gates `soothingMelody`, `sleepTalkingDetection`, `pdfReport`, `enhancedSleepTracking`, `healthSync` and `watchApp`)
- [x] Remote values are held from a night's start to its end (iOS's `holdRemoteUpdates`): a flag never changes partway through
- [x] Every brand variant assembles; `./gradlew check` green; emulator checked

**Prompt Used:**
"continue" → scope asked (iOS gates seven flags, the plan named two): owner chose the two, and `notifications` hides onboarding's Notifications page; built and verified; owner: "go on for t2" (2026-12-07).

**Notes:** The hold is `heldWhile` in the domain (tested on flows); `AppGraph.config` applies it with the recorder's state, a one-line wiring not tested end to end (that needs a night started in a test). Flags off were tested in unit and Compose tests; on the emulator the project's flags are all on, so only "nothing changes" was seen.

### F17-T3 — Update gate

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `android-platform-integration.md` |
| Status | Done |
| Started | 2026-12-07 |
| Completed | 2026-12-07 |

**Acceptance Criteria:**
- [x] iOS's version comparison ported, with tests written for it (it lives in iOS's `UpdateGateView`, not SleepCore, and iOS has none)
- [x] Below `minimum_version`: a blocking update screen; below `recommended_version`: a dismissible prompt, once per recommended version (iOS's key, `lastSoftUpdatePromptVersion`)
- [x] Never over a night under way
- [x] Every brand variant assembles; `./gradlew check` green; emulator checked (the project's thresholds are 0.0.0, so no gate shows; the gate itself is seen only in Robolectric tests until F17-T4's debug screen can set one)

**Prompt Used:**
"go on for t2" then "continue" → built and verified; owner: "go on" (2026-12-07).

**Notes:**
- New module `:feature:update` (iOS's `UpdateGateView`, its strings from SleepStrings); Update Now opens the Play Store page, or its web page without the Play Store.
- Back: Not Now on a recommended update; leaves the app on a required one (iOS has no Back).
- Android's version is `0.1.0`: a `minimum_version` set for iOS would block it; give the two keys an Android condition in the console (told to the owner in F17-T1).

### F17-T4 — Debug Config screen

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `brands.md`, `security-and-privacy.md` |
| Status | Done |
| Started | 2026-12-07 |
| Completed | 2026-12-07 |

**Acceptance Criteria:**
- [x] Debug builds only: Settings → Debug Config flips flags, tabs and Learn locally; overrides kept until "Reset All Overrides", ahead of remote values
- [x] iOS's update gate mocks (soft and hard, 99.0.0) and Clear; kept only for the process, as on iOS
- [x] Release builds don't contain it (checked): `check` fails if R8's mapping for a release build names `:feature:debugconfig` or the override store
- [x] Every brand variant assembles; `./gradlew check` green; emulator checked

**Prompt Used:**
"continue" → built and verified; owner: "go on" (2026-12-07).

**Notes:**
- Domain `ConfigOverrides` (applied over remote values) and port `ConfigOverrideStore`, with fake and contract; `DataStoreConfigOverrideStore` in `:adapter:persistence` (`config-overrides.preferences_pb`; the update gate in memory).
- `AppGraph.config` applies overrides after the night hold, so they apply during a night, as on iOS.
- `:feature:debugconfig` is `debugImplementation`; `app/src/debug/DebugConfig.kt` wires it, `app/src/release/DebugConfig.kt` shows nothing (SampleNights' pattern). Settings shows the row only when the app has an override store.
- Unit tests run only for debug builds (AGP 9 default), hence the mapping check rather than a release unit test; it was seen to fail with a class that does ship.
- Text not localized, as on iOS's panel (`translatable="false"`). iOS's Diagnostics (Crashlytics test crash) left out: Android has no Crashlytics.
- Emulator (SleepGuard debug): the sheet over Settings; Mock Soft Update showed T3's prompt and Not Now hid it; Mock Hard Update showed the required screen; after a restart the gate was gone and a flag override still held; Reset All emptied the store. Seen after the emulator run and fixed: a disabled Reset All kept its red colour (now the button's colour); checked by the screen test's semantics, not seen again on the emulator.

## Notes
- Owner (2026-12-06): Firebase as iOS (same project and keys); all four parameter groups; both brands; flags gate what iOS gates today; a debug screen; build before the `google-services.json` files exist.
- iOS references: `SleepGuard/RemoteConfig/RemoteConfigLoader.swift`, `Packages/Config/Sources/AppConfig.swift`, `docs/remote-config-schema.md`.
