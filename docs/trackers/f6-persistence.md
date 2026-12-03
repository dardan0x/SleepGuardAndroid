# F6 — Persistence adapter

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

Nights are stored with Room 3 behind `NightRepository`, with their summary beside them so lists never read events; clips are files in app-private storage behind `ClipFileStore`. The adapter passes the same contract as the fake.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F6-T1 | Persistence adapter | Adapter | In Progress | F5-T1 | :adapter:persistence | 2026-12-03 | — |

## Task Details

### F6-T1 — Persistence adapter

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md`, `security-and-privacy.md` |
| Status | In Progress |
| Started | 2026-12-03 |
| Completed | — |

**Acceptance Criteria:**
- [ ] Room 3 (`androidx.room3`), KSP, schema exported to `schemas/` and checked in
- [ ] Records, DAO and mappers `internal`; the module's public surface is one factory class
- [ ] Saving replaces a night and its events in one transaction; deleting is all or none
- [ ] `RoomNightRepositoryTest` passes `NightRepositoryContract` (Robolectric, in-memory database)
- [ ] Mapper round-trip tests (night, events, bursts, gaps, stages)
- [ ] `FileClipStore` refuses names that aren't plain file names; tested with a temporary folder
- [ ] Clips excluded from cloud backup (data extraction rules)

**Prompt Used:**
_(filled after task completion)_

**Notes:**
- **From F5:** the domain changed under the draft. The mappers must store `Night.sleepStages` (segments, not `StageStats`), `NightEventId`, and the event's confidence and spectral fields. Store `SleepScore.cacheVersion(config)` beside each summary, so a formula or config change can re-score stored nights. Run `NightRepositoryContract` against `RoomNightRepository`.
- **Drafted 2026-12-02, uncommitted, in `../SleepGuardAndroid-draft/` (moved out of the repo; copy back at the start of this task):** entities, DAO (transactions for replace and all-or-none delete), database, mappers with codecs for bursts and gaps, `RoomNightRepository`, `FileClipStore`, `PersistenceAdapters`. **Does not compile from clean:** Room 3's `@Relation` takes `parentColumns`/`entityColumns` arrays; `NightWithEvents` uses Room 2's `parentColumn`/`entityColumn` (KSP error, found in F1-T1 with `--rerun-tasks`; an earlier success was cached). Not yet written: the tests, the backup rules. Not yet run: KSP schema export check.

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
