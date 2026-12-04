# F12 — Onboarding and permissions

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

A first-launch onboarding, as on iOS: Welcome, Features, Privacy, Microphone and Start (start a night, or just look around), plus two Android pages: Notifications (Android 13+: the night's notification keeps recording alive) and Battery (guidance to keep the night from being stopped in the background). The app shows it until it is finished (iOS's `hasCompletedOnboarding`). Battery guidance without a special permission: the system's battery-optimisation settings, from onboarding, Settings and a prestart tip. Both brands.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F12-T1 | Onboarding flow | Feature | In Progress | F11-T3 | :core:domain, :adapter:persistence, :feature:onboarding, :app | 2026-12-04 | — |
| F12-T2 | Notifications and battery guidance | Feature | Backlog | F12-T1 | :core:domain, :feature:onboarding, :feature:settings, :feature:recording, :app | — | — |

## Task Details

### F12-T1 — Onboarding flow

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `navigation.md`, `android-platform-integration.md` (permissions) |
| Status | In Progress |
| Started | 2026-12-04 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain`: SleepCore's `OnboardingPages` (and `OnboardingPage`) ported with its tests unchanged; Android's pages (notifications, battery) are values the app passes, so iOS's cases still hold
- [ ] `SleepPreferences.hasCompletedOnboarding` (iOS's key), stored by the DataStore adapter
- [ ] `:feature:onboarding`: `OnboardingViewModel` (page, Next, Skip to the last page, Back, the microphone's state, finishing) tested with fakes; `OnboardingScreen` with iOS's pages, text, dots, Skip and Back; Compose tests
- [ ] Microphone page: asks with the reason; granted shows it, then moves on; denied moves on (the app works without it)
- [ ] `:app`: the app shows onboarding until it is finished, for both brands; "Start recording" finishes it and opens the prestart; "Just browsing" opens the dashboard; links wait until onboarding is finished
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator, both brands: first launch shows onboarding; finishing it is kept after the app is killed; both last-page buttons

**Prompt Used:**
"continue with what's left" (F11 merged, pull request #12): plan F12. Owner: pages iOS's + Notifications + Battery; battery guidance without the special permission; two tasks; "Start recording" opens the prestart.

**Notes:**
- Ported from SleepGuardShared at `c20f796`: `SleepCore/Onboarding/OnboardingPages.swift`, `Tests/SleepCoreTests/OnboardingPagesTests.swift`; pages and text from `SleepGuardContentKit/Onboarding/` and `SleepStrings`.

### F12-T2 — Notifications and battery guidance

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md`, `security-and-privacy.md` |
| Status | Backlog |
| Started | — |
| Completed | — |

**Acceptance Criteria:**
- [ ] Onboarding: a Notifications page (Android 13+ only) and a Battery page, with the reason, each skippable
- [ ] Battery guidance with no `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: the system's battery-optimisation settings opened from the Battery page, a Settings row (showing whether the app is restricted) and a prestart tip
- [ ] The prestart's Android-version branch (which permissions to ask) moves out of `:feature:recording` into `:app` (`AGENTS.md`: SDK branches live in `:app` or adapters)
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator: the pages on Android 13+; the settings screen opens; the Settings row follows the system's state

**Notes:**
- Google Play restricts `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` to apps whose core function needs it; the owner chose guidance instead.
