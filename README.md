# SleepGuardAndroid

> Your bedside sleep lab, on Android. SleepGuard listens while you sleep, detects and records snoring and sleep talking, then scores your night and shows how your sleep trends over time.

**Detection runs on the device.** The sound classifier (YAMNet on LiteRT) ships inside the app, and recordings stay in its private storage. No accounts, no analytics, no server that receives your audio. [What uses the network](#privacy).

**The same product, built natively for Android.** This is the Android sibling of [SleepGuard](https://github.com/dardan0x/SleepGuard) (SwiftUI) and [SleepGuardUIKitWay](https://github.com/dardan0x/SleepGuardUIKitWay) (UIKit). It's written in Kotlin and Jetpack Compose on a **hexagonal core**, and ships **two white-label apps** from one codebase. The night's rules are ported from the iOS apps' shared `SleepCore`, together with its tests and expected values. [How parity works](#parity-with-ios).

![Platform](https://img.shields.io/badge/platform-Android%2011%2B-3DDC84)
![Language](https://img.shields.io/badge/Kotlin-2.5-7F52FF)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%C2%B7%20Material%203-4285F4)
![Architecture](https://img.shields.io/badge/architecture-hexagonal%20%C2%B7%20MVVM-green)
![Detection](https://img.shields.io/badge/detection-on--device-brightgreen)

<p align="center">
  <img src="docs/screenshots/screenshot-1.png" width="16%" alt="Start a night" />
  <img src="docs/screenshots/screenshot-2.png" width="16%" alt="Statistics with the sleep score" />
  <img src="docs/screenshots/screenshot-3.png" width="16%" alt="Last 7 Nights" />
  <img src="docs/screenshots/screenshot-4.png" width="16%" alt="Calendar month view" />
  <img src="docs/screenshots/screenshot-5.png" width="16%" alt="Night detail with its events" />
  <img src="docs/screenshots/screenshot-6.png" width="16%" alt="Snore Interrupter settings" />
</p>

---

## What it does

Start a night, put the phone on the nightstand, and it listens. In the morning you get a sleep score, a list of what happened, and a clip of each event to play back.

| | Feature | What it does |
|---|---|---|
| 🌙 | **Overnight recording** | A bedside clock with a live level. A `microphone` foreground service keeps recording with the screen off, and a night cut short by a crash is offered again at the next launch. |
| 🔊 | **Snore and sleep-talk detection** | Classifies **snoring** (quiet · light · loud · epic) and, optionally, **sleep talking**, from YAMNet's confidence and the sound level. Three sensitivity presets. |
| 📊 | **Sleep score** | 0–100, from snoring time, events per hour, intensity, sleep talking, duration and, when available, sleep stages. |
| 🎧 | **Playback** | A clip per event with its waveform, events in sequence, and optional enhanced audio. |
| 📈 | **Statistics** | Dashboard, trends, calendar and Last 7 Nights. |
| ⌚ | **Health Connect** | Writes nights and reads a wearable's sleep stages, which rescore the night. |
| 🎵 | **Snore Interrupter** | Plays a built-in sound, or one you record, when snoring starts. The microphone pauses while it plays. |
| ☀️ | **Morning briefing** | A recap against your recent average, with a short lifestyle survey and an optional profile. |
| 📄 | **Report and sharing** | A PDF report of the night, and clip sharing through Android's share sheet. |
| ⏰ | **Delayed start** | Waits 15 minutes to 1 hour, so falling asleep isn't recorded. |
| 🗂️ | **Storage limits** | Removes the oldest clips by total size or age. The nights and their scores stay. |

### Brands

| Brand | Application id | Theme | Health Connect | Snore Interrupter |
|---|---|---|:---:|:---:|
| **SleepGuard** | `com.dardan.sleepguard` | SleepGuard's black and blue | ✓ | ✓ |
| **SleepGuard Lite** | `com.dardan.sleepguard.lite` | Teal | – | – |

A brand is one product flavor and one folder, `app/src/<brand>/`. Its `BrandConfiguration` has no default values, so a brand that misses a field doesn't compile. A brand without a capability passes `null` and **doesn't link its adapter**: Lite contains no Health Connect code and none of the Interrupter's sounds. There is no `if (brand == …)` anywhere.

---

## How detection works

```
AudioRecord, 16 kHz mono ──► level (RMS + peak dB) + YAMNet snore / speech confidence (every 0.5 s)
      │
      ▼  SampleDecimator: exactly 20 Hz
LiveSampleClassifier ──► none · quiet · light · loud · epic, and speech or not
      │
      ▼  one ordered Channel, read by one coroutine (DetectionEngine)
DetectionStateMachine: sustained ≥ 75 ms to start · 10 s of silence to close · false-positive filters
      │
      ▼
NightEvent (intensity, duration, levels) ──► a compressed clip per event
```

- **Events** merge breathing pauses of up to 10 s, so one spell of snoring is one event, not fifty.
- **Everything that changes detection state goes through one channel:** samples, melody start and stop, interruptions, settings and the end of the night. Clip compression and checkpoints run beside it and can't hold it up.
- **A phone call** silences the microphone on Android rather than stopping it. The silenced span is stored as a gap and left out of the score.
- **The draft night is checkpointed** at least every two minutes.

**The sleep score** starts at 100 and subtracts capped penalties. The coefficients are product heuristics, not a clinical measure. They're all in [`SleepScoreConfig.kt`](core/domain/src/main/kotlin/com/dardan/sleepguard/core/domain/rules/SleepScoreConfig.kt). The model's source, licence and checksum are in [`MODEL.md`](adapter/audio/MODEL.md).

---

## Architecture: a hexagonal core inside a Compose app

### Why hexagonal

One night touches the microphone, a classifier, the file system, a database, Health Connect and an audio player. Three needs made ports and adapters a good fit:

- **The riskiest code must be testable without a device.** Recording, recovering, saving and scoring a night run on the plain JVM, against fakes.
- **Brands differ in infrastructure, not behaviour.** With a `HealthStore` port, "no Health Connect" is a `null` in the composition root.
- **Frameworks are details.** Room, LiteRT, Media3, Health Connect and Firebase are each wrapped by an adapter. Replacing one doesn't reach the domain or the screens.

### The modules

An arrow means "depends on":

```mermaid
graph TD
  App[":app<br/>brands, AppGraph, navigation, recording service"]
  Features[":feature:*<br/>11 screen modules"]
  Adapters[":adapter:*<br/>6 framework modules"]
  Design[":core:designsystem<br/>theme, components"]
  Domain[":core:domain<br/>entities, rules, ports, use cases"]
  Testing[":core:testing<br/>fakes, contracts (tests only)"]

  App --> Features
  App --> Adapters
  App --> Design
  App --> Domain
  Features --> Design
  Features --> Domain
  Adapters --> Domain
  Testing --> Domain
```

Features and adapters never see each other. They meet at the ports in `:core:domain`, and `:app` connects them.

| Layer | Module | Responsibility | Must not |
|---|---|---|---|
| Domain | `:core:domain` | Entities, the night's rules, detection, the recording session, 16 ports, 7 use cases. Pure Kotlin and coroutines | Know Android, storage, DI, navigation or brands |
| Adapters | `:adapter:persistence` | Nights in Room 3, settings and profile in DataStore, clips and the checkpoint in files | Let a Room type cross a port |
| | `:adapter:audio` | Capture, YAMNet on LiteRT, clip compression, Media3 playback, waveforms | |
| | `:adapter:health` | Health Connect: nights out, sleep stages in | Be linked by Lite |
| | `:adapter:melodies` | The Snore Interrupter's sounds, player and recorder | Be linked by Lite |
| | `:adapter:report` | The night's PDF report | |
| | `:adapter:remoteconfig` | Firebase Remote Config, or built-in values without it | |
| Design | `:core:designsystem` | `SleepGuardTheme` from a brand's `Palette`; components that take plain values | Know the domain |
| Features | `:feature:*` | `history` · `nightdetail` · `statistics` · `recording` · `onboarding` · `settings` · `profile` · `briefing` · `learn` · `update` · `debugconfig` (debug builds only) | Navigate, or depend on another feature or an adapter |
| App | `:app` | `AppGraph` (the composition root), `AppNavigator`, deep links, `RecordingService`, the brands | Be imported by anything |
| Tests | `:core:testing` | A fake for every port, contracts for the stateful ones | Reach production code |

### How the pieces interact

| Contract | Direction | Defined in | Implemented by |
|---|---|---|---|
| **Port** | domain → infrastructure | `:core:domain` (`NightRepository`, `AudioCapture`, `HealthStore`, …) | Adapters |
| **Use case** | screen → domain | `:core:domain` (`CommitNightUseCase`, `DeleteNightsUseCase`, …) | Itself, composed from ports |
| **`UiState` and intents** | ViewModel ↔ screen | Each feature | Its ViewModel |
| **Outward lambdas** | screen → app | Each feature's `…Route` | `:app`, as `AppNavigator` calls |

Opening a night from History uses all of them:

```
HistoryScreen ── onOpenNight(id) ──► AppNavigator.openNight(id) ──► pushes NightDetailKey
                                                                          │
                              AppNavDisplay's entry builds the ViewModel from AppGraph
                                                                          ▼
NightDetailViewModel ──► LoadNightDetailUseCase ──► NightRepository ──► RoomNightRepository
                     └─► AddHealthStagesUseCase ──► HealthStore ──► Health Connect, or none (Lite)
```

**A use case exists only when it applies a policy or coordinates ports.** A plain read uses the port directly. This one earns its place through the order of its steps:

```kotlin
public class DeleteNightsUseCase(private val nights: NightRepository, private val clips: ClipFileStore) {
    public suspend operator fun invoke(ids: List<NightId>) {
        val clipNames = ids.flatMap { id -> nights.night(id).events.mapNotNull { it.clipFileName } }
        nights.delete(ids)
        clips.remove(clipNames)
    }
}
```

If deleting the records fails, every night keeps its clips. If removing the clips fails, what's left is unused files, never a night that points at missing audio.

### Patterns used throughout

- **One `StateFlow<…UiState>` per ViewModel.** Alerts and results are part of the state, so features have no event channels.
- **Route + Screen.** The route collects state and wires intents. The screen is stateless, so it's previewed and tested alone.
- **Navigation 3, only in `:app`.** Each tab has its own back stack. `AppNavigator` is a plain class holding every navigation decision, tested on ordinary lists.
- **Constructor injection, no DI framework.** `AppGraph` is one readable file of wiring.
- **The night belongs to the process, not a screen.** `RecordingService` runs `NightRecorder`, and screens observe it.
- **Every coroutine has an owner, and dispatchers are injected.** Only `:app` names `Dispatchers.IO` or `Default`.
- **Summaries are stored with their night,** so lists never load events.
- **Remote config is held during a night,** so nothing changes under a recording.

**Costs, stated plainly:** more modules and files than a single-module app, a mapping in each adapter, and a composition root maintained by hand.

---

## Parity with iOS

The iOS apps share their rules through the Swift package [SleepGuardShared](https://github.com/dardan0x/SleepGuardShared). Android can't link it, so the rules are **ported to Kotlin, with their tests**:

| What | How it's pinned |
|---|---|
| **Detection** | Four replay fixtures copied from `SleepCore`. The Kotlin state machine's transcript must match the Swift goldens character for character |
| **Sleep score** | The same golden night scores 81 on both platforms, with the same formula version |
| **Night rules** | Episodes, snoring time, statistics, briefing, storage plan and report content, ported with their expected values |

A failing ported test is a bug in the port, and its expected values are never edited to pass.

**Where the platforms differ:** iOS classifies sound with Apple's `SoundAnalysis`, Android with YAMNet. The rules make the same decisions from the same samples, but the two classifiers can score the same sound differently.

**The cost** of porting over sharing is that a rule change is made twice: first in `SleepCore`, then here with its new goldens.

---

## Privacy

- **Audio is analysed on the phone.** Clips live in app-private storage and leave only when you share one.
- **The network is used by Firebase Remote Config only.** It fetches feature flags, tabs and update prompts, and sends Firebase's installation ID. It sends no audio, nights, health data or profile. Lite has no Firebase project yet and runs on built-in values.
- **Android's own backup** includes the nights database, so your history can move to a new phone. Clips, recorded sounds and the profile are excluded.
- **Health Connect is opt-in,** and only in SleepGuard.
- **Permissions are asked for in context.** Without the microphone the app still works, but can't record.

---

## Enforced boundaries

The architecture is checked by the build, not by convention:

| Rule | Checked by |
|---|---|
| A module depends only on what its layer allows; a new kind of module needs a rule first | [`ModuleRules.kt`](build-logic/convention/src/main/kotlin/sleepguard/ModuleRules.kt), while Gradle configures |
| Features don't navigate or use event streams; ViewModels import no Compose or `Context` | [`SourceRules.kt`](build-logic/convention/src/main/kotlin/sleepguard/SourceRules.kt) (`checkSourceRules`) |
| No `GlobalScope`, `runBlocking`, `println` or suppressed unchecked casts; no hard-coded dispatchers below `:app` | `checkSourceRules` |
| A production Kotlin file has at most 200 lines | `checkSourceRules` |
| Debug Config never ships in a release build | A check on R8's mapping file |
| Formatting, static analysis, Android Lint; warnings are errors | Spotless + ktlint, detekt, Lint |
| Room's exported schema is committed | CI |

[CI](.github/workflows/ci.yml) runs `assemble check` for every brand, debug and release, on pushes to `main` and feature branches and on pull requests.

---

## Testing

**905 tests run without a device or emulator**, on the JVM and Robolectric:

| Level | Tested against | Examples | Tests |
|---|---|---|---:|
| **Domain** | Fakes, virtual time | Score and detection goldens, the recording session, interruptions, checkpoints, save and delete order | 341 |
| **Fakes** (`:core:testing`) | The port contracts | Each stateful fake behaves as its contract says | 41 |
| **Adapters** | Real infrastructure, isolated: in-memory Room, temporary folders | The same contracts, mappers, backup rules, YAMNet's labels, the PDF's layout | 120 |
| **Features** | ViewModels with fakes; Compose screens under Robolectric | Each state renders, clicks call intents, semantics, large text | 278 |
| **App** | The real app on fakes, once per brand | Navigation, deep links, every ViewModel factory, the manifest, each brand's capabilities | 55 × 2 |
| **Build logic** | – | The module and source rules themselves | 15 |

There are **fakes and no mocks**. A stateful port has a contract, an abstract test class that both the fake and the real adapter extend, so a fake can't drift from what it stands in for.

```kotlin
@Test
fun `a failed delete keeps every clip`() = runTest {
    assertFailsWith<NightNotFoundException> { deleteNights(listOf(withClips.id, NightId("missing"))) }

    assertEquals(emptyList(), clips.removed)
    assertEquals(withClips.id, nights.night(withClips.id).id)
}
```

---

## Getting started

**Requirements**

- JDK 21. Gradle won't start without it. If it isn't found (Homebrew's `openjdk@21`, for example), add its path to `org.gradle.java.installations.paths` in `~/.gradle/gradle.properties`
- Android SDK Platform 37.2, with its location in `local.properties` or `ANDROID_HOME`
- A device or emulator with Android 11 (API 30) or later; a physical phone for a real night

**Build and run**

```bash
./gradlew :app:installSleepguardDebug   # SleepGuard
./gradlew :app:installLiteDebug         # SleepGuard Lite

./gradlew assemble                      # every brand, debug and release
./gradlew check                         # formatting, static analysis, boundaries, tests, Lint
./gradlew spotlessApply                 # fix formatting
```

Or open the folder in Android Studio and choose a build variant (`sleepguardDebug`, `liteDebug`).

> [!TIP]
> Debug builds fill an empty history with 12 sample nights. They can also listen to a WAV file instead of the microphone, to try detection on an emulator: see [Testing detection on an emulator](docs/emulator-audio.md).

**Deep links:** `sleepguard://night/<id>`, `sleepguard://last7nights` and `sleepguard://start` (Lite: `sleepguardlite://`). A link never starts recording by itself.

**Where to look first**

1. [`core/domain/…/usecase`](core/domain/src/main/kotlin/com/dardan/sleepguard/core/domain/usecase) and [`…/port`](core/domain/src/main/kotlin/com/dardan/sleepguard/core/domain/port): what the app does, and what it needs.
2. [`feature/history`](feature/history/src/main/kotlin/com/dardan/sleepguard/feature/history): a small, complete feature.
3. [`AppGraph.kt`](app/src/main/kotlin/com/dardan/sleepguard/AppGraph.kt) and [`AppNavigator.kt`](app/src/main/kotlin/com/dardan/sleepguard/navigation/AppNavigator.kt): how it's wired, and every navigation decision.
4. [`app/src/lite`](app/src/lite): everything a brand is.

## Project structure

```
SleepGuardAndroid/
├── app/                 # The apps: composition root, navigation, recording service
│   └── src/
│       ├── main/        #   shared by every brand
│       ├── sleepguard/  #   SleepGuard: Brand.kt, resources
│       └── lite/        #   SleepGuard Lite: Brand.kt, resources
├── core/                # domain · designsystem · testing
├── adapter/             # persistence · audio · health · melodies · report · remoteconfig
├── feature/             # 11 screen modules
├── build-logic/         # Convention plugins, module and source rules
├── config/detekt/       # Static analysis rules
├── gradle/              # Version catalog (the only place versions live), wrapper
└── docs/                # Roadmap, feature docs, trackers, session notes
```

## Tech stack

| Area | Used |
|---|---|
| Language and build | Kotlin 2.5, Gradle with convention plugins, AGP 9.5, R8 |
| UI | Jetpack Compose, Material 3, Navigation 3, Lifecycle |
| Async | Coroutines, Flow |
| Storage | Room 3, DataStore |
| Audio | `AudioRecord`, LiteRT (YAMNet), Media3 |
| Platform | Health Connect, Firebase Remote Config, Custom Tabs |
| Tests and quality | JUnit 4, Robolectric, Turbine, Spotless, ktlint, detekt, Android Lint |

Exact versions are in [`libs.versions.toml`](gradle/libs.versions.toml).

## Status

All planned features (F0–F17) are built: see the [roadmap](docs/Roadmap.md) and the [feature tracker](docs/FeatureTracker.md). The app is at 0.1.0 and not released.

**Still to verify on real hardware:** a full night on a phone, detection and the Snore Interrupter with real snoring, sleep stages from a real wearable, Health Connect on Android 11–13, and a full TalkBack pass.

**Still to set up:** a release signing key (release builds use the debug key) and a Firebase project for Lite.

**Out of scope for now:** Wear OS, widgets, cloud sync and analytics.

[`AGENTS.md`](AGENTS.md) (mirrored as `CLAUDE.md`) holds the working rules for people and AI agents.
