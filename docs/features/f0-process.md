# F0 — Process and trackers

SleepGuardAndroid is built from local trackers: one task at a time, each on its own branch, verified before it is marked done, committed only when the owner says yes, and closed with a session fragment and a handover. No code; the process every later feature runs on.

## Files

| File | Purpose |
|------|---------|
| `docs/CODING_WORKFLOW.md` | The process: where state lives, session start, per task, feature done, session end (handover), Git, other repos, when to write an ADR |
| `docs/FeatureTracker.md` | Dashboard, features, activity log, active, blocked, up next, completed |
| `docs/Roadmap.md` | Milestones M0–M3, F0–F15, dependencies, the drafted code, out of scope |
| `docs/trackers/f0-process.md` … `f7-history-night-detail.md` | One tracker per tracked feature: summary, one task, acceptance criteria, notes |
| `docs/templates/FeatureTracker.md`, `feature-tracker-detail.md` | Templates for the tracker index and a feature tracker |
| `docs/sessions/README.md` | Fragment rules and template, ending with the handover |
| `scripts/compile-sessions.py` | Concatenates fragments into the git-ignored `docs/SESSION_SUMMARY.md`  |
| `.gitignore` | `docs/SESSION_SUMMARY.md` |

## Notes

- **Verify** means `./gradlew assemble` (every brand variant) and `./gradlew check` (format, detekt, source rules, tests, Lint); module boundaries are checked by Gradle itself.
- **ADRs** live in `docs/architecture/decision-records/`.
- **The iOS app** is a read-only reference; rules both platforms share are ported with their tests.

## Edge cases

- **Code drafted before the process existed:** kept uncommitted (the owner's decision), recorded in the Roadmap and in the F4–F6 trackers, reviewed in those tasks.
- **No commit yet:** the first commit, on `main`, waits for the owner's yes.

## Tasks completed

- F0-T1 — Process, trackers and roadmap (2026-12-02)
