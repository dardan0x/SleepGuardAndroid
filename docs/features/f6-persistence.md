# F6 — Persistence adapter

Finished nights are stored with Room 3 behind `NightRepository`, each with its summary so lists never read events. Clips are files in app-private storage behind `ClipFileStore`. The Room adapter passes the same contract as the fake.

## Files

| File | Purpose |
|------|---------|
| `adapter/persistence/…/PersistenceAdapters.kt` | The module's only public type: builds the database once and exposes `nights` and `clips` |
| `adapter/persistence/…/room/NightEntities.kt` | The `nights` and `night_events` tables (foreign key with cascade, index) and the night-with-events relation |
| `adapter/persistence/…/room/NightDao.kt` | Queries; replacing a night with its events in one transaction; deleting all or none |
| `adapter/persistence/…/room/NightDatabase.kt` | Room 3 database, version 1, schema exported |
| `adapter/persistence/…/room/NightMappers.kt`, `ValueCodecs.kt` | Records ↔ domain; bursts, gaps and stage segments in one column each |
| `adapter/persistence/…/room/RoomNightRepository.kt` | `NightRepository` over the DAO |
| `adapter/persistence/…/files/FileClipStore.kt` | `ClipFileStore` over `filesDir/clips`; plain file names only |
| `adapter/persistence/src/main/res/xml/`, `AndroidManifest.xml` | Clips excluded from cloud backup and device transfer; merged into the app |
| `adapter/persistence/schemas/` | The exported schema, version 1 |

## Edge cases

- **Score version:** each night's row stores `SleepScore.cacheVersion` of the config that scored its summary, so a later formula or config can find stale summaries. `save` takes it as an argument; `CommitNightUseCase` passes it.
- **A failed save changes nothing:** the night and its events are replaced in one transaction (tested by forcing a failure).
- **Deleting is all or none:** an unknown id fails the whole delete with `NightNotFoundException`. More than 999 ids in one call would hit SQLite's variable limit on API 30.
- **Clip names:** a path, `.`, `..` or a blank name is skipped, never followed; a missing clip is not an error.
- **Backup:** the database is backed up (the history survives a new phone); clips are not. A restored night without its clips shows without playback.
- **Times** are stored in milliseconds.
- **Tests ran Android 15** under Robolectric: its Android 16 and later need Java 21, and the build was on JDK 17. Since F4-T2 (JDK 21) they run the target SDK.

## Tasks completed

- F6-T1 — Persistence adapter (2026-12-03)
