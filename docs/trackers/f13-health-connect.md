# F13 — Health Connect

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-04 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

Health Connect for the brands that have it, as Apple Health on iOS: each saved night is written out, and a wearable's sleep stages are read in when a night opens, rescoring it. A brand capability: SleepGuard links `:adapter:health`; Lite doesn't, and shows no Health page, switch or stages card. Two switches, as on iOS: "Sync to Health" (write nights) and "Enhanced sleep tracking" (read stages). A night is written as a `SleepSessionRecord` over the night, titled with the app's name, with a one-line snoring summary in its notes (Health Connect has no custom metadata). Client `androidx.health.connect:connect-client` 1.1.0 (stable).

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F13-T1 | Nights out to Health Connect | Feature | In Progress | F12-T2 | :core:domain, :adapter:health, :adapter:persistence, :feature:onboarding, :feature:settings, :app | 2026-12-04 | — |
| F13-T2 | Sleep stages in, and the stages card | Feature | Backlog | F13-T1 | :core:domain, :adapter:health, :feature:nightdetail, :app | — | — |

## Task Details

### F13-T1 — Nights out to Health Connect

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md` (Health), `brands.md` (capabilities), `security-and-privacy.md` (health data), `data-layer.md` |
| Status | In Progress |
| Started | 2026-12-04 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain`: a `HealthStore` port (availability, access, write a night; documented throws) and its fake in `:core:testing`; `SleepPreferences.syncToHealth` and `enhancedSleepTracking` (iOS's keys, with "explicitly set" flags) stored by the DataStore adapter
- [ ] Writing a saved night when "Sync to Health" is on happens after the night is committed, and a failure never undoes the save (iOS's `SessionCommitter` order)
- [ ] `:adapter:health` (new): `HealthConnectStore` over `connect-client` 1.1.0; the mapping from a night to a `SleepSessionRecord` (title, notes, times, zone offsets) is pure and tested; only the sleep permissions the brand needs in the manifest, plus Health Connect's privacy-policy entry
- [ ] Brand capability: `BrandConfiguration.health` (port or `null`); SleepGuard links `:adapter:health`, Lite doesn't (checked by the build)
- [ ] Onboarding's Health page (SleepCore's `hasHealth`) for SleepGuard: asks with the reason, granted turns both switches on unless the user set them; Settings' two switches (turning on asks Health Connect; stays on only if granted), Lite shows neither
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator (sleepguard, with Health Connect): permission granted from onboarding; a saved night appears in Health Connect; Lite shows no Health page or switches

**Prompt Used:**
"continue" (F12 merged, pull request #13): plan F13. Owner: SleepGuard only; full iOS parity; session with title and a short notes summary; two tasks.

**Notes:**
- iOS sources: SleepGuardShared `SleepHealthKit/HealthKitSleep.swift`; SleepGuard `Packages/Health/Sources/HealthKitSync.swift`, `Services/Session/SessionCommitter.swift`, `Onboarding/Views/OnboardingView.swift`, `Settings/Views/SettingsView+Values.swift`.

### F13-T2 — Sleep stages in, and the stages card

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `domain-layer.md` |
| Status | Backlog |
| Started | — |
| Completed | — |

**Acceptance Criteria:**
- [ ] Reading stages: a night without stages asks Health Connect each time it opens (a wearable's data can arrive hours later), when "Enhanced sleep tracking" is on; only other apps' staged sessions inside the night, mapped to SleepCore's stages (tested); the night is saved with them and rescored
- [ ] Night detail: the sleep-stages card (iOS's `SleepStagesCard` and score impact), shown when the night has stages
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator: stages written by a test app into Health Connect show on the night and change its score

**Notes:**
- iOS sources: SleepGuard `Recordings/Helpers/SessionDetailModel.swift` (`enrichIfNeeded`); SleepGuardShared `SleepGuardContentKit/Stages/`, `SleepCore/Night/SleepStageBreakdown.swift`.
