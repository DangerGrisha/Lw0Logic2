# AI Context (Persistent Project Memory)

Last updated: 2026-02-24

## Project
- Name: `LwLogic2`
- Type: Paper plugin (Java 21 / Gradle)
- Purpose: Multi-world LastWar-style match flow (queue -> class select -> match -> win -> reset)

## Working Rules We Agreed
- Use a separate branch per task/fix.
- Merge task branches into `main` when done.
- Do not delete branches after merge.
- Add JavaDoc and tests while changing code whenever practical.

## Important Current Branch State
- Current branch: `feat/hub-command-fixed-lobby-coords`
- Contains commit not yet merged to `main`:
  - `f1d426e feat(hub): add /hub and fixed lobby teleport at world 106 75 -185`
- `main` already includes prior enhancement plan work and hotfixes up to:
  - `6107cbd` (merge of `hotfix/endgame-celebration-flow`)

## What Was Completed (High Value Changes)
- Git hygiene:
  - proper `.gitignore` in root
  - untracked generated dirs (`.idea`, `.gradle`, `build`) from git index
- Docs baseline:
  - `docs/README.md`
  - `docs/ARCHITECTURE.md`
  - `docs/CONFIGURATION.md`
  - `docs/OPERATIONS.md`
  - `docs/IMPROVEMENT_PROMPT.md`
  - `docs/ENHANCEMENT_EXECUTION_PLAN.md`
- Core correctness:
  - Queue min players now map-driven (`minPlayers`) with safe fallback
  - Duplicate timer start removed (single `MatchTimer.start`)
  - World reset guardrails added for missing map/template + safe failure recovery
- Flow consolidation:
  - Legacy `GameStartService` and `MatchEndService` removed
  - End flow ownership unified on `MatchOrchestrator.endMatch(...)`
  - Interact routing consolidated (removed `InteractHubListener`)
- Config wiring:
  - `lobbySpawn` parsed and used for lobby transitions
  - `safeCheckRadius` and `blocks.*` explicitly documented as deferred
- Logging:
  - structured operational logs via `OpsLog` (flow/world/player/reason/message)
- Hotfix:
  - celebration no longer blocks end flow
  - `/endgame` can force end even when world already marked restarting

## Current Enhancement Plan Status
Reference: `docs/ENHANCEMENT_EXECUTION_PLAN.md`
- Done: `T00, T10, T11, T12, T20, T21, T22, T30, T31`
- T32: `BLOCKED` only for manual live-server gameplay verification
  - Automated regression (`clean test build`) passed

## Open / Remaining Work
- Manual gameplay checklist from `docs/ENHANCEMENT_EXECUTION_PLAN.md` still needs live Paper server verification.
- Deferred config features:
  - `spawn.safeCheckRadius`
  - `blocks.unbreakable`
  - `blocks.breakable3hits`

## Recent Bug Context (for quick recall)
- Reported issue: last-team celebration triggered but game did not end; `/endgame` also failed in that state.
- Fixed on branch `hotfix/endgame-celebration-flow` and merged into `main`.

## New Feature In Progress (not merged yet)
- Branch: `feat/hub-command-fixed-lobby-coords`
- Added:
  - `/hub` command
  - unified hub teleport service to fixed coords:
    - world: `world`
    - x/y/z: `106 75 -185`
  - hub item behavior updated to use fixed coord teleport
  - support for hub trigger via both `RED_CONCRETE` and `RED_DYE`
- Build/tests passed on this branch.

## Key Files to Read First Next Session
1. `docs/AI_CONTEXT.md`
2. `docs/ENHANCEMENT_EXECUTION_PLAN.md`
3. `docs/ARCHITECTURE.md`
4. `docs/CONFIGURATION.md`
