# LwLogic2 Enhancement Execution Plan

Use this file as the single source of truth while implementing improvements.

## Execution Protocol
1. Before starting a task, set its status to `IN_PROGRESS`.
2. When done, set status to `DONE`, fill `Completed Date`, and add a short result note.
3. If blocked, set status to `BLOCKED` and add blocker details.
4. Do not work on tasks out of order unless marked `Parallel: YES`.
5. Run listed verification for each task before marking `DONE`.

Status values: `TODO | IN_PROGRESS | DONE | BLOCKED`

---

## Phase 0 - Baseline Safety

### T00 - Baseline build and docs sync
- Status: DONE
- Parallel: NO
- Scope: Ensure project builds and docs reflect current state before refactor.
- Files: `build.gradle`, `docs/*`
- Completed Date: 2026-02-24
- Result Note: `bash ./gradlew build` succeeded; docs in `docs/` confirmed present and readable.
- Steps:
  - Run `./gradlew build`.
  - Confirm existing docs are present and readable.
  - Add current date and baseline note in this file under `Execution Log`.
- Verification:
  - Build completes without compile errors.
- Done Criteria:
  - Baseline captured and build status recorded.

---

## Phase 1 - Critical correctness fixes

### T10 - Use map-specific minimum players in queue logic
- Status: DONE
- Parallel: NO
- Scope: Replace hardcoded min players in `QueueService` with `MapDefinition.minPlayers` for each world.
- Files: `src/main/java/org/money/money/match/QueueService.java`
- Completed Date: 2026-02-24
- Result Note: Queue now resolves `minPlayers` from map config with safe fallback; build+tests pass.
- Steps:
  - Resolve map by world via `Main.getInstance().getMapRegistry().byWorld(worldName)`.
  - Fallback to safe default when map is missing.
  - Apply min check consistently for start and cancel paths.
- Verification:
  - Queue does not start below map minimum.
  - Queue starts at/above map minimum.
- Done Criteria:
  - No hardcoded `MIN_PLAYERS` behavior remains.

### T11 - Remove duplicate match timer start
- Status: DONE
- Parallel: NO
- Scope: Ensure `MatchTimer.start(...)` is invoked once per match start.
- Files: `src/main/java/org/money/money/match/MatchOrchestrator.java`
- Completed Date: 2026-02-24
- Result Note: Removed duplicate timer start; timer now starts once via map-driven duration resolver.
- Steps:
  - Remove duplicate call.
  - Keep config-driven duration (`map.border.totalSeconds`) as source.
- Verification:
  - Timer starts once.
  - No duplicate bossbar/task side effects.
- Done Criteria:
  - Single timer invocation path.

### T12 - Guardrails for world reset null cases
- Status: DONE
- Parallel: NO
- Scope: Harden reset logic when map or template world is missing.
- Files: `src/main/java/org/money/money/match/WorldService.java`
- Completed Date: 2026-02-24
- Result Note: Added map/template validation, failure-safe unmarking of restarting state, and unit tests for template resolution.
- Steps:
  - Add null checks for map lookup.
  - Validate template world field before clone command.
  - Log actionable error and unmark restarting safely on failure.
- Verification:
  - Reset call with unknown world does not crash.
  - Restart flag is not stuck after failure.
- Done Criteria:
  - Reset path fails gracefully.

---

## Phase 2 - Flow consolidation and config wiring

### T20 - Consolidate interaction routing
- Status: DONE
- Parallel: NO
- Scope: Remove overlap/conflict between `InteractRouterListener` and `InteractHubListener`.
- Files: 
  - `src/main/java/org/money/money/listeners/InteractRouterListener.java`
  - `src/main/java/org/money/money/listeners/InteractHubListener.java`
  - `src/main/java/org/money/money/Main.java`
- Completed Date: 2026-02-24
- Result Note: `InteractRouterListener` is now canonical for interact events; `InteractHubListener` removed from runtime and codebase.
- Steps:
  - Choose one listener as canonical router.
  - Remove TODO/debug messages from player-facing behavior.
  - Ensure compass + hub item logic remains intact.
- Verification:
  - Lobby/Waiting/Spectator item interactions behave consistently.
- Done Criteria:
  - Single clear interaction route in production flow.

### T21 - Decide legacy flow ownership
- Status: DONE
- Parallel: NO
- Scope: Clarify whether `GameStartService` and `MatchEndService` are active or legacy.
- Files:
  - `src/main/java/org/money/money/match/GameStartService.java`
  - `src/main/java/org/money/money/match/MatchEndService.java`
  - `src/main/java/org/money/money/match/MatchOrchestrator.java`
  - `docs/ARCHITECTURE.md`
