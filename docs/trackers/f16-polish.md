# F16 — Polish pass

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P2 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-06 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

Every screen, in both brands, reads and works at large text sizes, on a small screen and with TalkBack. Cosmetic faults found along the way are fixed (the first known: "Weekly Avg" wraps in the briefing's stat card). No new behaviour.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F16-T1 | Layout and accessibility audit, with fixes | UI | In Progress | F15 | :core:designsystem, :feature:*, :app | 2026-12-06 | — |

## Task Details

### F16-T1 — Layout and accessibility audit, with fixes

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `coding-standards.md` |
| Status | In Progress |
| Started | 2026-12-06 |
| Completed | — |

**Acceptance Criteria:**
- [ ] Every screen and sheet, in both brands, at font scale 2.0: no clipped or overlapping text, scrolls where content no longer fits
- [ ] Every screen and sheet on a small screen (360 × 640 dp): the same
- [ ] TalkBack: labelled controls, decorative visuals hidden, touch targets ≥ 48 dp, headings marked; each fix covered by a Compose test
- [ ] "Weekly Avg" no longer wraps in the briefing's stat card at the default size
- [ ] Every brand variant assembles; `./gradlew check` green; emulator checked

**Prompt Used:**
_(filled after task completion)_

**Notes:**
- Owner (2026-12-06): F16 is a polish pass (chosen over release readiness, open decisions and a device test pass). One task unless the owner splits it.
- Each screen checked is listed here with what was found and fixed.
