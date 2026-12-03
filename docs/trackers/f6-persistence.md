# F6 — Persistence adapter

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | 2026-12-03 |
| **Feature Doc** | [f6-persistence.md](../features/f6-persistence.md) |

## Summary

Nights are stored with Room 3 behind `NightRepository`, with their summary beside them so lists never read events; clips are files in app-private storage behind `ClipFileStore`. The adapter passes the same contract as the fake.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F6-T1 | Persistence adapter | Adapter | Done | F5-T1 | :adapter:persistence | 2026-12-03 | 2026-12-03 |

## Task Details

### F6-T1 — Persistence adapter

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md`, `security-and-privacy.md` |
| Status | Done |
| Started | 2026-12-03 |
| Completed | 2026-12-03 |

**Acceptance Criteria:**
- [x] Room 3 (`androidx.room3`), KSP, schema exported to `schemas/` and checked in
- [x] Records, DAO and mappers `internal`; the module's public surface is one factory class
- [x] Saving replaces a night and its events in one transaction; deleting is all or none
- [x] `RoomNightRepositoryTest` passes `NightRepositoryContract` (Robolectric, in-memory database)
- [x] Mapper round-trip tests (night, events, bursts, gaps, stages)
- [x] `FileClipStore` refuses names that aren't plain file names; tested with a temporary folder
- [x] Clips excluded from cloud backup (data extraction rules)

**Prompt Used:**
"continue": bring the drafted persistence adapter back, fix Room 3's `@Relation`, follow F5's domain changes, run the repository contract against Room, write the tests and the backup rules.

**Notes:**
- **Done in F6:**
  - `NightRepository.save` takes the score version, as on iOS; `CommitNightUseCase` passes `SleepScore.cacheVersion(config)`.
  - The repository contract (7 tests) runs against Room on an in-memory database. A failed save leaves the stored night unchanged, and the test fails without `@Transaction` (checked).
  - Backup rules are in the adapter's manifest, merged into the app's. CI fails when the exported Room schema isn't committed.
- **Deviation:** Robolectric runs SDK 35, not 36. Robolectric 4.18.1 needs Java 21 for SDK 36 and later, and the build is on JDK 17. `robolectricSdk` in the catalog, applied as `testOptions.targetSdk`. Whether to move the build to JDK 21 is the owner's call.
- **Known limits:** deleting more than 999 nights in one call would hit SQLite's variable limit on API 30. Times are stored in milliseconds.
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
