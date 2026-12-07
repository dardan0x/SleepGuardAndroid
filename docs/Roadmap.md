# SleepGuardAndroid Roadmap

SleepGuard as a native Android app: the same product as on iOS, designed for Android rather than translated. Vertical slices: the process and the architecture first, approved before any code is committed; then the foundation and one reference slice; then one complete product feature at a time. Each milestone is demoable or reviewable. Full reasoning: `ARCHITECTURE_PLAN.md` (F1). Live status: `FeatureTracker.md`.

## M0 — Groundwork

| # | Feature | Status | Tasks | Notes |
|---|---------|--------|-------|-------|
| F0 | Process and trackers | Done | 1/1 | Workflow, templates, tracker, roadmap, session log |
| F1 | Research and architecture proposal | Done | 1/1 | `ARCHITECTURE_PLAN.md` and `RESEARCH.md`: the iOS analysis, verified versions, references, decisions, self-critique. Approved 2026-12-02 |

## M1 — Architecture

| # | Feature | Status | Tasks | Notes |
|---|---------|--------|-------|-------|
| F2 | Architecture docs and ADRs | Done | 1/1 | `docs/architecture/*` and `decision-records/`, from the approved proposal |
| F3 | AGENTS.md / CLAUDE.md and Claude Code tooling | Done | 1/1 | The rules, the skills and plugins chosen in F1, project hooks |

## M2 — Foundation and the reference slice

| # | Feature | Status | Tasks | Notes |
|---|---------|--------|-------|-------|
| F4 | Build foundation | Done | 2/2 | Gradle 9, AGP 9, version catalog, convention plugins that enforce module boundaries, formatting, detekt, Lint, CI; JDK 21 (F4-T2) |
| F5 | Domain | Done | 1/1 | The night, its rules (ported from SleepCore with the iOS goldens), ports, use cases, fakes and port contracts |
| F6 | Persistence adapter | Done | 1/1 | Room 3 behind `NightRepository`, the clip store, the contract test |
| F7 | History → Night detail | Done | 1/1 | The reference slice: two feature modules, ViewModels, the composition root, Navigation 3, deep links, two brands, Compose UI tests |

## M3 — Product (planned after F7; trackers written when each is planned)

| # | Feature | Status | Notes |
|---|---------|--------|-------|
| F8 | Statistics | Done | Dashboard, trends, calendar, last 7 nights; the tab bar ([tracker](trackers/f8-statistics.md)) |
| F9 | Recording and detection | Done | Microphone foreground service, capture, classifier (YAMNet on LiteRT, owner's decision 2026-12-03), the detection state machine ported from SleepCore, checkpoints and recovery. The hard part ([tracker](trackers/f9-recording-detection.md)) |
| F10 | Clip playback | Done | Media3 player, events in sequence, enhanced audio, waveform ([tracker](trackers/f10-clip-playback.md)) |
| F11 | Settings and storage limits | Done | DataStore preferences, the Settings tab, delete all data, storage sweep ([tracker](trackers/f11-settings-storage.md)) |
| F12 | Onboarding and permissions | Done | Microphone, notifications, battery guidance ([tracker](trackers/f12-onboarding.md)) |
| F13 | Health Connect | Done | Sleep stages in, nights out; a brand capability ([tracker](trackers/f13-health-connect.md)) |
| F14 | Snore Interrupter | Done | Melody on snoring, capture paused while it plays; a brand capability ([tracker](trackers/f14-snore-interrupter.md)) |
| F15 | Learn, morning briefing, report and sharing | Done | PDF report and clip sharing, profile, morning briefing, Learn in a Custom Tab; both brands ([tracker](trackers/f15-learn-briefing-report.md)) |
| F16 | Polish pass | Done | Every screen in both brands at the largest text size and on a 360 × 640 dp screen; 48 dp touch targets; the briefing's compact stat card ([tracker](trackers/f16-polish.md)) |
| F17 | Remote config | Done | Firebase Remote Config with iOS's keys (SleepGuard registered; Lite on built-in values): Learn tab, tabs, two feature flags, update gate, a debug screen; the first feature to use the network ([tracker](trackers/f17-remote-config.md)) |

## Dependencies between features

```
F0 → F1 (approval) → F2 → F3 → F4 → F5 → F6 → F7 → F8 … F15 → F16 → F17
                                                 F9 → F10, F14
                                                 F11 → F12, F14
```

## Drafted ahead of approval

Before the owner switched this project to the task-by-task process (2026-12-02), foundation code was drafted to prove the toolchain: `build-logic/`, `:core:domain` (28 tests, the iOS golden score reproduced), `:core:testing`, and most of `:adapter:persistence` (which fails Room's KSP step: Room 3 renamed `@Relation`'s parameters). It is uncommitted and kept outside the repository, in a sibling folder `SleepGuardAndroid-draft/`; each part comes back in the task that reviews it. F4, F5 and F6 review it against the approved architecture, finish it, and commit it; anything the approval changes is changed there. All of it has landed: the last part, the app and feature build files, in F7.

## Out of scope (until decided otherwise)

Wear OS, widgets, cloud sync, analytics, Firebase beyond Remote Config (F17, ADR 0017). Sharing Kotlin code with iOS (Kotlin Multiplatform) is discussed in F1 as an alternative, not planned.
