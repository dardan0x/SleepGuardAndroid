---
date: 2026-12-07
feature: F17
branch: feature/f17/t4-debug-config
title: Debug Config screen (debug builds)
---

### Completed
- F17-T4: debug builds have Settings → Debug Config (iOS's `DebugConfigView`), which overrides flags, tabs, Learn and the update gate locally. F17 done.

### Technical Details
- `ConfigOverrides.applyTo(config)` in the domain; port `ConfigOverrideStore` (observe, atomic update), fake and contract.
- `DataStoreConfigOverrideStore`: flags, tabs and Learn in `config-overrides.preferences_pb`; the update gate in memory, so a mocked required update ends with the process (iOS).
- `AppGraph.config` = remote values held through a night, then the overrides (they apply during a night, as on iOS).
- `:feature:debugconfig` is `debugImplementation`; `app/src/debug/DebugConfig.kt` wires the screen, the release version shows nothing; `Infrastructure` gets the store only when `BuildConfig.DEBUG`, so R8 drops it from release.
- `check…ReleaseHasNoDebugConfig` reads each release build's R8 mapping and fails on a Debug Config class (unit tests run only for debug builds, so no release unit test could check this).

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/config/ConfigOverrides.kt`, `port/ConfigOverrideStore.kt` | Overrides and their port; `ConfigOverridesTest` |
| `core/testing/…/FakeConfigOverrideStore.kt`, `ConfigOverrideStoreContract.kt` | Fake and contract |
| `adapter/persistence/…/datastore/DataStoreConfigOverrideStore.kt`, `ConfigOverridesCodec.kt`, `PersistenceAdapters.kt` | The store; its test |
| `feature/debugconfig/` (new), `settings.gradle.kts` | The screen, ViewModel and tests |
| `feature/settings/…/SettingsRoute.kt`, `SettingsScreen.kt`, strings, test | Debug Config row when given |
| `app/build.gradle.kts` | Debug-only module; the release mapping check |
| `app/…/AppGraph.kt`, `Infrastructure.kt`, `navigation/Keys.kt`, `AppNavDisplay.kt` | Overrides in the config; the sheet entry |
| `app/src/debug/…/DebugConfig.kt`, `app/src/release/…/DebugConfig.kt` | Wiring per build type |
| `app/src/test/…/TestApplication.kt`, `app/src/testDebug/…/DebugConfigActivityTest.kt` | Fake store; Activity tests |
| `docs/trackers/f17-remote-config.md`, `docs/FeatureTracker.md`, `docs/Roadmap.md`, `docs/features/f17-remote-config.md` | T4 and F17 done |

### Architecture Decisions
- **Overrides as a domain value and a port**, so the ViewModel imports the domain only; the store in the persistence adapter like every other store.
- **Debug-only by build type**, SampleNights' pattern; no ADR (no boundary or rule changed).
- **Checked on the shipped build** (R8 mapping), the only place a release build can be checked here.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every variant; 902 tests, 0 failures. Fixed on the way: detekt (a release function returning a constant, a long line), Lint (a `Modifier` default), the check's first match also caught method signatures (now class entries only). The check was seen to fail on a class that ships.
- Emulator (SleepGuard debug): T3's recommended prompt and required screen, seen for the first time; overrides kept across a restart, the mocked gate not; Reset All emptied the store. A disabled Reset All kept its red colour: fixed afterwards, checked by the screen test only.

### Suggested Branch
`feature/f17/t4-debug-config`

### Suggested Commit
`F17-T4 — Debug Config screen (debug builds)`

### Next Session
- Owner merges `feature/f17-remote-config` into `main`; then the next feature.

### Open Questions
- Android condition for `minimum_version` and `recommended_version` in the console.
- The other five iOS flags; `sleep_score_config`; onboarding's privacy wording; Lite's Firebase app.
