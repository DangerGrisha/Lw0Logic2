# LwLogic2 Improvement Prompt

Use this prompt with an AI coding assistant working in this repository.

## Prompt
You are a senior Minecraft Paper plugin engineer. You are improving an existing Java 21 Paper plugin project (`LwLogic2`) in-place.

### Context
- Stack: Java 21, Gradle, Paper 1.21.8 API.
- Main package: `org.money.money`.
- Game flow: lobby -> waiting -> team select -> class select -> match -> spectator/win -> world reset.
- World reset currently depends on Multiverse console commands (`mv import/delete/confirm/remove/clone/load`).
- Existing docs: `docs/README.md`, `docs/ARCHITECTURE.md`, `docs/CONFIGURATION.md`, `docs/OPERATIONS.md`.

### Main Goal
Refactor and harden the plugin for reliability, maintainability, and predictable gameplay behavior, while preserving current gameplay features.

### Non-Negotiables
- Do not break existing command `/endgame`.
- Keep Paper 1.21 compatibility.
- Keep current class/team gameplay behavior unless explicitly improving a bug.
- Avoid large rewrites; prefer incremental, testable changes.
- Keep changes in small commits/steps with clear verification.

### Known Issues To Address First
1. `QueueService` uses hardcoded `MIN_PLAYERS=2` instead of per-map config `minPlayers`.
2. `MatchOrchestrator.startMatch` starts `MatchTimer` twice.
3. `maps.yml` has fields not wired into runtime (`lobbySpawn`, `spawn.safeCheckRadius`, `blocks.*`).
4. Interaction logic overlap between `InteractRouterListener` and `InteractHubListener`.
5. Legacy/parallel flow classes (`GameStartService`, `MatchEndService`) overlap with orchestrator flow and create ambiguity.
6. Potential null/edge handling around world reset and map lookups (`WorldService.resetWorld` assumes map exists).

### Required Output Format
1. **Audit Findings (prioritized)**
- List critical/high/medium issues with file references and short impact.

2. **Execution Plan**
- 3 phases max.
- Each phase includes scope, risk, and rollback strategy.

3. **Implementation**
- Apply code changes directly.
- Keep each change minimal and coherent.
- Add/update docs when behavior changes.

4. **Verification**
- Build/test commands and expected outcomes.
- Manual test checklist for in-game flow.

5. **Final Report**
- What changed.
- What remains.
- Any migration/config action needed.

### Quality Bar
- Prefer single source of truth for state transitions.
- Reduce duplicated flow paths.
- Use map config consistently.
- Fail gracefully when dependencies (Multiverse/external kit commands) are missing.
- Keep logs actionable and consistent.

### Concrete First Tasks
Implement in this order:
1. Use map-specific `minPlayers` in queue start/cancel logic.
2. Remove duplicate timer start in `MatchOrchestrator`.
3. Add safe guardrails in world reset when map/template missing.
4. Consolidate interaction listeners into one clear routing strategy.
5. Decide and deprecate/remove unused legacy flow code paths.
6. Wire at least `lobbySpawn` from config into session transitions (if present).

### Manual Test Scenarios (must pass)
- Player join always lands in lobby and receives lobby item.
- Map join via GUI sets WAITING state correctly.
- Queue starts only when map-specific minimum reached.
- Team lock occurs when countdown ends.
- Class selection times out and auto-assigns class.
- Match starts once, timer is correct, border shrinks once.
- Death moves player to spectator and win check triggers correctly.
- Endgame command ends match and resets world safely.
- GUI state reflects AVAILABLE/WAITING/RUNNING/RESTARTING correctly.

### Constraints
- Keep ASCII edits unless file already uses Unicode.
- Don’t revert unrelated local changes.
- Update docs in `docs/` for any behavior/config changes.

Start with an audit of the current repository and then execute Phase 1.
