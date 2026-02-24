# LwLogic2 Documentation

LwLogic2 is a Paper 1.21 plugin that runs multi-world LastWar-style matches with:
- map/server selection GUI
- waiting queue + countdown
- team selection and auto-balance
- class selection phase
- match start orchestration (spawn, kits, timer, border, mobs)
- winner detection and world reset from template

## Stack
- Java 21
- Gradle
- Paper API `1.21.8-R0.1-SNAPSHOT`
- Adventure API/BOM
- Multiverse commands are used for world reset workflow

## Project Layout
- `src/main/java/org/money/money/Main.java`: plugin bootstrap and listener registration
- `src/main/java/org/money/money/config`: map config model + loader
- `src/main/java/org/money/money/session`: player lifecycle state machine
- `src/main/java/org/money/money/gui`: inventory GUIs and auto-refresh
- `src/main/java/org/money/money/match`: queue, team, class, spawn, timer, border, win/end, reset orchestration
- `src/main/java/org/money/money/listeners`: event routing/protection/game hooks
- `src/main/resources/maps.yml`: map catalog and gameplay settings
- `src/main/resources/plugin.yml`: plugin metadata and command registration

## Build
```bash
./gradlew build
```

## Runtime Assumptions
- World `world` exists and is used as hub/lobby target.
- Multiverse command aliases are present and available from console:
  - `mv import`
  - `mv delete`
  - `mv confirm`
  - `mv remove`
  - `mv clone`
  - `mv load`
- External class/kit commands used by `ClassItemManager` are installed (for example `kitgive`, `skin set`, class-specific commands).

## High-Level Player Flow
1. Player joins -> forced into `LOBBY` via `SessionService`.
2. Player uses compass -> opens server selection GUI.
3. Player joins map world -> enters `WAITING` and gets waiting items.
4. Queue countdown starts when minimum players reached.
5. Teams lock and missing players are auto-assigned.
6. Class selection GUI opens for 20 seconds.
7. Match starts (`IN_GAME`), players get teleported/spawned and frozen briefly.
8. Match systems run: kits, border shrink, timer, mob spawns.
9. On deaths, win condition checks for last alive team.
10. Match end sends players to lobby and resets world from template.

Notes:
- Queue minimum is map-specific (`minPlayers` in `maps.yml`).
- Lobby transitions can use map-configured `lobbySpawn` with fallback to target world spawn.

## Commands
- `/endgame`
  - Player: ends match in current world.
  - Console: `/endgame <world>`.
  - Permission: `lwlogic2.endgame` (default op).

## Additional Docs
- `docs/ARCHITECTURE.md`
- `docs/CONFIGURATION.md`
- `docs/OPERATIONS.md`
