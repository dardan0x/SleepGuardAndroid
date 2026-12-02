# F0 — Process and trackers

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-02 |
| **Completed** | 2026-12-02 |
| **Feature Doc** | [f0-process.md](../features/f0-process.md) |

## Summary

The project works from local trackers: features and tasks, one task at a time, a session fragment and a handover after every sitting, a branch per task, and the owner's approval before every commit.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F0-T1 | Process, trackers and roadmap | Docs | Done | — | docs | 2026-12-02 | 2026-12-02 |

## Task Details

### F0-T1 — Process, trackers and roadmap

| Field | Value |
|-------|-------|
| Arch Ref | — |
| Status | Done |
| Started | 2026-12-02 |
| Completed | 2026-12-02 |

**Acceptance Criteria:**
- [x] `docs/CODING_WORKFLOW.md`: the process, with Gradle verification commands and a Git section (branch per task, commit only on the owner's yes)
- [x] `docs/FeatureTracker.md` and `docs/Roadmap.md` list every feature (F0–F7 tracked, F8–F15 planned)
- [x] One tracker per tracked feature, from the template, each a single task with acceptance criteria
- [x] `docs/templates/` (tracker index and feature tracker) and `docs/sessions/README.md` (fragment template with the handover)
- [x] `scripts/compile-sessions.py` copied; `docs/SESSION_SUMMARY.md` git-ignored
- [x] The code drafted before the switch is recorded (Roadmap, F4–F6 notes), not committed

**Prompt Used:**
Work one task at a time from feature trackers, with session logs, handovers and a branch per task.

**Notes:**
- One task per feature, the owner's standing preference. Product features F8–F15 get their tracker when each is planned, so they aren't specified ahead of the architecture.
- ADRs live in `docs/architecture/decision-records/`.
- The repository has no commit yet. The first commit (on `main`) needs the owner's yes; see the session's open questions.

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
