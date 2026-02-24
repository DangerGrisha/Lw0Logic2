# Configuration

## `plugin.yml`
- `name`: `LwLogic2`
- `main`: `org.money.money.Main`
- `api-version`: `1.21`
- command:
  - `endgame`
- permission:
  - `lwlogic2.endgame` (default: op)

## `maps.yml`
Root key: `maps` (list).

Each map entry supports:
- `id`
- `displayName`
- `worldName`
- `templateWorld`
- `minPlayers`
- `maxPlayers`
- `enabled`
- `lobbySpawn`:
  - `world`
  - `x`, `y`, `z`
  - `yaw`, `pitch`
- `border`:
  - `centerX`, `centerZ`
  - `startSize`, `endSize`
  - `totalSeconds`
  - `shrinkAfterSeconds`
  - `shrinkDurationSeconds`
  - `damageAmount`, `damageBuffer`
  - `warningSeconds`, `warningDistance`
- `spawn`:
  - `centerX`, `centerY`, `centerZ`
  - `radius`
- `mobs`:
  - `enabled`
  - `packs`
  - `minPackSize`, `maxPackSize`
  - `maxAttemptsPerPack`
  - `jitterRadius`, `mobJitterRadius`

## Currently Ignored Fields in `maps.yml`
The file includes fields that are not currently loaded into `MapDefinition` or used:
- `spawn.safeCheckRadius`
- `blocks.unbreakable`
- `blocks.breakable3hits`

If you need those settings to affect gameplay, extend:
- `MapDefinition`
- `MapRegistry.load`
- runtime logic where rules should apply

## Deferred Config Backlog
- `spawn.safeCheckRadius`:
  - Status: Deferred
  - Reason: current spawn placement uses a simplified random-point flow; safe-area checks require a dedicated terrain-safety validator integrated into `SpawnService`.
- `blocks.unbreakable`:
  - Status: Deferred
  - Reason: block-break policy is not yet centralized; enforcing this cleanly needs a world-aware rules layer in protection listeners.
- `blocks.breakable3hits`:
  - Status: Deferred
  - Reason: this requires per-block durability tracking and reset semantics, which is a separate gameplay feature not yet implemented.

## Defaults and Fallbacks
`MapRegistry` applies defaults if map fields are missing/invalid, for example:
- `templateWorld`: `lastwarGame0`
- `minPlayers`: `2`
- `maxPlayers`: `10`
- border defaults: center `(0.5, 0.5)`, start `200`, end `1`, etc.
- spawn defaults: center `(0.5, 70, 0.5)`, radius `25`
- mobs defaults: disabled

## Lobby Spawn Behavior
- On transitions to `LOBBY`, the plugin first checks the player's current map config.
- If that map defines `lobbySpawn`, player is teleported to configured location (`world`, `x`, `y`, `z`, `yaw`, `pitch`).
- If `lobbySpawn` is missing or invalid, fallback is target world spawn (`setState(..., LOBBY, "world")` -> spawn of `world`).

## Validation Notes
- `enabled: false` maps are skipped in GUI population and startup auto-reset loop.
- `WorldStateResolver` treats unloaded worlds as `RESTARTING`.
