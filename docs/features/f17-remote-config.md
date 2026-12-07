# F17 — Remote config

Firebase Remote Config, with iOS's project (`sleepguard-a7ca0`), keys and decoding: the Learn tab, the tabs, feature flags and the update gate can change without a release. Every value has a built-in default, so the app works offline, before the first fetch, and in a brand without a Firebase file. Values are fetched at launch and whenever the app comes to the front, and held through a night. Debug builds have a Debug Config screen that overrides them locally. The first feature to use the network (ADR 0017): it fetches config and sends Firebase's installation ID, nothing else.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/config/AppConfig.kt`, `AppConfigValues.kt`, `FeatureFlag.kt` | The config: flags, tabs (iOS's ordering rule), Learn, update gate; `UpdateGate.status` with iOS's version comparison |
| `core/domain/…/config/HeldConfig.kt` | `heldWhile`: values frozen while a night runs (iOS's `holdRemoteUpdates`) |
| `core/domain/…/config/ConfigOverrides.kt` | Debug Config's local values, laid over the remote ones |
| `core/domain/…/port/AppConfigSource.kt`, `ConfigOverrideStore.kt` | Ports; fakes and contracts in `:core:testing` |
| `adapter/remoteconfig/` | Firebase source, built-in source when the brand has no Firebase file, iOS's decoding rules |
| `adapter/persistence/…/datastore/DataStoreConfigOverrideStore.kt`, `ConfigOverridesCodec.kt` | The overrides: flags, tabs and Learn kept; the update gate for the process only |
| `adapter/persistence/…/datastore/PreferencesCodec.kt` | `lastSoftUpdatePromptVersion`, under iOS's key |
| `feature/update/` | The required update screen and the recommended prompt (iOS's `UpdateGateView`) |
| `feature/debugconfig/` | Debug Config (iOS's `DebugConfigView`); linked only into debug builds |
| `feature/briefing/`, `feature/settings/`, `feature/onboarding` wiring | `sleepBriefing` hides the briefing and its switch; `notifications` drops onboarding's page; Settings' Debug Config row |
| `app/…/AppGraph.kt` | `config`: remote values, held through a night, then the overrides |
| `app/…/MainActivity.kt`, `UpdateGate.kt`, `navigation/` | Tabs and Learn from config, refreshed at every return to the front; the gate over everything but a night |
| `app/…/platform/StorePage.kt` | Update Now: the Play Store page, or its web page |
| `app/src/debug/…/DebugConfig.kt`, `app/src/release/…/DebugConfig.kt` | Debug Config's wiring; nothing in release |
| `app/src/sleepguard/google-services.json` | SleepGuard's Firebase app |
| `app/build.gradle.kts` | `check…ReleaseHasNoDebugConfig`: fails if R8's mapping for a release build names Debug Config |

## Tests

- Domain: iOS's tab ordering (ported with its cases), the hold, the version comparison (written here: iOS has none), overrides.
- iOS's decoding cases; the built-in source and the fake against the source contract; the DataStore override store against its contract, with restart and bad-data cases.
- ViewModels and screens: update gate, Debug Config, the briefing and Settings with flags off.
- Activity (Robolectric): tabs and Learn from config, refresh on return, a required gate (store, Back leaves), a put-off prompt, no gate over a night; in debug, Debug Config hides a tab and mocks a required update.
- Manifest: the permissions, `INTERNET` included.

## Brand differences

- SleepGuard has a Firebase app; Lite has none for now (owner's choice) and runs on its built-in values. Registering it later is one Android app in the same project and its file in `app/src/lite/`; no code change.

## Differences from iOS

- Two flags act (`sleepBriefing`, `notifications`); iOS also gates five more. The rest are read and change nothing yet (owner).
- Back on the update gate: Not Now on a recommended update, leaves the app on a required one (iOS has no Back).
- Debug Config has no Diagnostics section (no Crashlytics on Android).

## Not yet

- Owner: give `minimum_version` and `recommended_version` an Android condition in the console; Android is at `0.1.0`, so a minimum raised for iOS would block it.
- Owner decisions: the other five flags; `sleep_score_config` (Android uses the ported constants); onboarding's privacy wording; Lite's Firebase app.
- The hold's wiring to a real night isn't tested end to end (needs a night started in a test).

## Tasks completed

- F17-T1 — Remote config and the Learn tab (2026-12-07)
- F17-T2 — Feature flags, held through a night (2026-12-07)
- F17-T3 — Update gate (2026-12-07)
- F17-T4 — Debug Config screen (debug builds) (2026-12-07)
