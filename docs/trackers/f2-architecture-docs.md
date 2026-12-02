# F2 — Architecture docs and ADRs

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-02 |
| **Completed** | 2026-12-02 |
| **Feature Doc** | [f2-architecture-docs.md](../features/f2-architecture-docs.md) |

## Summary

The approved proposal becomes the reference a senior Android engineer can build from without guessing: one note per topic under `docs/architecture/`, and an ADR for every decision a reviewer would question.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F2-T1 | Architecture docs and ADRs | Docs | Done | F1-T1 | docs/architecture | 2026-12-02 | 2026-12-02 |

## Task Details

### F2-T1 — Architecture docs and ADRs

| Field | Value |
|-------|-------|
| Arch Ref | `docs/ARCHITECTURE_PLAN.md` (approved; kept local), `docs/RESEARCH.md` |
| Status | Done |
| Started | 2026-12-02 |
| Completed | 2026-12-02 |

**Acceptance Criteria:**
- [x] `INDEX.md`, `architecture-overview.md`, `modularization.md`, `domain-layer.md`, `data-layer.md`, `presentation-layer.md`, `navigation.md`, `dependency-injection.md`, `concurrency.md`, `testing-strategy.md`, `coding-standards.md`, `error-handling.md`, `android-platform-integration.md`, `security-and-privacy.md`, `brands.md`, `feature-template.md`, `rules.md` (review checklist)
- [x] `decision-records/`: one ADR per decision in the approved plan (context, decision, consequences with honest limits, alternatives)
- [x] Each note is understandable on its own, uses Android terms, and states which rule is enforced by what (compiler, Gradle, a check, review)
- [x] Code examples match the drafted code where it exists, or are marked as the intended shape
- [x] No contradiction with the approved plan; any change from it is an ADR

**Prompt Used:**
The owner merged F1 and answered the open decisions (manual DI, SleepGuard + Lite, minSdk 30, `com.dardan.sleepguard`); F2-T1 written from the approved plan; "go on" after review.

**Notes:**
- **Owner's decisions (2026-12-02), recorded as ADRs:** manual dependency injection now, Metro when its trigger is hit; brands SleepGuard and Lite as product flavors from F7; minSdk 30; application id `com.dardan.sleepguard`. The plan's other open items stand as recommended: detekt 2.0 alpha, Room 3, clips excluded from cloud backup and the database included; the classifier is decided at F9, the tooling list at F3.
- **Written:** 17 notes in `docs/architecture/` and 11 ADRs in `decision-records/` (with an index). Examples are taken from the drafted code where it exists; the rest is marked "intended shape" (F7).
- **Corrections against the plan, found while writing:** detekt has no per-file length rule, so the 200-line limit becomes a `checkSourceRules` rule (added to F4's criteria). No string-literal check exists for Compose: review only, Lint for XML. Explicit API in Android libraries is unverified under built-in Kotlin (F4 criterion).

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
