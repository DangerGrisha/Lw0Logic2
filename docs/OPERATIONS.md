# Operations

## Startup Behavior
On plugin enable:
- maps are loaded from `maps.yml`
- all enabled map worlds are reset from their templates (`WorldService.resetWorld`)
- server selection GUI auto-refresh task starts

This means startup can be world-management heavy and depends on Multiverse commands being available.

## World Reset Procedure
`WorldService.resetWorld(worldName)` does:
1. mark world as restarting
2. unload Bukkit world (if loaded)
3. `mv import <world> normal`
4. `mv delete <world>`
5. `mv confirm`
6. `mv remove <world>`
7. `mv clone <templateWorld> <world>`
8. `mv import <world> normal`
9. `mv load <world>`
10. delayed post-load check, unmark restarting, set state available, refresh GUI

## Match Control
- force end:
  - player: `/endgame` (current world)
  - console: `/endgame <world>`

## Expected External Dependencies
- Multiverse commands (`mv ...`)
- class/kit/skin command providers used by `ClassItemManager`

Without those, class kit assignment and world resets can partially fail.

## Troubleshooting
### Players cannot join a map from GUI
Check:
- world is loaded in Bukkit
- world is not marked `RESTARTING`
- map is `enabled`

### Queue countdown never starts
Check:
- players are actually in `WAITING` state
- at least 2 players in the same target world
- world is not restarting

### Match ends but world does not reset correctly
Check:
- Multiverse command availability and permissions
- template world exists (`templateWorld` in `maps.yml`)
- console logs from `[WorldService]`

### Class items not given
Check:
- class tags are set in scoreboard tags
- external commands in `ClassItemManager` exist and are executable
- player does not already have `KIT_GIVEN` scoreboard tag

## Recommended Hardening Tasks
1. Use `map.minPlayers` in `QueueService` instead of fixed constant.
2. Parse/use `lobbySpawn`, `blocks.*`, and `safeCheckRadius` from map config.
3. Remove duplicate `MatchTimer.start(...)` call in `MatchOrchestrator`.
4. Consolidate overlapping interaction listeners (`InteractRouterListener` vs `InteractHubListener`).
5. Decide and remove legacy/alternate flow code (`GameStartService`/`MatchEndService`) if unused.
