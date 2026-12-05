# F13 — Health Connect

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-04 |
| **Completed** | 2026-12-04 |
| **Feature Doc** | [f13-health-connect.md](../features/f13-health-connect.md) |

## Summary

Health Connect for the brands that have it, as Apple Health on iOS: each saved night is written out, and a wearable's sleep stages are read in when a night opens, rescoring it. A brand capability: SleepGuard links `:adapter:health`; Lite doesn't, and shows no Health page, switch or stages card. Two switches, as on iOS: "Sync to Health" (write nights) and "Enhanced sleep tracking" (read stages). A night is written as a `SleepSessionRecord` over the night, titled with the app's name, with a one-line snoring summary in its notes (Health Connect has no custom metadata). Client `androidx.health.connect:connect-client` 1.1.0 (stable).

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F13-T1 | Nights out to Health Connect | Feature | Done | F12-T2 | :core:domain, :adapter:health, :adapter:persistence, :feature:onboarding, :feature:settings, :app | 2026-12-04 | 2026-12-04 |
| F13-T2 | Sleep stages in, and the stages card | Feature | Done | F13-T1 | :core:domain, :adapter:health, :feature:nightdetail, :app | 2026-12-04 | 2026-12-04 |

## Task Details

### F13-T1 — Nights out to Health Connect

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md` (Health), `brands.md` (capabilities), `security-and-privacy.md` (health data), `data-layer.md` |
| Status | Done |
| Started | 2026-12-04 |
| Completed | 2026-12-04 |

**Acceptance Criteria:**
- [x] `:core:domain`: a `HealthStore` port (availability, access, write a night; documented throws) and its fake in `:core:testing`; `SleepPreferences.syncToHealth` and `enhancedSleepTracking` (iOS's keys, with "explicitly set" flags) stored by the DataStore adapter
- [x] Writing a saved night when "Sync to Health" is on happens after the night is committed, and a failure never undoes the save (iOS's `SessionCommitter` order)
- [x] `:adapter:health` (new): `HealthConnectStore` over `connect-client` 1.1.0; the mapping from a night to a `SleepSessionRecord` (title, notes, times, zone offsets) is pure and tested; only the sleep permissions the brand needs in the manifest, plus Health Connect's privacy-policy entry
- [x] Brand capability: `BrandConfiguration.health` (port or `null`); SleepGuard links `:adapter:health`, Lite doesn't (checked by the build)
- [x] Onboarding's Health page (SleepCore's `hasHealth`) for SleepGuard: asks with the reason, granted turns both switches on unless the user set them; Settings' two switches (turning on asks Health Connect; stays on only if granted), Lite shows neither
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Emulator (sleepguard, with Health Connect): permission granted from onboarding; a saved night appears in Health Connect; Lite shows no Health page or switches

**Prompt Used:**
"continue" (F12 merged, pull request #13): plan F13. Owner: SleepGuard only; full iOS parity; session with title and a short notes summary; two tasks. detekt's function count on `SettingsViewModel`: owner chose an ADR exempting screen ViewModels (0016). Approved with "go on".

**Notes:**
- Verified on the emulator (API 36, Health Connect built in), sleepguard: the Health page asked Health Connect; its privacy-policy link opened `HealthPrivacyActivity` through the Android 14+ alias; Allow all granted read and write sleep, and both switches were stored on; Settings showed both switches (Sync turned on without asking once access was given). Debug sample nights saved through `CommitNightUseCase` appeared in Health Connect as sessions titled "SleepGuard" with "Snoring: 6 events, 3% of the night" in their notes. Lite: 7 onboarding pages (no Health), no Health permissions in its package, Data section has only Delete All.
- Seen once, not reproduced: on the first run, after granting, Settings showed Sync off and Enhanced on (stored that way). A clean second run, checked after every step, stored and kept both on; only a toggle tap writes Sync off alone, so a stray tap from scripted swipes is the likely cause.
- Not verified: Android 11-13 (Health Connect as an app; the rationale action path), a phone without Health Connect (the page moves on, Settings says it's unavailable: unit-tested only), a real recorded night (the sample nights take the same save path).
- No port contract for `HealthStore`: Health Connect can't run off-device. The mapping is unit-tested; the store is checked on the emulator.
- Deviations from iOS: no launch-time sync of the switches with Health Connect's access (iOS's `hasExplicitlySet…` flags); granting in onboarding turns both on, Settings turns each on after asking. Enhanced Sleep Tracking has no effect until F13-T2.
- Decisions: ADR 0015 (Health Connect's privacy screen is exported); ADR 0016 (owner: screen ViewModels exempt from detekt's function count).
- iOS sources: SleepGuardShared `SleepHealthKit/HealthKitSleep.swift`; SleepGuard `Packages/Health/Sources/HealthKitSync.swift`, `Services/Session/SessionCommitter.swift`, `Onboarding/Views/OnboardingView.swift`, `Settings/Views/SettingsView+Values.swift`.

### F13-T2 — Sleep stages in, and the stages card

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `domain-layer.md` |
| Status | Done |
| Started | 2026-12-04 |
| Completed | 2026-12-04 |

**Acceptance Criteria:**
- [x] Reading stages: a night without stages asks Health Connect each time it opens (a wearable's data can arrive hours later), when "Enhanced sleep tracking" is on; only other apps' staged sessions inside the night, mapped to SleepCore's stages (tested); the night is saved with them and rescored
- [x] Night detail: the sleep-stages card (iOS's `SleepStagesCard` and score impact), shown when the night has stages
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Emulator: stages written by a test app into Health Connect show on the night and change its score

**Prompt Used:**
"go on" after F13-T1's handover: build T2 from the tracker. Approved with "go on"; the handover's open points (Statistics card, stage differences from iOS, stages not asked again, legend wrapping) were left as noted.

**Notes:**
- Verified on the emulator (API 36), sleepguard: a test app (scratchpad only, not in the repository) wrote watch-like staged sessions, 22:30 to 07:30, for ten nights. Opening Dec 2 showed the stages card (hypnogram, legend, info sheet with statuses and recommendations); its stages carry no penalty, so the score stayed 72. Restless stages for Dec 1 took it from 64 to 49 (15-point cap), on the card and in the history list after going back.
- Found on the emulator: Health Connect matches a session by where it starts, so a watch session that starts before the recording wasn't returned. The query starts a day early; the stages are cut to the night (tested).
- Deviations from iOS: awake in bed counts as awake (Health Connect splits it, HealthKit doesn't); stages are cut to the night (iOS keeps a stage that starts before it at a negative offset). The light-sleep recommendation reads 45–55% while the status uses 40–60%, as on iOS.
- Not done: the Statistics tab's stages card (iOS shows the last night's there too); a night is asked once it has stages, as on iOS, so stages that change later aren't picked up.
- Not verified: Android 11-13; a real wearable.
- iOS sources: SleepGuard `Recordings/Helpers/SessionDetailModel.swift` (`enrichIfNeeded`); SleepGuardShared `SleepGuardContentKit/Stages/`, `SleepCore/Night/SleepStageBreakdown.swift`.
