# F3 — AGENTS.md / CLAUDE.md and Claude Code tooling

The project's working rules, for people and agents, and the Claude Code setup that helps follow them.

## Files

| File | Purpose |
|------|---------|
| `AGENTS.md` | The rules: principles, stack, modules and their enforcement, domain, data, screens, navigation, DI, concurrency, errors, testing, quality, brands, platform and privacy, never-do list, workflow, build and report, tooling |
| `CLAUDE.md` | Exact copy of `AGENTS.md` (replaces the interim file) |
| `.claude/skills/verify`, `new-feature-module`, `port-shared-rule`, `session-handover` | Project skills: verification, scaffolding a screen, porting an iOS rule with its tests, the handover and "go on" procedure |
| `.claude/skills/` (15 more) | Vendored from Google's `android/skills` (5) and `chrisbanes/skills` (10), unmodified and pinned |
| `.claude/third-party/` | Sources, commits and Apache-2.0 licenses of the vendored skills |
| `.claude/settings.json` | Enables `kotlin-lsp`, `security-guidance`, `pr-review-toolkit`, `claude-md-management` |

## Edge cases

- **A skill that disagrees with the rules** (event channels, Hilt or Koin recipes, api/impl modules): `AGENTS.md` wins, and says so.
- **Chris Banes's skills link to each other:** they are vendored as a closed set, so no link breaks.
- **kotlin-lsp** is installed locally (Homebrew) and bundles a JetBrains EULA that may need accepting on first run.
- **Not yet seen:** Claude Code offering to install the plugins when a session opens the project.

## Tasks completed

- F3-T1 — AGENTS.md / CLAUDE.md and Claude Code tooling (2026-12-03)
