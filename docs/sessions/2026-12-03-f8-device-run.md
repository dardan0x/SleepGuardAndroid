---
date: 2026-12-03
feature: F8
branch: feature/f8/t2-device-fixes
title: First device run
---

### Completed
- Owner answered F8's open questions: emulator yes, JDK 21 yes, tabs stay fixed until brands differ.
- Android 16 emulator set up (`SleepGuard_API36`, Pixel 8 profile, arm64); both brands installed and walked.
- **F8-T2:** two problems from that run fixed.

### Technical Details
- **Deep links:** the intent filter named only `android:host="night"`, so Android never delivered `last7nights`. It now lists both hosts. `MainActivityTest` started the Activity with an explicit class, which skips intent resolution; the new test resolves each link through `PackageManager.queryIntentActivities`, as Android does. Verified: it fails on the old manifest.
- **Calendar counts:** `CenteredStatTile` (value over a 10 sp label, centred) replaces `StatCard` in the three-up row, as iOS's `CenteredStatTile`; "LOUD NIGHTS" no longer wraps.
- **Not an app fault:** on first boot the system reported SleepGuard not responding while Play Services and the input service stalled; SleepGuard's main thread was idle in the trace.
- **JDK 21:** installed through Homebrew (`openjdk@21`). Gradle's toolchain detection does not find it, so the switch will need the build to point at it; planned on its own.

### Files Changed
| File | What Changed |
|------|--------------|
| `app/src/main/AndroidManifest.xml` | Accepts `night` and `last7nights` |
| `app/src/test/.../MainActivityTest.kt` | Every parsed link resolves to `MainActivity` |
| `core/designsystem/.../CenteredStatTile.kt` | New: a centred count over its label |
| `feature/statistics/.../CalendarScreen.kt` | Uses it for the month's counts |
| Trackers, roadmap, feature doc | F8-T2 Done; decisions recorded |

### Build Status
- `./gradlew assemble check` passes; Activity tests 3 per brand.
- Emulator: dashboard, Trends, Calendar, Last 7 Nights, Sessions and tab switching on SleepGuard; Lite's `last7nights` link opens Last 7 Nights over the dashboard in its theme.
- Not run: the night detail on the emulator, release builds, a physical phone.

### Next Session
- Owner merges `feature/f8-statistics` → `main`.
- Plan JDK 21 (toolchain, CI, Robolectric on Android 16), then F9.
