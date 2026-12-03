# Detection replay fixtures

Copied unchanged from SleepCore (`Tests/SleepCoreTests/Fixtures/Replay`), where
they were recorded: four excerpts of one 37-minute iPhone recording (imitated
snoring, 2026-11-11), per-sample levels only, no audio. `DetectionReplayTest`
and `DetectionEngineTest` replay each `<name>.csv` and compare the transcript with
`<name>.golden.txt`, character for character.

The goldens pin what SleepCore's state machine decides; matching them here proves
the port decides the same. They are never re-recorded on Android: a change to
detection is made in SleepCore first, and its new goldens are copied here.
