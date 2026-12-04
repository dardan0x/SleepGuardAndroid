---
date: 2026-12-04
feature: F12
branch: feature/f12/t2-notifications-battery
title: Notifications and battery guidance
---

### Completed
- **F12-T2:** onboarding's Notifications (Android 13+) and Battery pages; battery guidance in Settings and the prestart, with no special permission; the prestart's Android-version branch moved to `:app`. F12 done.

### Technical Details
- `NightPermissions` (`:app`): `notification` (Android 13+), `night` (the prestart's), `onboarding` (page → permission). Features take them as values.
- `OnboardingRoute(viewModel, appName, permissions, onOpenBatterySettings, onFinished)`: checks each permission and `PowerManager.isIgnoringBatteryOptimizations` on resume; launches the request for the page that is requesting; `BackHandler` goes a page back.
- `OnboardingViewModel.onPermissionChecked` can take a grant back (battery), and leaves a request under way alone.
- Settings: `SettingsAccess(microphone, batteryUnrestricted)` through `onAccessChecked`; the permission rows in `SettingsPermissions.kt`.
- Prestart: `onBatteryChecked(unrestricted)`, `batteryRestricted` in the state, a tappable tip.
- `MainActivity.openBatterySettings()`: `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`, the app's settings on `ActivityNotFoundException`.

### Files Changed
| File | What Changed |
|------|--------------|
| `app/…/platform/NightPermissions.kt` + test | New |
| `app/…/MainActivity.kt`, `AppGraph.kt`, `navigation/AppNavDisplay.kt` + `MainActivityTest` | Pages, permissions, battery settings, onboarding composable |
| `feature/onboarding/**` | Two pages, route, ViewModel check, Back, tests |
| `feature/recording/…/Prestart*` + tests | Permissions as values, battery tip |
| `feature/settings/**` | Battery row, `SettingsAccess` |
| `docs/features/f12-onboarding.md`, `Roadmap.md`, trackers | F12 done |

### Architecture Decisions
- **Guidance, not `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`** (owner's choice; Play restricts it).
- **Permission names are values from `:app`**, so no feature branches on the SDK.
- No ADR: no boundary or rule changed.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every brand variant. Tests: domain 263, testing 20, persistence 41, audio 19, onboarding 17, settings 22, recording 26, history 14, night detail 23, statistics 18, app 23 per brand, build-logic 15.
- Emulator (API 36, sleepguard): Notifications asked and moved on; Battery opened the system list; unrestricted (via `dumpsys deviceidle`) showed on the page and in Settings; restricted again showed "Optimized" and the prestart tip.
- Not verified: lite on the emulator for this task; the fallback without the battery list; Android 12 and older.

### Suggested Branch
`feature/f12/t2-notifications-battery`

### Suggested Commit
`F12-T2 — Notifications and battery guidance`

### Next Session
- Owner merges F12's pull request; then plan F13.

### Open Questions
- The new Android pages' text (no iOS source) is open to the owner's wording.
