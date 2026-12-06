---
date: 2026-12-07
feature: F17
branch: feature/f17/t1-remote-config
title: Remote config and the Learn tab
---

### Completed
- F17 planned with the owner: Firebase Remote Config with iOS's project and keys, all four parameter groups, flags gating what iOS gates today, a debug Config screen; four tasks.
- F17-T1: remote config in the domain, an adapter over Firebase with iOS's decoding, the tab bar and the Learn page driven by it, refreshed whenever the app comes to the front.

### Technical Details
- `AppConfig` (flags, tabs, Learn, update gate) and `visibleTabs`, ported from iOS's `AppConfig` with its `LearnTabOrderTests`; `FeatureFlag` uses iOS's keys.
- `AppConfigSource` port: a cold `Flow<AppConfig>` and a `refresh()` that never throws; `FakeAppConfigSource` and `AppConfigSourceContract`.
- `:adapter:remoteconfig`: `decodeAppConfig` (strict flags, tab aliases `results`/`media`, `feature_learn` as an object or a boolean, unreadable values fall back field by field); `FirebaseAppConfigSource` reads only values whose source is remote; `BuiltInAppConfigSource` when the brand has no `google-services.json`.
- `:app`: Google Services plugin with `missingGoogleServicesStrategy = WARN`; `Infrastructure.config` (fetch interval 0 in debug, 1 h in release); `MainActivity` waits for the first config like the onboarding flag, applies `Tab.shown(config)` and refreshes in `onStart`; `AppNavigator` takes the shown tabs (start tab = first shown, a hidden selected tab falls back, links to hidden tabs are dropped).
- SleepGuard's `google-services.json` (project `sleepguard-a7ca0`, iOS's). Lite stays without Firebase for now (owner's choice).

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/.../config/*`, `port/AppConfigSource.kt` | Config model, rules and port; tests |
| `core/testing/.../FakeAppConfigSource.kt`, `AppConfigSourceContract.kt` | Fake and contract; fake test |
| `adapter/remoteconfig/` | New module: decoding, Firebase and built-in sources, factory; tests |
| `gradle/libs.versions.toml`, `settings.gradle.kts`, `build.gradle.kts` | Firebase BoM 35.2.0, Google Services 4.6.0, coroutines Play Services, serialization JSON; the module |
| `app/build.gradle.kts` | Google Services plugin (warn when missing), adapter dependency |
| `app/src/sleepguard/google-services.json` | SleepGuard's Firebase app |
| `app/.../BrandConfiguration.kt`, `Brand.kt` × 2 | `learnUrl` → `learn: LearnTab?` |
| `app/.../Infrastructure.kt`, `MainActivity.kt` | Config source, waiting for it, refresh on start; tab scaffold split out |
| `app/.../navigation/Tab.kt`, `AppNavigator.kt`, `AppRoute.kt`, `AppTabBar.kt`, `AppNavDisplay.kt` | Tabs from config |
| `feature/learn/.../LearnScreen.kt` | KDoc |
| `app/src/test/...` | `AppNavigatorTest` cases, `RemoteConfigActivityTest`, `AppManifestTest` (replaces the no-`INTERNET` test), fakes wiring |
| `AGENTS.md`, `CLAUDE.md`, `docs/Roadmap.md` | Privacy rule, stack, out-of-scope line |
| `docs/trackers/f17-remote-config.md`, `docs/FeatureTracker.md` | T1 done, T2 started |

### Architecture Decisions
- **Firebase Remote Config, the app's first network use** (ADR 0017, local): one console steers both apps; costs are Firebase's installation ID, a data safety declaration and a larger APK.
- **Tabs moved into T1**: iOS places Learn and the tabs with one rule, so they ship together.
- **Deviation from iOS**: an unreadable `feature_learn` keeps the brand's Learn tab instead of removing it.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew help assemble check`, every brand variant; 834 tests, 0 failures. Two detekt failures on the way (`LongMethod` in `onCreate`, `ReturnCount` in decoding) fixed in the code, no rule changed.
- After adding SleepGuard's `google-services.json`: SleepGuard's app tests (44) and Lint re-run green; the full `check` was not re-run with the file.
- Emulator (API 36): both brands launch; SleepGuard fetched the project's values (Learn last, its page `https://google.com`). The first fetch after install failed once and succeeded on the next launch.

### Suggested Branch
`feature/f17/t1-remote-config`

### Suggested Commit
`F17-T1 — Remote config and the Learn tab`

### Next Session
- F17-T2: gate `sleepBriefing` and `notifications` as iOS does, and hold remote values from a night's start to its end.

### Open Questions
- Onboarding's "No uploads. No weird cloud stuff." with a Firebase fetch: reword or keep (iOS shows the same).
- `sleep_score_config` in the Firebase project: read it on Android, or keep the ported constants?
- Lite's Firebase registration: deferred by the owner.
