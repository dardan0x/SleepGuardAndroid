---
date: 2026-12-04
feature: F13
branch: feature/f13/t1-health-write
title: Nights out to Health Connect
---

### Completed
- **F13 planned** (owner): SleepGuard only, full iOS parity, a night written as a session with title and notes, two tasks. Feature branch `feature/f13-health-connect` pushed.
- **F13-T1:** saved nights written to Health Connect; the brand capability; onboarding's Health page; Settings' two Health switches; Health Connect's privacy screen.

### Technical Details
- `HealthStore` port (`isAvailable`, `canWrite`, `write`) and `FakeHealthStore`. No contract: Health Connect can't run off-device; the mapping is tested.
- `CommitNightUseCase(nights, checkpoints, preferences, health)`: save, clear the checkpoint, then write when `syncToHealth` and writing is allowed; a failure there is `Result.SAVED_NOT_IN_HEALTH` (the summary treats it as saved).
- `:adapter:health`: `HealthAdapters(context, appName)` with `store` and `requestAccess` (`ActivityResultContract<Unit, Boolean>` over Health Connect's permission contract, true when writing sleep is allowed). `SleepSessions.record`: session over the night, per-end zone offsets, the night's id as client record id, no stages.
- `BrandConfiguration.health: HealthCapability?` (`store: (Context) -> HealthStore`, `requestAccess`); `"sleepguardImplementation"(projects.adapter.health)`; `Infrastructure.health`.
- Onboarding: `OnboardingViewModel(pages, preferences, health)`, `onCheckHealth()` on resume; granting turns both settings on. Settings: `HealthSetting { SYNC, ENHANCED_TRACKING }`, `onHealthSettingChanged`, `onHealthAccessResult`, `SettingsAlert.HealthUnavailable`.
- Health Connect's privacy screen: `HealthPrivacyActivity` and an alias in `app/src/sleepguard/` (rationale action for Android 11-13; `VIEW_PERMISSION_USAGE` for 14+).

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/port/HealthStore.kt`, `SleepPreferences.kt`, `CommitNightUseCase.kt` + tests | Port, settings, writing after the save |
| `core/testing/…/FakeHealthStore.kt` | New |
| `adapter/health/**` | New module |
| `adapter/persistence/…/PreferencesCodec.kt` + test | iOS's keys |
| `feature/onboarding/**`, `feature/settings/**`, `feature/recording/…/SessionSummaryViewModel.kt` + tests | Health page, switches, result |
| `app/**` (`BrandConfiguration`, brands, `Infrastructure`, `AppGraph`, `MainActivity`, `AppNavDisplay`, sleepguard manifest and privacy screen, brand tests) | Capability and wiring |
| `gradle/libs.versions.toml`, `settings.gradle.kts`, `config/detekt/detekt.yml`, `AGENTS.md`, `CLAUDE.md` | Library, module, rule changes |

### Architecture Decisions
- ADR 0015: Health Connect's privacy screen is exported, in brands that have it.
- ADR 0016 (owner): screen ViewModels are exempt from detekt's `TooManyFunctions`; `OnboardingViewModel` was restructured back to 11 before that.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`. Tests: domain 266, testing 20, persistence 41, audio 19, health 3, onboarding 23, settings 30, recording 27, history 14, night detail 23, statistics 18, app 25 per brand, build-logic 15.
- Emulator (API 36): grant from onboarding, privacy screen through the alias, both switches on, sample nights in Health Connect with title and notes; Lite without Health.
- Not verified: Android 11-13, a phone without Health Connect, a real recorded night. One unreproduced observation (Sync stored off after the first run's scripted swipes).

### Suggested Branch
`feature/f13/t1-health-write`

### Suggested Commit
`F13-T1 — Nights out to Health Connect`

### Next Session
- F13-T2: stages in when a night opens, rescoring, the stages card.

### Open Questions
- Launch-time sync of the switches with Health Connect's access (iOS has it; left out).
- Debug sample nights reach Health Connect when Sync is on.
- Offer Google Play when Health Connect is missing (Android 11-13).
