# SleepGuardAndroid — Feature Tracker

> Updated by the AI after every task. This is the source of truth for project state.

Last updated: 2026-12-07

---

## Resume point

_Rewritten at every step (`CODING_WORKFLOW.md`, "Session start, and continue"). "Continue" starts here._

| Field | Value |
|-------|-------|
| Feature | F17 — Remote config |
| Task | — (F17 done) |
| Branch | `feature/f17-remote-config` (pushed) |
| Step | `awaiting-github-merge` |
| Next action | Owner merges `feature/f17-remote-config` into `main` on GitHub; then choose the next feature |

---

## Dashboard

| Metric | Count |
|--------|-------|
| Features (tracked) | 18 |
| Done | 18 |
| In Progress | 0 |
| Backlog | 0 |
| Blocked | 0 |
| — | — |
| Total Tasks | 32 |
| Tasks Done | 32 |
| Tasks In Progress | 0 |
| Tasks Blocked | 0 |
| Tasks Backlog | 0 |
| — | — |
| **Progress** | **100%** |


## Features

| ID | Feature | Priority | Status | Tasks | Progress | File |
|----|---------|----------|--------|-------|----------|------|
| F0 | Process and trackers | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f0-process.md) |
| F1 | Research and architecture proposal | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f1-architecture-proposal.md) |
| F2 | Architecture docs and ADRs | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f2-architecture-docs.md) |
| F3 | AGENTS.md / CLAUDE.md and Claude Code tooling | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f3-agent-rules.md) |
| F4 | Build foundation | P0 | Done | 2/2 | ██████████ 100% | [tracker](trackers/f4-build-foundation.md) |
| F5 | Domain | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f5-domain.md) |
| F6 | Persistence adapter | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f6-persistence.md) |
| F7 | History → Night detail | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f7-history-night-detail.md) |
| F8 | Statistics | P1 | Done | 2/2 | ██████████ 100% | [tracker](trackers/f8-statistics.md) |
| F9 | Recording and detection | P1 | Done | 2/2 | ██████████ 100% | [tracker](trackers/f9-recording-detection.md) |
| F10 | Clip playback | P1 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f10-clip-playback.md) |
| F11 | Settings and storage limits | P1 | Done | 3/3 | ██████████ 100% | [tracker](trackers/f11-settings-storage.md) |
| F12 | Onboarding and permissions | P1 | Done | 2/2 | ██████████ 100% | [tracker](trackers/f12-onboarding.md) |
| F13 | Health Connect | P1 | Done | 2/2 | ██████████ 100% | [tracker](trackers/f13-health-connect.md) |
| F14 | Snore Interrupter | P1 | Done | 2/2 | ██████████ 100% | [tracker](trackers/f14-snore-interrupter.md) |
| F15 | Learn, morning briefing, report and sharing | P1 | Done | 4/4 | ██████████ 100% | [tracker](trackers/f15-learn-briefing-report.md) |
| F16 | Polish pass | P2 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f16-polish.md) |
| F17 | Remote config | P1 | Done | 4/4 | ██████████ 100% | [tracker](trackers/f17-remote-config.md) |

## Activity Log

_Most recent first. The AI appends here after every task._

