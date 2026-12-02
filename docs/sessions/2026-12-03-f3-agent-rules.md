---
date: 2026-12-03
feature: F3
branch: feature/f3/t1-agent-rules
title: AGENTS.md, CLAUDE.md and Claude Code tooling
---

### Completed
- **F3 started:** F2 recorded as merged; drafted code location recorded; `feature/f3-agent-rules` pushed.
- **F3-T1:**
  - `AGENTS.md`, with `CLAUDE.md` mirroring it;
  - four project skills;
  - fifteen vendored skills, pinned, with their licenses;
  - project plugins in `.claude/settings.json`;
  - `kotlin-lsp` installed.

### Technical Details
- `AGENTS.md` has a self-contained workflow section (steps `building`, `awaiting-approval`, `awaiting-github-merge`), so "continue" works without the local workflow note.
- Vendored skills are copied unmodified from `android/skills` and `chrisbanes/skills`, with source commits in `.claude/third-party/README.md`.

### Files Changed
| File | What Changed |
|------|--------------|
| `AGENTS.md`, `CLAUDE.md` | New rules file and its mirror |
| `.claude/skills/*` | 4 project skills, 15 vendored |
| `.claude/third-party/*` | Sources and licenses |
| `.claude/settings.json` | Project plugins |
| `docs/features/f3-agent-rules.md` | Feature doc |
| `docs/trackers/f3-…`, `f4-…`, `FeatureTracker.md`, `Roadmap.md` | F3 Done, F4 unblocked, resume point |

### Architecture Decisions
- No new ADR: F3 records rules decided in F1–F2. Rules from vendored skills that contradict `AGENTS.md` are overridden by it.

### Build Status
- No Gradle build yet (F4).
- Checked:
  - every path and skill `AGENTS.md` names exists;
  - all skill front matter is valid;
  - `settings.json` is valid;
  - the plugin names exist in the official marketplace;
  - `kotlin-lsp --help` runs.
- Not seen: plugin installation in a fresh session.

### Suggested Branch
`feature/f3/t1-agent-rules` → merged into `feature/f3-agent-rules`

### Suggested Commit
`F3-T1 — AGENTS.md, CLAUDE.md and Claude Code tooling`

### Next Session
- The owner merges `feature/f3-agent-rules` → `main`.
- **F4-T1:** Build foundation. Bring the build setup back from the draft folder, review it against the architecture, run `check`, and prove the boundary and source rules fail when broken.

### Open Questions
- None blocking.
