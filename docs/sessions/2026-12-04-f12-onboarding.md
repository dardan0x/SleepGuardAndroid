---
date: 2026-12-04
feature: F12
branch: feature/f12/t1-onboarding
title: Onboarding flow
---

### Completed
- **F12-T1:** a first-launch onboarding as on iOS (Welcome, Features, Privacy, Microphone, Start), shown until it is finished. Start Recording opens the prestart; Just browsing opens the dashboard; links wait until it is finished.

### Technical Details
- SleepCore's `OnboardingPages`/`OnboardingPage` (SleepGuardShared `c20f796`) ported to `core/domain/onboarding` with `OnboardingPagesTests` unchanged; Android's Notifications and Battery pages are values the app passes (used in F12-T2).
- `SleepPreferences.hasCompletedOnboarding`, stored by DataStore under iOS's key `hasCompletedOnboarding`.
- `OnboardingViewModel(pages, preferences)`: Next, Skip (to the last page), Back, swipe; permission state per page (not asked, requesting, granted); granted shows for 0.8 s then moves on only if the page is unchanged; refused moves on at once; `onFinish(how)` puts the finish in the state and stores the flag (a failed write shows onboarding again next launch).
- `OnboardingRoute` checks the microphone on each resume and launches the system prompt while the state says requesting.
- `MainActivity` reads the flag once at launch (`rememberSaveable`); afterwards only the route's finish callback ends onboarding.
- `StartRecordingButton`/`StopRecordingButton` moved to `:core:designsystem`, taking their label.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/onboarding/` + test | New: pages, ported tests |
| `core/domain/…/settings/SleepPreferences.kt`, `adapter/persistence/…/PreferencesCodec.kt` + tests | `hasCompletedOnboarding` |
| `feature/onboarding/**` | New module: ViewModel, state, route, screen, pages, strings, icons, tests |
| `core/designsystem/…/RecordingButtons.kt`, `feature/recording/…` | Buttons moved, labels passed in |
| `app/…/AppGraph.kt`, `MainActivity.kt`, `build.gradle.kts`, `settings.gradle.kts` | Wiring and the first-launch gate |
| `app/src/test/…` | Fakes start onboarded; onboarding tests in `MainActivityTest` |
| `docs/trackers/f12-onboarding.md`, `docs/FeatureTracker.md` | Task done |

### Architecture Decisions
- **The gate reads the flag once.** Following the stored flag let onboarding disappear before the route reported how it finished (the Start Recording tap was lost in a test); finishing is now the only way out once it shows.
- **Pages scroll when they don't fit**, so the buttons stay reachable on short screens.
- No ADR: a new feature module of an existing kind; a shared component moved to the design system.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every brand variant. Tests: domain 263, testing 20, persistence 41, audio 19, onboarding 12, settings 21, recording 23, history 14, night detail 23, statistics 18, app 20 per brand, build-logic 15. After a one-line text fix: `:feature:onboarding:check spotlessCheck checkSourceRules` green.
- Emulator (API 36): sleepguard — all pages, microphone allowed, Start Recording → prestart, kept after force-stop; lite — swipe, microphone refused, Just browsing → Statistics, kept after force-stop.
- Not verified on a device: "already granted" on the microphone page (unit-tested).

### Suggested Branch
`feature/f12/t1-onboarding`

### Suggested Commit
`F12-T1 — Onboarding flow`

### Next Session
- F12-T2: Notifications and Battery pages, battery guidance in Settings and the prestart, the prestart's SDK branch into `:app`.

### Open Questions
- None.