| Date | Task | Action | Notes |
|------|------|--------|-------|
| 2026-12-07 | F17-T4 | Completed | Debug Config (debug builds): flags, tabs, Learn kept until Reset All; iOS's update gate mocks for the process; overrides apply after the night hold; `:feature:debugconfig` linked only in debug, and `check` fails if a release build's R8 mapping names it or the store; `assemble check` green (902 tests); emulator: both gate screens seen, overrides kept across a restart, the mocked gate not. F17 done, waiting for the GitHub merge |
| 2026-12-07 | F17-T4 | Started | Branch `feature/f17/t4-debug-config` |
| 2026-12-07 | F17-T3 | Completed | iOS's version comparison in the domain (tested; iOS has none); `:feature:update`: required screen and recommended prompt with iOS's text, Not Now once per version (`lastSoftUpdatePromptVersion`); Update Now opens the Play Store page; never over a night; `assemble check` green (867 tests); emulator: no gate at the project's 0.0.0 thresholds |
| 2026-12-07 | F17-T3 | Started | Branch `feature/f17/t3-update-gate` |
| 2026-12-07 | F17-T2 | Completed | `heldWhile` freezes remote config through a night (iOS's `holdRemoteUpdates`); `sleepBriefing` off hides the briefing and its Settings switch; `notifications` off drops onboarding's Notifications page; other flags read only (owner's scope, although iOS gates seven); `assemble check` green (842 tests); emulator: SleepGuard with the project's flags, nothing hidden |
| 2026-12-07 | F17-T2 | Started | Branch `feature/f17/t2-feature-flags` |
| 2026-12-07 | F17-T1 | Completed | Domain `AppConfig` and `AppConfigSource` port (iOS's tab ordering ported with its tests), fake and contract; `:adapter:remoteconfig` (iOS's decoding, Firebase source, built-in fallback); tabs and the Learn page from remote config, refreshed on every return to the front; navigator handles hidden tabs; manifest test pins the permissions; SleepGuard's `google-services.json` (project `sleepguard-a7ca0`), Lite on built-in values by the owner's choice; `assemble check` green (834 tests); emulator: a real fetch moved Learn last and set its page |
| 2026-12-06 | F17-T1 | Started | Branch `feature/f17/t1-remote-config` |
| 2026-12-06 | F17 | Started | Feature branch `feature/f17-remote-config`; owner: Firebase Remote Config as iOS (same keys), both brands, all four parameter groups, flags gate what iOS gates today, a debug screen, build before the Firebase files exist; four tasks |
| 2026-12-06 | F16 | Merged | Pull request #17 |
| 2026-12-06 | F16-T1 | Completed | Every screen at font scale 2.0 and 360 × 640 dp, both brands: 16 layout faults fixed (theme line height, score ring, tab bar, week strip, Calendar, night detail, prestart, bedside clock, Settings value rows, 48 dp targets, briefing stat card) and the picker's deleted-recording bug; layout tests under native graphics, each failing before its fix; `assemble check` green (792 tests). No full TalkBack walk on a device. F16 done, waiting for the GitHub merge |
| 2026-12-06 | F16-T1 | Started | Branch `feature/f16/t1-audit` |
| 2026-12-06 | F16 | Started | Feature branch `feature/f16-polish`; owner chose a polish pass: large text, small screen, TalkBack, cosmetic faults; one task |
| 2026-12-06 | F15 | Merged | Pull request #16 |
| 2026-12-06 | F15-T4 | Completed | `:feature:learn`: the Learn tab, third in both brands, iOS's empty state without a page; `BrandConfiguration.learnUrl` (`null` in both for now); Open Learn opens a Custom Tab (`androidx.browser` 1.10.0); no `INTERNET` permission (tested); `assemble check` green (776 tests); emulator: both brands show the tab and its empty state. F15 done, waiting for the GitHub merge |
| 2026-12-06 | F15-T4 | Started | Branch `feature/f15/t4-learn`; owner: build with no URL yet (empty state) |
| 2026-12-06 | F15-T3 | Completed | SleepCore's `Briefing`, `BriefingEngine`, `BriefingSchedule` and `LifestyleLog` ported with their tests; `LifestyleLogStore` port, fake and contract, `FileLifestyleLogStore` (no backup); `briefingEnabled` and `lastBriefingShown` (iOS keys); `:feature:briefing`, the sheet over the tabs once per new night; Settings' Daily Sleep Briefing switch; `assemble check` green (766 tests); emulator: both brands, an answer stored, not reopened after a relaunch |
| 2026-12-05 | F15-T3 | Started | Branch `feature/f15/t3-briefing` |
| 2026-12-05 | F15-T2 | Completed | SleepCore's `SleepProfile` and `ProfilePrompt` ported; `ProfileStore` port, fake and contract; the profile in its own DataStore file (iOS's keys), never backed up; `:feature:profile`, iOS's four-page editor as a sheet from Settings and Statistics' "Make this yours" card; `assemble check` green (716 tests); emulator: profile filled, saved and kept (SleepGuard), card shown, opened and dismissed (Lite) |
| 2026-12-05 | F15-T2 | Started | Branch `feature/f15/t2-profile` |
| 2026-12-05 | F15-T1 | Completed | SleepCore's `NightReport` ported; `NightReportWriter` port and fake; `:adapter:report` (PdfDocument, iOS's layout, US Letter, `cache/reports`); night detail's Export PDF report and Share on rows whose clip is on disk; `FileSharing` through a non-exported `FileProvider`; both brands; `assemble check` green (673 tests); emulator: reports in both brands and a clip reached the share sheet. Sleep-talking card moves to page 2 when page 1 overflows (deviation) |
| 2026-12-05 | F15-T1 | Started | Branch `feature/f15/t1-report-sharing` |
| 2026-12-05 | F15 | Started | Feature branch `feature/f15-learn-briefing-report`; four tasks (owner): T1 report and sharing, T2 profile, T3 morning briefing, T4 Learn. Both brands; Learn in a Custom Tab from a brand URL |
| 2026-12-05 | F14 | Merged | Pull request #15 |
| 2026-12-05 | F14-T2 | Completed | SleepCore's `CustomMelodies` ported; `MelodyRecorder` and `CustomMelodyStore` ports with fakes and a contract; microphone take as AAC (MediaCodec, MediaMuxer), recordings in `filesDir/melodies` (excluded from backup); picker's Record yours, recordings with Delete, the Record page; the night plays one's recording; `assemble check` green (646 tests); emulator: recorded, played back, kept, chosen, stored, deleted. F14 done, waiting for the GitHub merge |
| 2026-12-05 | F14-T2 | Started | Branch `feature/f14/t2-custom-sound` |
| 2026-12-05 | F14-T1 | Completed | SleepCore's `SnoreInterrupterMode` and `Melody` ported; `SnoreInterrupter` plays on detection's request with the microphone paused and reports every stop as a melody gap; `:adapter:melodies` (Media3, iOS's eleven sounds, SleepGuard only); prestart row, settings sheet, picker with preview; bedside banner, Stop and Mute; `assemble check` green (608 tests); emulator: settings saved, preview played, banner and Mute; Lite without it. Snore-triggered play not verified (no snore recording) |
| 2026-12-05 | F14 | Started | Feature branch `feature/f14-snore-interrupter`; two tasks (owner): T1 the interrupter in the night, T2 one's own sound. SleepGuard only; full iOS parity; iOS's eleven sound files copied |
| 2026-12-05 | F13 | Merged | Pull request #14 |
| 2026-12-04 | F13-T2 | Completed | SleepCore's `SleepStageBreakdown` ported; `HealthStore.stages` (other apps' sessions, matched from a day early, cut to the night); `AddHealthStagesUseCase` (Enhanced Sleep Tracking, nights without stages, saved rescored); the night detail's stages card and sheet; `assemble check` green (575 tests); emulator: a test app's watch stages shown, a restless night rescored 64 → 49. F13 done, waiting for the GitHub merge |
| 2026-12-04 | F13-T2 | Started | Branch `feature/f13/t2-health-stages` |
| 2026-12-04 | F13-T1 | Completed | Nights written to Health Connect after the save; `:adapter:health` (SleepGuard only); onboarding's Health page and Settings' two switches; privacy screen (ADR 0015); screen ViewModels exempt from detekt's function count (ADR 0016, owner); `assemble check` green (549 tests); emulator: grant, privacy screen, sessions in Health Connect, Lite without Health |
| 2026-12-04 | F13 | Started | Feature branch `feature/f13-health-connect`; two tasks (owner): T1 nights out, T2 stages in and the card. SleepGuard only; full iOS parity; a night written as a session with title and notes; `connect-client` 1.1.0 (stable) |
| 2026-12-04 | F12 | Merged | Pull request #13 |
| 2026-12-04 | F12-T2 | Completed | Notifications (Android 13+) and Battery pages; battery guidance in Settings and the prestart (no special permission); the Android-version branch in `:app` (`NightPermissions`); system Back goes a page back in onboarding; `assemble check` green; emulator (sleepguard). F12 done, waiting for the GitHub merge |
| 2026-12-04 | F12-T2 | Started | Branch `feature/f12/t2-notifications-battery` |
| 2026-12-04 | F12-T1 | Completed | SleepCore's `OnboardingPages` ported; `hasCompletedOnboarding` (iOS key); `:feature:onboarding` with iOS's pages and text; the app shows it until finished (Start Recording → prestart, Just browsing → dashboard, links wait); Start/Stop buttons moved to the design system; `assemble check` green; emulator on both brands |
| 2026-12-04 | F12 | Started | Feature branch `feature/f12-onboarding`; two tasks (owner): T1 onboarding flow, T2 notifications and battery guidance. Pages: iOS's + Notifications + Battery; battery guidance without the special permission |
| 2026-12-04 | F11 | Merged | Pull request #12 |
| 2026-12-04 | F11-T3 | Completed | Turning a limit on asks first; `MainActivityTest` on in-memory ports (3 clean runs per brand); last recording delay stored and offered first; `assemble check` green; emulator checked. F11 done, waiting for the GitHub merge |
| 2026-12-04 | F11-T3 | Started | Owner's answers to F11's open questions: ask before turning a limit on, fix the timing-dependent Activity test, remember the delay; old stash dropped |
| 2026-12-04 | F11-T2 | Completed | Storage sweep: SleepCore's `StoragePlan`/`StorageSweep` ported; clips swept at launch, on limit and night changes, never while recording; lower limits ask first; `assemble check` green; emulator: 100 MB limit took the 7 oldest nights' clips, rows kept. F11 done, waiting for the GitHub merge |
| 2026-12-04 | F11-T1 | Completed | Preferences (DataStore, iOS keys) read by the recorder; Settings tab for both brands: detection, storage limits, microphone, delete all recordings, version; ADR 0014 (AppGraph exempt from detekt's function count); `assemble check` green; emulator on both brands. Sleep talking now off by default (iOS) |
| 2026-12-04 | F11 | Started | Feature branch `feature/f11-settings-storage`; two tasks (owner): T1 preferences and the Settings tab, with delete all data; T2 the storage sweep. Both brands. Dashboard task counts corrected (were 12/11) |
| 2026-12-04 | F10 | Merged | Pull request #11 |
| 2026-12-04 | F10-T1 | Completed | Tapping an event row opens a player sheet: the episode's clips in order, 15 s skips, waveform seek, enhanced audio (Media3 with a band-pass and boost); `assemble check` green; emulator on both brands with placed clips. Not heard by ear. F10 done, waiting for the GitHub merge |
| 2026-12-04 | F10 | Started | Feature branch `feature/f10-clip-playback`; one task, F10-T1 |
| 2026-12-04 | F9 | Merged | Pull request #10 |
| 2026-12-04 | F9-T2 | Completed | Debug builds hear a WAV file in place of the microphone (`docs/emulator-audio.md`); sleep talking detected by sound on the emulator; snoring not yet (needs a real recording); light system-bar icons; `assemble check` green |
| 2026-12-03 | F9-T1 | Completed | Detection ported with its tests and replays; `NightRecorder`, session, checkpoints and recovery; `:adapter:audio` (YAMNet on LiteRT); `:feature:recording`; foreground service; `assemble check` green. Emulator: both brands' flow, save, recovery; detection by sound not checked (emulator mic silent). F9 done, waiting for the GitHub merge |
| 2026-12-03 | F9 | Started | Feature branch `feature/f9-recording-detection`; one task, F9-T1. Owner: YAMNet on LiteRT; no phone for now |
| 2026-12-03 | F4 | Merged | Pull request #9 (JDK 21) |
| 2026-12-03 | F4-T2 | Completed | Gradle requires JDK 21 (daemon JVM criteria, no download); CI on Java 21; Robolectric on the target SDK 36; two Compose tests follow Android 16's U+202F before AM/PM; `assemble check` green; JDK 17 refused (proved). Waiting for the GitHub merge |
| 2026-12-03 | F4-T2 | Started | JDK 21 (owner approved); F4 reopened on `feature/f4-jdk-21` |
| 2026-12-03 | F8 | Merged | Pull request #8 |
| 2026-12-03 | F8-T2 | Completed | Manifest accepts `last7nights` (with a test resolving every parsed link through the package manager); Calendar counts in a centred tile; both brands walked on the Android 16 emulator; `assemble check` green. F8 done, waiting for the GitHub merge |
| 2026-12-03 | F8-T2 | Started | First device run (Android 16 emulator, both brands): `last7nights` links never reached the app (manifest), Calendar counts wrapped. Owner approved the emulator, JDK 21, and tabs staying fixed until brands differ |
| 2026-12-03 | F8-T1 | Completed | Statistics rules ported (28 tests); charts in the design system; dashboard, Trends, Calendar, Last 7 Nights; tabs with a back stack each, `last7nights` link; `assemble check` green. Not run on a device. F8 done, waiting for the GitHub merge |
| 2026-12-03 | F8 | Started | Feature branch `feature/f8-statistics` created and pushed; one task, F8-T1 |
| 2026-12-03 | F7 | Merged | Pull request #7 |
| 2026-12-03 | F7-T1 | Completed | Event list ported; design system, History, night detail, app with Navigation 3, deep links and two brands; 4 APKs; `assemble check --rerun-tasks` green. Not run on a device (none available). F7 done, waiting for the GitHub merge |
| 2026-12-03 | F7 | Started | Feature branch `feature/f7-history-night-detail` created and pushed |
| 2026-12-03 | F6 | Merged | Pull request #6 |
| 2026-12-03 | F6-T1 | Completed | Room 3 adapter brought back and fixed; repository contract passes against Room; backup rules; CI checks the schema. Robolectric on SDK 35 (JDK 17). F6 done, waiting for the GitHub merge |
| 2026-12-03 | F6 | Started | Feature branch `feature/f6-persistence` created and pushed |
| 2026-12-03 | F5 | Merged | Pull request #5 |
| 2026-12-03 | F5-T1 | Completed | Domain reviewed against SleepCore and completed; its tests ported unchanged (88 + 7). Golden score 81 and cache version match iOS. F5 done, waiting for the GitHub merge |
| 2026-12-03 | F5 | Started | Feature branch `feature/f5-domain` created and pushed |
| 2026-12-03 | F4 | Merged | Pull request #4 |
| 2026-12-03 | F4-T1 | Completed | Build setup reviewed and committed; every rule proved by a deliberate violation; compileSdk 37.2; CI added. F4 done, waiting for the GitHub merge |
| 2026-12-03 | F4 | Started | Feature branch `feature/f4-build-foundation` created and pushed |
| 2026-12-03 | F3 | Merged | Pull request #3 |
| 2026-12-03 | F3-T1 | Completed | AGENTS.md (CLAUDE.md mirrors it), 4 project skills, 15 vendored skills, project plugins, kotlin-lsp installed. F3 done, waiting for the GitHub merge |
| 2026-12-02 | F3 | Started | Feature branch `feature/f3-agent-rules` created and pushed. Drafted code moved to `../SleepGuardAndroid-draft/` |
| 2026-12-02 | F2 | Merged | Pull request #2. Architecture notes and the workflow are kept local (git-ignored) |
| 2026-12-02 | F2-T1 | Completed | 17 architecture notes, 11 ADRs; owner's decisions recorded. F2 done, waiting for the GitHub merge |
| 2026-12-02 | F2 | Started | Feature branch `feature/f2-architecture-docs` created and pushed. Workflow: feature branch on GitHub, task branches merged locally, resume point |
| 2026-12-02 | F1-T1 | Completed | Approved: pull request #1 merged |
| 2026-12-02 | F1-T1 | In Review | `ARCHITECTURE_PLAN.md` and `RESEARCH.md` written; 11 decisions for the owner (§ R). Draft re-run from clean: domain 28/28 pass, persistence adapter fails Room 3 KSP (recorded in F6) |
| 2026-12-02 | F1-T1 | Started | Research done this sitting (iOS project, versions, reference repos, Claude tooling); writing it up |
| 2026-12-02 | F0-T1 | Completed | Process set up: workflow, templates, tracker, roadmap, session log. Uncommitted |
| 2026-12-02 | — | Note | Foundation code drafted before the switch to this process; kept uncommitted for F4–F6 (owner's decision) |

## Currently Active

| Task | Feature | Started | Assignee |
|------|---------|---------|----------|

## Blocked

| Task | Feature | Blocker | Since |
|------|---------|---------|-------|

## Up Next

_Unblocked tasks in priority order. The AI updates this after every task._

| Task | Feature | Priority | Why Ready |
|------|---------|----------|-----------|

## Completed (last 10)

| Task | Feature | Completed | Duration |
|------|---------|-----------|----------|
| F17-T4 | Debug Config screen (debug builds) | 2026-12-07 | 1 sitting |
| F17-T3 | Update gate | 2026-12-07 | 1 sitting |
| F17-T2 | Feature flags, held through a night | 2026-12-07 | 1 sitting |
| F17-T1 | Remote config and the Learn tab | 2026-12-07 | 2 sittings |
| F16-T1 | Layout and accessibility audit, with fixes | 2026-12-06 | 1 sitting |
| F15-T4 | Learn tab | 2026-12-06 | 1 sitting |
| F15-T3 | Morning briefing | 2026-12-06 | 1 sitting |
| F15-T2 | Profile and its prompt | 2026-12-05 | 1 sitting |
| F15-T1 | Night report and sharing | 2026-12-05 | 1 sitting |
| F14-T2 | Recording one's own sound | 2026-12-05 | 1 sitting |
| F14-T1 | The interrupter in the night | 2026-12-05 | 1 sitting |
| F13-T2 | Sleep stages in, and the stages card | 2026-12-04 | 1 sitting |
| F13-T1 | Nights out to Health Connect | 2026-12-04 | 1 sitting |
| F12-T2 | Notifications and battery guidance | 2026-12-04 | 1 sitting |
| F12-T1 | Onboarding flow | 2026-12-04 | 1 sitting |
| F11-T3 | Follow-ups | 2026-12-04 | 1 sitting |
| F11-T2 | Storage sweep | 2026-12-04 | 1 sitting |
| F11-T1 | Preferences and the Settings tab | 2026-12-04 | 1 sitting |
| F10-T1 | Clip playback | 2026-12-04 | 1 sitting |
| F9-T2 | Emulator audio | 2026-12-04 | 1 sitting |
| F9-T1 | Recording and detection | 2026-12-03 | 1 sitting |
| F4-T2 | JDK 21 | 2026-12-03 | 1 sitting |
| F8-T2 | Fixes from the first device run | 2026-12-03 | 1 sitting |
| F8-T1 | Statistics | 2026-12-03 | 1 sitting |
| F7-T1 | History → Night detail | 2026-12-03 | 1 sitting |
| F6-T1 | Persistence adapter | 2026-12-03 | 1 sitting |
| F5-T1 | Domain | 2026-12-03 | 1 sitting |
| F4-T1 | Build foundation | 2026-12-03 | 1 sitting |
| F3-T1 | AGENTS.md / CLAUDE.md and Claude Code tooling | 2026-12-03 | 2 sittings |
| F2-T1 | Architecture docs and ADRs | 2026-12-02 | 1 sitting |
| F1-T1 | Research and architecture proposal | 2026-12-02 | 1 sitting |
| F0-T1 | Process and trackers | 2026-12-02 | 1 sitting |

---

## Update Rules (for the AI)

After **every task**, update this file:
1. Recalculate all Dashboard counts and progress percentage
2. Move completed task from "Currently Active" to "Completed (last 10)"
3. Update the Features table: status, task counts, progress bar
4. Add a row to Activity Log
5. Refresh "Up Next" — check if blocked tasks are now unblocked
6. Update `Last updated` date
7. If a feature is fully done: set status to **Done**, progress to 100%
