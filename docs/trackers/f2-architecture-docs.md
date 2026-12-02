# F2 — Architecture docs and ADRs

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

The approved proposal becomes the reference a senior Android engineer can build from without guessing: one note per topic under `docs/architecture/`, and an ADR for every decision a reviewer would question.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F2-T1 | Architecture docs and ADRs | Docs | In Progress | F1-T1 | docs/architecture | 2026-12-02 | — |

## Task Details

### F2-T1 — Architecture docs and ADRs

| Field | Value |
|-------|-------|
| Arch Ref | `docs/ARCHITECTURE_PLAN.md` (approved; kept local), `docs/RESEARCH.md` |
| Status | In Progress |
| Started | 2026-12-02 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `INDEX.md`, `architecture-overview.md`, `modularization.md`, `domain-layer.md`, `data-layer.md`, `presentation-layer.md`, `navigation.md`, `dependency-injection.md`, `concurrency.md`, `testing-strategy.md`, `coding-standards.md`, `error-handling.md`, `android-platform-integration.md`, `security-and-privacy.md`, `brands.md`, `feature-template.md`, `rules.md` (review checklist)
- [ ] `decision-records/`: one ADR per decision in the approved plan (context, decision, consequences with honest limits, alternatives)
- [ ] Each note is understandable on its own, uses Android terms, and states which rule is enforced by what (compiler, Gradle, a check, review)
- [ ] Code examples match the drafted code where it exists, or are marked as the intended shape
- [ ] No contradiction with the approved plan; any change from it is an ADR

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
