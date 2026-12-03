# F4 — Build foundation

The Gradle build every later feature stands on: a pinned toolchain, one version catalog, a convention plugin per kind of module, and checks that fail the build when a rule is broken.

## Files

| File | Purpose |
|------|---------|
| `gradlew`, `gradlew.bat`, `gradle/wrapper/` | Gradle 9.9.3, distribution and wrapper jar matching Gradle's published SHA-256 |
| `gradle/gradle-daemon-jvm.properties` | Gradle runs on JDK 21; without one installed and detectable it doesn't start (no download) |
| `gradle/libs.versions.toml` | Every version, verified on a stated date |
| `gradle.properties` | Build cache, parallel build, configuration cache |
| `settings.gradle.kts` | Repositories, `build-logic`, the version catalog. No modules yet: they arrive with their code (F5–F7) |
| `build.gradle.kts` | Plugins declared once; Spotless for the build code; `check` also runs `build-logic`'s tests |
| `build-logic/convention/…/ConventionPlugins.kt` | One plugin per kind of module: JVM library, Android library (plus Compose), feature, application |
| `build-logic/convention/…/ProjectConfiguration.kt` | SDK levels, Kotlin settings (explicit API, warnings as errors), Lint as errors, test libraries, Spotless and detekt |
| `build-logic/convention/…/ModuleRules.kt` | Which module may depend on which; checked while Gradle configures |
| `build-logic/convention/…/SourceRules.kt` | `checkSourceRules`: forbidden lines per kind of module, and at most 200 lines per production file |
| `build-logic/convention/src/test/` | Unit tests of the module rules, the source rules and the file-length limit |
| `config/detekt/detekt.yml` | Deviations from detekt 2.0's defaults, each with its reason |
| `.editorconfig` | ktlint style |
| `.github/workflows/ci.yml` | Java 21; wrapper validation, `help`, `assemble check` on pushes and pull requests |

## What fails the build

| Broken rule | Where it fails |
|---|---|
| A forbidden module dependency, or a module without a row in `ModuleRules.kt` | Configuration (`help`, any task) |
| A public declaration without a visibility modifier (libraries) | Kotlin compile |
| Any Kotlin warning | Kotlin compile |
| No JDK 21 detectable | Gradle start (daemon JVM criteria) |
| A source rule (`GlobalScope`, `runBlocking`, dispatchers below `:app`, navigation or event streams in features, …) | `checkSourceRules` |
| A production file over 200 lines | `checkSourceRules` |
| A detekt finding | `detekt` |
| A Lint warning or error | `lint` |
| Formatting | `spotlessCheck` |

Each was proved with a deliberate violation (tracker notes).

## Edge cases

- **compileSdk is 37.2, targetSdk 36:** the Compose BOM and androidx.core releases in the catalog require compileSdk 37.1 or later. targetSdk, which opts into behaviour changes, did not move (ADR 0011).
- **JDK 21, bytecode 17 (F4-T2):** Robolectric runs the target SDK, which needs Java 21 from Android 16; compiled code stays at Java 17. Homebrew's `openjdk@21` is found only through `org.gradle.java.installations.paths` in `~/.gradle/gradle.properties` (`AGENTS.md`, "Build and report").
- **Android 16 times:** `h:mm a` formats with a narrow no-break space (U+202F) before AM and PM; Compose tests that match times say so.
- **Test source sets** are exempt from the source rules and the file-length limit; brand source sets are not.
- **Spotless 8.9.0** triggers a Gradle deprecation warning (`Configuration.setVisible`) inside its ktlint step. It is upstream and becomes an error only in Gradle 11.
- **No brand variants yet:** `assemble` joins CI when `:app` exists (F7).

## Tasks completed

- F4-T1 — Build foundation (2026-12-03)
- F4-T2 — JDK 21 (2026-12-03)
