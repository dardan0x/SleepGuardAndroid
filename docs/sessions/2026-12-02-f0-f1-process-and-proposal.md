---
date: 2026-12-02
feature: multiple
branch: (none yet; repository has no commit)
title: Process, trackers, research and the architecture proposal
---

### Completed
- **F0-T1 — Process, trackers and roadmap (Done):** Process set up: workflow with Gradle verification, tracker index, roadmap (M0–M3, F0–F15), one tracker per F0–F7, templates, session log with the handover template, `compile-sessions.py`, feature doc.
- **F1-T1 — Research and architecture proposal (In Review):**
  - `RESEARCH.md` holds the evidence: versions read from their repositories, reference apps read in source (each with "read", "learn", "don't copy"), and Claude Code tooling verified to exist and read for its stated purpose.
  - `ARCHITECTURE_PLAN.md` holds the proposal: iOS keep/translate/reconsider, patterns, modules and their enforcement, domain, data, presentation, navigation, DI comparison, concurrency, errors, testing, platform parity risks, security, brands, quality and tooling, self-critique table, and 11 decisions for the owner.
- **Before the switch to this process:** foundation code was drafted (build-logic, domain, testing, most of the persistence adapter). It is kept uncommitted for F4–F6, as the owner decided.

### Technical Details
- **Toolchain:** Gradle 9.9.3, AGP 9.5.3 (built-in Kotlin), Kotlin 2.5.0, KSP 2.3.14, Room 3.0.3, Compose BOM 2026.12.00, Navigation 3 1.2.2, Lifecycle 2.11.1.
- **The proposal in brief:**
  - hexagonal core in one JVM module;
  - feature modules without api/impl;
  - Navigation 3 owned by `:app`, with a plain navigator class standing in for the coordinators;
  - manual composition root, with Metro as the stated upgrade path;
  - MVVM + UDF, where UI events are state;
  - fakes held to port contracts;
  - Robolectric for Room and Compose tests;
  - brands as product flavors;
  - SleepCore rules ported with their tests and goldens.
- **Biggest parity risk:** the classifier. Android has no SoundAnalysis, and YAMNet on LiteRT is the candidate. Thresholds need per-platform calibration, to be decided at F9.

### Files Changed
| File | What Changed |
|------|--------------|
| `docs/CODING_WORKFLOW.md` | New: the process, with Gradle verification |
| `docs/FeatureTracker.md` | New: dashboard, F0 done, F1 in review |
| `docs/Roadmap.md` | New: M0–M3, dependencies, the drafted code |
| `docs/trackers/f0…f7-*.md` | New: one tracker per tracked feature |
| `docs/templates/*.md` | New: tracker templates |
| `docs/sessions/README.md` | New: fragment rules and template |
| `docs/features/f0-process.md` | New: F0's feature doc |
| `docs/RESEARCH.md` | New: the evidence |
| `docs/ARCHITECTURE_PLAN.md` | New: the proposal (git-ignored, kept local) |
| `scripts/compile-sessions.py` | New: compiles session fragments |
| `.gitignore` | `docs/SESSION_SUMMARY.md` added |

### Architecture Decisions
- All proposed, none adopted until approval. See `ARCHITECTURE_PLAN.md` § P (self-critique) and § R (decisions). ADRs come in F2.

### Build Status
- **Draft, re-run from clean** (`--rerun-tasks`):
  - `:core:domain:test` and `:core:testing:test`: **28 tests, 0 failures**, including the golden night (score 81).
  - `:adapter:persistence`: **BUILD FAILED** in `kspDebugKotlin`. Room 3's `@Relation` takes `parentColumns`/`entityColumns`, and the draft uses Room 2's names. The earlier "compiles" was a cached result. Recorded in F6, and both documents corrected.
- **Not run:** `assemble` (no app sources), `check`, detekt, Spotless, Lint, any Robolectric or Compose test, anything on a device. No emulator image is installed.
- **Documents:** I checked version claims against their repositories today. I softened unverified claims instead of keeping them: a test-case count, Room 2's status, Metro's 1.0 date, detekt's Kotlin version, and the bundled driver's size.

### Suggested Branch
`main`, for the root commit of F0. Then `feature/f1/t1-architecture-proposal` for F1.

### Suggested Commit
1. On `main`: `F0-T1 — Process, trackers and roadmap`
   - Coding workflow, feature tracker, roadmap, trackers F0–F7, templates, session log, compile-sessions script
2. On `feature/f1/t1-architecture-proposal`: `F1-T1 — Research and architecture proposal`
   - RESEARCH.md: verified versions, reference apps, Claude Code tooling
   - ARCHITECTURE_PLAN.md: proposed architecture, self-critique, decisions for the owner
   - Session fragment, tracker updates

Docs and scripts only. The drafted code (`build-logic/`, `core/`, `adapter/`, `feature/`, `app/`, Gradle files) stays out of both commits.

### Next Session
- **F1-T1:** apply the owner's answers to § R, then mark it Done.
- **F2-T1:** architecture docs and ADRs, from the approved plan.

### Open Questions
- `ARCHITECTURE_PLAN.md` § R: approval; DI (manual vs Hilt); brands on Android; minSdk 30; application id; detekt alpha; Room 3; backup policy; classifier (deferred to F9); tooling list; the first-commit shape.
