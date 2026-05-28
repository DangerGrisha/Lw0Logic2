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
8. **delete the cloned world's `uid.dat` + `session.lock`** (`clearWorldIdentity`)
   so the clone gets a fresh unique UID — otherwise it inherits the template's
   UID and Bukkit refuses to load it ("duplicate of another world / Error
   trying to load world"). Added 2026-05-27.
9. `mv import <world> normal`
10. `mv load <world>`
11. delayed post-load check, unmark restarting, set state available, refresh GUI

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
- players count meets map `minPlayers` for that world
- world is not restarting

### Match ends but world does not reset correctly
Check:
- Multiverse command availability and permissions
- template world exists (`templateWorld` in `maps.yml`)
- structured ops logs (`[Ops] flow=world_reset ...`)

### Class items not given
Check:
- class tags are set in scoreboard tags
- external commands in `ClassItemManager` exist and are executable
- player does not already have `KIT_GIVEN` scoreboard tag

## Remaining Hardening Backlog
1. Implement `spawn.safeCheckRadius` behavior in `SpawnService`.
2. Implement `blocks.unbreakable` and `blocks.breakable3hits` gameplay rules.
3. Add integration tests with a Paper test harness (for end-to-end state transitions).