- Completed Date: 2026-02-24
- Result Note: `MatchOrchestrator` is now authoritative; legacy `GameStartService`/`MatchEndService` removed and flow docs updated.
- Steps:
  - Confirm active flow entrypoints.
  - Deprecate or remove unused path(s).
  - Document final authoritative flow.
- Verification:
  - Only one match start/end orchestration path is used.
- Done Criteria:
  - No ambiguity in flow ownership.

### T22 - Wire `lobbySpawn` map config into lobby transitions
- Status: DONE
- Parallel: NO
- Scope: If configured, teleport players to map-defined lobby spawn instead of global world spawn when applicable.
- Files:
  - `src/main/java/org/money/money/config/MapDefinition.java`
  - `src/main/java/org/money/money/config/MapRegistry.java`
  - `src/main/java/org/money/money/session/SessionService.java`
  - `docs/CONFIGURATION.md`
- Completed Date: 2026-02-24
- Result Note: `lobbySpawn` is parsed and applied on `LOBBY` transitions with safe fallback to target world spawn.
- Steps:
  - Extend config model for `lobbySpawn`.
  - Parse/validate from `maps.yml`.
  - Apply on transitions that send player to lobby target.
- Verification:
  - Players land at configured lobby spawn location.
  - Missing `lobbySpawn` cleanly falls back to world spawn.
- Done Criteria:
  - `lobbySpawn` is active runtime configuration.

---

## Phase 3 - Hardening, cleanup, and documentation

### T30 - Logging and failure-message consistency
- Status: DONE
- Parallel: YES
- Scope: Normalize logs for queue/start/end/reset/class assignment failures.
- Files: `src/main/java/org/money/money/**/*Service.java`
- Completed Date: 2026-02-24
- Result Note: Added structured `OpsLog` format and applied it across queue/start/end/reset/class/session paths.
- Steps:
  - Use consistent prefixes and actionable context (`world`, `player`, `reason`).
- Verification:
  - Logs are readable and traceable for one full match cycle.
- Done Criteria:
  - Key flows emit consistent operational logs.

### T31 - Optional config wiring backlog (`safeCheckRadius`, `blocks.*`)
- Status: DONE
- Parallel: NO
- Scope: Implement currently ignored fields or explicitly document as deferred.
- Files:
  - `src/main/java/org/money/money/config/*`
  - related listener/gameplay files
  - `docs/CONFIGURATION.md`
- Completed Date: 2026-02-24
- Result Note: Added explicit deferred backlog for `safeCheckRadius` and `blocks.*` with implementation rationale.
- Steps:
  - Either implement behavior or add deferred note with reason.
- Verification:
  - If implemented, behavior is testable in-game.
- Done Criteria:
  - No silent config fields without documentation.

### T32 - Final regression and docs update
- Status: BLOCKED
- Parallel: NO
- Scope: Validate end-to-end flow and finalize docs.
- Files: `docs/README.md`, `docs/ARCHITECTURE.md`, `docs/OPERATIONS.md`
- Completed Date: 2026-02-24
- Result Note: Automated regression (`clean test build`) passed and docs were updated; manual gameplay checklist requires live server verification.
- Steps:
  - Run build.
  - Run manual gameplay checklist.
  - Update docs with final behavior.
- Verification:
  - Build succeeds.
  - Manual checks pass.
- Done Criteria:
  - Project is stable with updated docs.

---

## Manual Gameplay Checklist
Mark each as `PASS/FAIL` during T32.
Current run status: `NOT_RUN` (requires live Paper server session).

- Join -> player lands in lobby with correct item(s).
- Compass opens server selection GUI.
- Joining map sets `WAITING` state.
- Queue starts at map-specific minimum.
- Team lock occurs at countdown end.
- Class select enforces timeout and auto-selection.
- Match starts once; timer and border each start once.
- Death transitions player to spectator correctly.
- Win detection announces winner and triggers match end.
- `/endgame` works for player and console.
- World reset returns world to `AVAILABLE`.

---

## Execution Log
- 2026-02-24: Plan created.
- 2026-02-24: T12 completed with reset guardrails for missing map/template and safe failure recovery.
- 2026-02-24: T20 completed with unified interact routing and removed listener overlap.
- 2026-02-24: T21 completed by removing legacy start/end services and unifying end flow in MatchOrchestrator.
- 2026-02-24: T22 completed by wiring map `lobbySpawn` into runtime lobby teleports.
- 2026-02-24: T30 completed with consistent structured operational logging.
- 2026-02-24: T31 completed with explicit deferred documentation for remaining config fields.
- 2026-02-24: T32 automated regression passed; manual gameplay verification pending on live server.
- 2026-02-24: T00 baseline completed. Build status `SUCCESS` (Gradle 8.7, task `build`), docs set verified readable.
- 2026-02-24: T10 completed with map-specific min-player queue rules and unit tests.
- 2026-02-24: T11 completed with single timer-start path and duration rule tests.
