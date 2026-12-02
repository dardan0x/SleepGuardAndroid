---
name: session-handover
description: Use at the end of every SleepGuardAndroid task (before asking the owner to approve), when the owner says "go on" after a handover, and at the end of every working session. Writes the handover, updates trackers and the resume point, and on "go on" commits and merges the task branch into the feature branch.
---

# Session handover

The project runs from local trackers, one task at a time. `docs/FeatureTracker.md`'s **Resume point** must always say where work stands, so that "continue" in a fresh session can pick it up.

## When a task is built and verified (step `awaiting-approval`)

1. Tick the acceptance criteria you have seen hold, in `docs/trackers/f#-*.md`. Note anything that couldn't be verified.
2. Set the resume point: step `awaiting-approval`, with the next action ("Owner reviews F#-T#. On go on: …").
3. Give the owner the handover:
   - files changed, one line each;
   - what was verified, and what wasn't;
   - decisions needed;
   - the commit message (`F#-T# — Short description` plus bullets, no AI attribution).
4. Commit nothing. Stop and wait.

## On the owner's "go on"

1. Update the feature tracker: task Done, dates, "Prompt Used", notes (decisions, deviations, anything left out).
2. Update `docs/FeatureTracker.md`:
   - dashboard counts and progress;
   - the features table and the activity log;
   - currently active, up next and completed.
3. Set the resume point to the next task (`building`), or to `awaiting-github-merge` when the feature is done.
4. When the feature is done:
   - write `docs/features/f#-name.md`;
   - update `docs/Roadmap.md`.
5. Write `docs/sessions/YYYY-MM-DD-slug.md` from the template in `docs/sessions/README.md`.
6. Check the staged files: nothing git-ignored, nothing the owner has asked to keep out of the public repository.
7. Commit on the task branch, then merge it into the feature branch:
   `git switch feature/f#-name && git merge --no-ff feature/f#/t#-…`
8. Delete the task branch, then push the feature branch.
9. If the feature is done, tell the owner it is ready for a pull request into `main`.

## Never

- Commit before "go on".
- Push to `main`, open or merge a pull request, force-push, or delete a pushed branch, unless the owner asks.
- Stage `docs/architecture/`, `docs/CODING_WORKFLOW.md` or `docs/ARCHITECTURE_PLAN.md`. They are local-only.
