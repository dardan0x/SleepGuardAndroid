# SleepGuardAndroid — Feature Tracker

> Updated by the AI after every task. This is the source of truth for project state.

Last updated: 2026-12-02

---

## Dashboard

| Metric | Count |
|--------|-------|
| Features (tracked) | 8 |
| Done | 1 |
| In Progress | 0 |
| In Review | 1 |
| Backlog | 6 |
| Blocked | 0 |
| — | — |
| Total Tasks | 8 |
| Tasks Done | 1 |
| Tasks In Review | 1 |
| Tasks Blocked | 0 |
| Tasks Backlog | 6 |
| — | — |
| **Progress** | **13%** |

F8–F15 are planned in `Roadmap.md`; they get trackers and enter the counts when each is planned.

## Features

| ID | Feature | Priority | Status | Tasks | Progress | File |
|----|---------|----------|--------|-------|----------|------|
| F0 | Process and trackers | P0 | Done | 1/1 | ██████████ 100% | [tracker](trackers/f0-process.md) |
| F1 | Research and architecture proposal | P0 | In Review | 0/1 | █████████░ 90% | [tracker](trackers/f1-architecture-proposal.md) |
| F2 | Architecture docs and ADRs | P0 | Backlog | 0/1 | ░░░░░░░░░░ 0% | [tracker](trackers/f2-architecture-docs.md) |
| F3 | AGENTS.md / CLAUDE.md and Claude Code tooling | P0 | Backlog | 0/1 | ░░░░░░░░░░ 0% | [tracker](trackers/f3-agent-rules.md) |
| F4 | Build foundation | P0 | Backlog (drafted) | 0/1 | ░░░░░░░░░░ 0% | [tracker](trackers/f4-build-foundation.md) |
| F5 | Domain | P0 | Backlog (drafted) | 0/1 | ░░░░░░░░░░ 0% | [tracker](trackers/f5-domain.md) |
| F6 | Persistence adapter | P0 | Backlog (drafted) | 0/1 | ░░░░░░░░░░ 0% | [tracker](trackers/f6-persistence.md) |
| F7 | History → Night detail | P0 | Backlog | 0/1 | ░░░░░░░░░░ 0% | [tracker](trackers/f7-history-night-detail.md) |

## Activity Log

_Most recent first. The AI appends here after every task._

| Date | Task | Action | Notes |
|------|------|--------|-------|
| 2026-12-02 | F1-T1 | In Review | `ARCHITECTURE_PLAN.md` and `RESEARCH.md` written; 11 decisions for the owner (§ R). Draft re-run from clean: domain 28/28 pass, persistence adapter fails Room 3 KSP (recorded in F6) |
| 2026-12-02 | F1-T1 | Started | Research done this sitting (iOS project, versions, reference repos, Claude tooling); writing it up |
| 2026-12-02 | F0-T1 | Completed | Process set up: workflow, templates, tracker, roadmap, session log. Uncommitted |
| 2026-12-02 | — | Note | Foundation code drafted before the switch to this process; kept uncommitted for F4–F6 (owner's decision) |

## Currently Active

| Task | Feature | Started | Assignee |
|------|---------|---------|----------|
| F1-T1 | Research and architecture proposal (in review) | 2026-12-02 | Owner |

## Blocked

| Task | Feature | Blocker | Since |
|------|---------|---------|-------|
| F2-T1 | Architecture docs and ADRs | The owner's approval of `ARCHITECTURE_PLAN.md` (F1-T1) | 2026-12-02 |

## Up Next

_Unblocked tasks in priority order. The AI updates this after every task._

| Task | Feature | Priority | Why Ready |
|------|---------|----------|-----------|
| F1-T1 | Research and architecture proposal | P0 | The owner's review and approval (`ARCHITECTURE_PLAN.md` § R) |
| F2-T1 | Architecture docs and ADRs | P0 | Once F1 is approved |

## Completed (last 10)

| Task | Feature | Completed | Duration |
|------|---------|-----------|----------|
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
