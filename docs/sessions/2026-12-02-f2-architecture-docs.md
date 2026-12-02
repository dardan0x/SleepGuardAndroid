---
date: 2026-12-02
feature: F2
branch: feature/f2/t1-architecture-docs
title: Architecture docs and ADRs; branch-per-feature workflow
---

### Completed
- **F2 started:** F1 marked Done after pull request #1 was merged. The new Git model and the resume point are in `CODING_WORKFLOW.md`, with an interim `CLAUDE.md` pointing at them. `feature/f2-architecture-docs` was created and pushed.
- **F2-T1 — Architecture docs and ADRs:** 17 notes in `docs/architecture/` and 11 ADRs, recording the owner's decisions: manual DI, SleepGuard + Lite, minSdk 30, `com.dardan.sleepguard`.

### Technical Details
- Examples come from the drafted code where it exists (`ModuleRules.kt`, `SourceRules.kt`, ports, use cases, `PersistenceAdapters`, flavors). Everything else is marked "intended shape" (F7).
- Each rule names what enforces it: compiler, Gradle, `checkSourceRules`, detekt, Lint, tests or review.

### Files Changed
| File | What Changed |
|------|--------------|
| `docs/architecture/*.md` | New: 17 notes |
| `docs/architecture/decision-records/*.md` | New: index and ADRs 0001–0011 |
| `docs/features/f2-architecture-docs.md` | New: feature doc |
| `docs/trackers/f2-…`, `f3-…`, `f4-…`, `FeatureTracker.md`, `Roadmap.md` | F2 Done, F3 unblocked, two F4 criteria, resume point |

### Architecture Decisions
- See ADRs 0001–0011. Corrections to the plan: the file-length limit moves to a source rule (detekt has no per-file rule); Compose string literals are review-only; explicit API in Android libraries is to be proved in F4.

### Build Status
- Docs only; no build run. All relative links resolve.

### Suggested Branch
`feature/f2/t1-architecture-docs` → merged into `feature/f2-architecture-docs`

### Suggested Commit
`F2-T1 — Architecture docs and ADRs`

### Next Session
- The owner opens and merges `feature/f2-architecture-docs` → `main` on GitHub.
- **F3-T1:** AGENTS.md / CLAUDE.md (replacing the interim one) and the Claude Code tooling.

### Open Questions
- None blocking. The classifier (F9) and the tooling list (F3) are decided when those start.
