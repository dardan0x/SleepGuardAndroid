---
date: 2026-12-07
feature: F17
branch: feature/f17/t2-feature-flags
title: Feature flags, held through a night
---

### Completed
- F17-T2: `sleepBriefing` and `notifications` gate their Android counterparts, and remote config is held from a night's start to its end.

### Technical Details
- `heldWhile(held: Flow<Boolean>)` in the domain's config package: `combine` then `scan` keeps the shown value while held and shows the latest when the hold ends; the first value always shows.
- `AppGraph.config` = the source's values held while `NightRecorder.State` isn't `Idle`; the Activity, Settings, the briefing and onboarding read it.
- `BriefingViewModel` checks `SLEEP_BRIEFING` when it prepares (once per launch, as iOS's `BriefingController`); `SettingsUiState.hasBriefing` hides the switch.
- `onboardingViewModel(config)`: the Notifications page needs both the permission and `NOTIFICATIONS`; onboarding shows only once the config is known.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/.../config/HeldConfig.kt` | `heldWhile`; `HeldConfigTest` |
| `app/.../AppGraph.kt`, `MainActivity.kt` | Held config; onboarding pages from it |
| `feature/briefing/.../BriefingViewModel.kt` | Flag check |
| `feature/settings/.../SettingsViewModel.kt`, `SettingsUiState.kt`, `SettingsScreen.kt` | Briefing switch follows the flag |
| Tests in `:feature:briefing`, `:feature:settings`, `:app` | A case per flag off |
| `docs/trackers/f17-remote-config.md`, `docs/FeatureTracker.md` | T2 done, T3 started |

### Architecture Decisions
- **ViewModels take `Flow<AppConfig>`** (a domain type) and read the flag they need, rather than one boolean per feature: one pattern for later flags.
- **Scope**: two flags only (owner), although iOS's code gates seven; iOS's schema doc's table is out of date.
- **`notifications`**: hides onboarding's Notifications page (owner); the prestart still asks, as a night needs the recording notification.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every variant; 842 tests, 0 failures. One detekt `MaxLineLength` on a KDoc, fixed.
- Emulator: SleepGuard on the project's values (flags all on): the briefing switch shows. Flags off verified by tests only; the hold's wiring to the recorder isn't tested end to end.

### Suggested Branch
`feature/f17/t2-feature-flags`

### Suggested Commit
`F17-T2 — Feature flags, held through a night`

### Next Session
- F17-T3: update gate (hard and soft), ported from iOS.

### Open Questions
- The other five iOS flags with an Android counterpart: gate them later, or not.
- Onboarding's privacy wording and `sleep_score_config` (from F17-T1).
