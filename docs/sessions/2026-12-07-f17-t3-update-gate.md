---
date: 2026-12-07
feature: F17
branch: feature/f17/t3-update-gate
title: Update gate
---

### Completed
- F17-T3: below `minimum_version` a screen blocks the app until it is updated; below `recommended_version` a prompt can be put off, once per version. Never over a night under way.

### Technical Details
- `UpdateGate.status(version)` in the domain returns `CURRENT`, `RECOMMENDED` or `REQUIRED`; `isLower` is iOS's `isVersionLower` (from `UpdateGateView`): parts compared as numbers, a missing or non-numeric part counts as 0.
- `SleepPreferences.lastSoftUpdatePromptVersion`, stored under iOS's key.
- `:feature:update`: `UpdateGateViewModel(config, preferences, version)` maps to `Hidden`, `Recommended(version)` or `Required`; `UpdateGateRoute` and a stateless `UpdateGateScreen` with iOS's text.
- `:app`: `UpdateGate(graph)` over onboarding and the tabs while the recorder is idle; `Activity.openStorePage()` tries `market://`, then the Play Store's web page.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/.../config/AppConfigValues.kt` | `UpdateGate.status`, `UpdateStatus`, `isLower`; `UpdateGateTest` |
| `core/domain/.../settings/SleepPreferences.kt`, `adapter/persistence/.../PreferencesCodec.kt` | `lastSoftUpdatePromptVersion`; store test |
| `feature/update/` (new), `settings.gradle.kts`, `app/build.gradle.kts` | The gate's screen, ViewModel and tests |
| `app/.../UpdateGate.kt`, `platform/StorePage.kt` (new) | The gate in the Activity; the store page; `StorePageTest` |
| `app/.../AppGraph.kt`, `MainActivity.kt` | `updateGateViewModel()`; gate shown when idle |
| `app/.../platform/LearnPage.kt` | Out-of-date KDoc fixed |
| `app/src/test/.../RemoteConfigActivityTest.kt`, `AppGraphTest.kt` | Required, put off, and held over a night |
| `docs/trackers/f17-remote-config.md`, `docs/FeatureTracker.md` | T3 done, T4 started |

### Architecture Decisions
- **A feature module of its own** (`:feature:update`): the gate sits above every tab, so it belongs to none of them.
- **Back**: Not Now on a recommended update, leaves the app on a required one; iOS has no Back.
- **Tests for the comparison** were written here: iOS's lives in a view and has none.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every variant; 867 tests, 0 failures. Fixed on the way: `BackHandler` needed activity-compose; deprecated Robolectric `addResolveInfoForIntent` replaced.
- Emulator: SleepGuard launches with no gate (the project's thresholds are 0.0.0). The gate itself is seen only in Robolectric tests.

### Suggested Branch
`feature/f17/t3-update-gate`

### Suggested Commit
`F17-T3 — Update gate`

### Next Session
- F17-T4: debug Config screen (debug builds only); use it to see the gate on the emulator.

### Open Questions
- Android is `0.1.0`: give `minimum_version` and `recommended_version` an Android condition in the Firebase console before raising them for iOS.
- From earlier tasks: the five other iOS flags, onboarding's privacy wording, `sleep_score_config`, Lite's Firebase app.
