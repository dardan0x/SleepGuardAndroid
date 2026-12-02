# Third-party skills

Skills in `.claude/skills/` that come from other repositories, copied unmodified. Each keeps its source's license (Apache License 2.0); the licenses are in this folder. Update a skill by copying the newer version and updating its commit here; never edit a vendored skill in place. Where a vendored skill disagrees with `AGENTS.md`, `AGENTS.md` wins.

| Skills | Source | Commit | License |
|---|---|---|---|
| `navigation-3`, `agp-9-upgrade`, `testing-setup`, `android-permissions-security`, `edge-to-edge` | https://github.com/android/skills | `7f7b21730a605d112ca9f79b6e40105ce7b670ee` (2026-11-23) | [LICENSE-android-skills](LICENSE-android-skills) |
| `compose-animations`, `compose-component-design`, `compose-focus-navigation`, `compose-performance`, `compose-state-and-effects`, `compose-ui-testing-patterns`, `gradle-run`, `kotlin-api-design`, `kotlin-concurrency-and-flow`, `kotlin-control-flow` | https://github.com/chrisbanes/skills | `07c5350cea4d15ff1398429a40af33d30db8904f` (2026-12-02) | [LICENSE-chrisbanes-skills](LICENSE-chrisbanes-skills) |

The Chris Banes skills are vendored as a closed set: each links to the others, so none is left with a broken reference. Google's `litert-runtime` skill is added when on-device classification starts (F9).

Project skills (`verify`, `new-feature-module`, `port-shared-rule`, `session-handover`) are this project's own.
