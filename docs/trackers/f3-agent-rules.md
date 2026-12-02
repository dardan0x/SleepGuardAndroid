# F3 — AGENTS.md / CLAUDE.md and Claude Code tooling

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-02 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

The working rules for people and agents, short and authoritative, pointing at the architecture notes for the reasoning; and the Claude Code environment chosen in F1 (skills, plugins, project settings), installed and checked.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F3-T1 | AGENTS.md / CLAUDE.md and Claude Code tooling | Docs | In Progress | F2-T1 | root, .claude | 2026-12-02 | — |

## Task Details

### F3-T1 — AGENTS.md / CLAUDE.md and Claude Code tooling

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/`, `docs/RESEARCH.md` (tooling) |
| Status | In Progress |
| Started | 2026-12-02 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `AGENTS.md` with `CLAUDE.md` an exact copy (AGENTS.md wins), as on iOS
- [ ] Every generic rule of the iOS CLAUDE.md kept; every iOS-specific rule replaced by its Android equivalent or dropped with a reason (listed in the session fragment)
- [ ] Sections: overview, stack, principles, module boundaries, domain, data, screens (MVVM/UDF, Compose), navigation, DI, concurrency, error handling, testing, quality, brands, workflow and trackers, build and report, never-do list, architecture reference table
- [ ] Each rule says how it is enforced, or links the note that explains it
- [ ] The skills and plugins chosen in F1 installed at project scope and listed with their responsibility; project-specific skills written if F1 chose any
- [ ] Short enough to read in one sitting (detail lives in `docs/architecture`)

**Prompt Used:**
_(filled after task completion)_

**Notes:**
_(decisions, issues, deviations)_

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
