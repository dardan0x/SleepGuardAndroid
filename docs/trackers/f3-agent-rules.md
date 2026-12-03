# F3 — AGENTS.md / CLAUDE.md and Claude Code tooling

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-02 |
| **Completed** | 2026-12-03 |
| **Feature Doc** | [f3-agent-rules.md](../features/f3-agent-rules.md) |

## Summary

The working rules for people and agents, short and authoritative, pointing at the architecture notes for the reasoning; and the Claude Code environment chosen in F1 (skills, plugins, project settings), installed and checked.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F3-T1 | AGENTS.md / CLAUDE.md and Claude Code tooling | Docs | Done | F2-T1 | root, .claude | 2026-12-02 | 2026-12-03 |

## Task Details

### F3-T1 — AGENTS.md / CLAUDE.md and Claude Code tooling

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/`, `docs/RESEARCH.md` (tooling) |
| Status | Done |
| Started | 2026-12-02 |
| Completed | 2026-12-03 |

**Acceptance Criteria:**
- [x] `AGENTS.md` with `CLAUDE.md` an exact copy (AGENTS.md wins; only the title line differs)
- [x] Every generic rule of the iOS agent rules kept; every iOS-specific rule replaced by its Android equivalent or dropped with a reason (listed in a local note, `docs/architecture/agent-rules-origin.md`)
- [x] Sections: overview, stack, principles, module boundaries, domain, data, screens (MVVM/UDF, Compose), navigation, DI, concurrency, error handling, testing, quality, brands, workflow and trackers, build and report, never-do list, architecture reference table
- [x] Each rule says how it is enforced, or links the note that explains it
- [x] The skills and plugins chosen in F1 installed at project scope and listed with their responsibility; project-specific skills written if F1 chose any (plugins enabled in `.claude/settings.json`; their installation when a session opens the project not yet seen)
- [x] Short enough to read in one sitting (256 lines) (detail lives in `docs/architecture`)

**Prompt Used:**
"continue" after F2 merged; owner chose to publish AGENTS.md, CLAUDE.md, `.claude/skills/` and `.claude/settings.json`, and to install kotlin-lsp; "go on" after review.

**Notes:**
- **Owner's decisions:** AGENTS.md, CLAUDE.md, `.claude/skills/` and `.claude/settings.json` are public; install `kotlin-lsp`.
- **Skills:** vendored unmodified, with licenses and source commits in `.claude/third-party/README.md`.
  - 5 from Google's `android/skills`.
  - 10 from `chrisbanes/skills`, as a closed set so none of their cross-links break.
  - `litert-runtime` waits for F9.
  - 4 project skills: `verify`, `new-feature-module`, `port-shared-rule`, `session-handover`.
- **Plugins:** enabled at project scope in `.claude/settings.json` (`kotlin-lsp`, `security-guidance`, `pr-review-toolkit`, `claude-md-management`, from `claude-plugins-official`). Claude Code offers to install them when the project is opened; not verified in a fresh session.
- **Conflicts:** some vendored skills allow event channels, show Hilt/Koin recipes, or use api/impl modules. AGENTS.md states that it wins.
- `mobile-mcp` waits for F7, when there is an app to drive.
- `kotlin-lsp` 271.3588.0 installed with Homebrew (`JetBrains/utils/kotlin-lsp`). It bundles a JetBrains EULA (`kotlin-lsp --show-eula`), which may need accepting on first run.

---

## Update Rules (for the AI)

After completing a task in this feature:
1. Check off acceptance criteria boxes
2. Fill Started/Completed dates in task table and detail section
3. Set task Status to **Done**
4. Fill "Prompt Used" with the prompt summary
5. Add any notes about decisions or deviations
6. If ALL tasks are Done → set feature Status to **Done**, fill Completed date
7. Also update the index file (docs/FeatureTracker.md)
