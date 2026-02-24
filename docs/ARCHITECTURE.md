# Architecture

## Core Design
The plugin is event-driven and split into four runtime concerns:
- session state (`SessionService`, `PlayerState`)
- world/match state (`MatchWorldService`, `WorldState`)
- gameplay orchestration (`match/*` services)
- user interaction (`listeners/*` + `gui/*`)

## Bootstrap (`Main`)
On enable:
1. Initializes `MapRegistry` and `SessionService`.
2. Registers all listeners.
3. Schedules auto-reset for all enabled maps.
4. Registers `/endgame` command executor.
5. Starts GUI auto-refresh task.

## State Models
### Player state
`PlayerState`:
- `LOBBY`
- `WAITING`
- `IN_GAME`
- `SPECTATOR`

`SessionService` is the intended source of truth for transitions. It applies:
- cleanup (close GUI, cursor clear, pickup/fire reset)
- optional teleport
- inventory/game mode rules per state
- queue trigger hook when entering `WAITING`

### World state
`WorldState`:
- `AVAILABLE`
- `WAITING`
- `RUNNING`
- `RESTARTING`

`MatchWorldService` stores per-world runtime objects. `WorldStateResolver` merges:
- restart flag (`WorldService.isRestarting`)
- Bukkit world load presence
- runtime state from `MatchWorld`

## Match Lifecycle
### 1) Join/wait
- Join event sends player to lobby (`world`).
- Server selection GUI click sets state to `WAITING` and teleports player to map world.
- Queue starts at 2+ players (`QueueService`).

### 2) Countdown and team lock
- Countdown runs for 20s.
- If players drop below minimum, countdown is cancelled.
- At zero:
  - teams lock
  - unassigned players are auto-balanced
  - class selection starts

### 3) Class selection
`ClassSelectionService.start(world)`:
- opens class GUI for all players
- blocks pickup and normalizes class tags
- after 20s assigns random class to players without choice
- writes selected class to scoreboard tags
- continues to `MatchOrchestrator.startMatch`

### 4) Match start
`MatchOrchestrator.startMatch(world)`:
- marks world `RUNNING`
- sets players to `IN_GAME`
- teleports teams via `SpawnService`
- gives class items via `ClassItemManager`
- applies team colors in scoreboard
- gives 5 totems per player
- spawns passive mobs
- applies border config
- starts match timer bossbar

### 5) Win/end/restart
- `OnDeathListener` respawns dead players into spectator mode and runs `WinCheckService`.
- `WinCheckService` detects last alive team and runs 10s celebration.
- End flow sends players back to lobby, clears class choices, resets border/timer.
- `WorldService.resetWorld` performs Multiverse clone/reset sequence and marks world available.

## Key Components
- `TeamService`: team assignments, locking, auto-balance, scoreboard color teams.
- `SpawnService`: team-grouped spawn placement and freeze tracking.
- `BorderService`: start border + delayed shrink.
- `MatchTimer`: per-world bossbar timer.
- `MobSpawnService`: passive mob packs in map arena.
- `GuiRefreshService`/`GuiAutoRefreshTask`: refresh server selection UI state.

## Notable Technical Caveats
- `MatchOrchestrator.startMatch` starts `MatchTimer` twice; second call wins.
- `QueueService` minimum players is constant (`2`), not map-specific `minPlayers`.
- `maps.yml` fields `lobbySpawn`, `blocks`, `spawn.safeCheckRadius` are present in config but currently not parsed/used by `MapDefinition`/logic.
- `InteractRouterListener` overlaps with `InteractHubListener` and still contains TODO messaging behavior.
- `GameStartService` and `MatchEndService` exist as alternate/legacy flow pieces; main flow is centered in `MatchOrchestrator` + `WinCheckService`.
