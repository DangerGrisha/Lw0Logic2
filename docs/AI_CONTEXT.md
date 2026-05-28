# AI Context (Persistent Project Memory)

Last updated: 2026-05-27

> **Full 2026-05-27 session changelog: [`SESSION_2026-05-27.md`](SESSION_2026-05-27.md).**
> Commands cheat-sheet, lobby inventory layout, world points of interest, storage
> layout, and captured user preferences are all consolidated there.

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
    - x/y/z: `258 47 -154` (official spawn; updated 2026-05-27, was `106 75 -185`)
  - hub item behavior updated to use fixed coord teleport
  - support for hub trigger via both `RED_CONCRETE` and `RED_DYE`
- Build/tests passed on this branch.
- Additional changes on this branch (not yet merged):
  - End-of-match now sends players to fixed hub coordinates via `HubService` (avoids random spawn).
  - Celebration reduced to 5s and fewer fireworks (1 per second per winner).
  - New player state `DEVELOPMENT` (creative mode) plus `/development dev|lob` command (OP-only).
  - Dev state blocks PvP both ways (dev cannot hit players; players cannot hit dev).

## PvP Arena (added 2026-05-27)
- Fixed arena region in hub world `world`, from fill `243 35 -170` .. `273 42 -140`.
  - Region/detection: `arena/PvpArenaRegion.java` (vertical detect Y 35..40; capped at 40 so standing above the arena, e.g. Y=45, never auto-triggers).
- Flow: walk into region (only from `LOBBY`) -> `PvpArenaService.enter` sets new state `PlayerState.PVP_ARENA` (survival), gives kit = `/saskesword` (replaces diamond sword) + bow + 32 arrows.
  - PvP enabled because arena state is not "protected"; arena players still can't break/place blocks (`ProtectionListener.isBuildRestricted`).
  - Walk out of region -> `leave` returns to LOBBY in place (kit cleared).
  - Death in arena -> `PvpArenaListener.onDeath` clears drops/XP, then `PvpArenaService.handleDeath` respawns + `HubService.sendToHub` (official spawn 258 47 -154).
- Listener `PvpArenaListener` registered in `Main`.

## Stats + Holograms (added 2026-05-27)
- Persistent per-player stats in `stats/StatsService.java` -> `stats.yml` (kills, deaths, wins, losses, matches, totemsBroken, totemsLost). Autosaves every 60s + on disable + after each match.
- Counting (matches only, not the PvP arena):
  - kills/deaths: `OnDeathListener` (uses `getKiller()`).
  - totems: `CombatStatsListener` on `EntityResurrectEvent` (ignoreCancelled) — victim `totemsLost++`, recent attacker `totemsBroken++` (last-damager tracked, 10s window, melee + projectiles).
  - win/loss/match: participants captured in `MatchOrchestrator.startMatch`, awarded in `WinCheckService.startCelebration` via `recordMatchResult`.
- Holograms = leaderboards (`stats/StatHologramService.java`): invisible marker armor stands in `world`, refreshed every 2s. Each block = title + server-wide total + top-5 players for that stat + owner line (`P1rat1C`) always pinned at the bottom (so it's never empty). Player names stored in `PlayerStats.name` (captured on join + stat events).
  - `265 48 -148` totems broken, `251 48 -148` wins, `251 48 -162` kills, `265 48 -162` totem KD (broken/lost).
  - Pre-allocated 9 lines/block (text-only refresh, no re-spawn). Stands non-persistent + tagged `lw_stat_holo`; cleaned up and respawned on each enable.

## Dev combat (added 2026-05-27)
- Devs (`PlayerState.DEVELOPMENT`) are creative + fully damage-protected by default.
- `session/DevCombat.java`: combat is ON when manually toggled OR when the dev is in the dev world `devWorld`. `syncGameMode` flips survival (combat on) / creative (off).
- `/development pvp` toggles manual combat (requires being in dev mode); `/development dev` resets to creative (or survival if in `devWorld`); `/development lob` clears the flag.
- `ProtectionListener.onPvP` no longer blocks dev damage when `DevCombat.isEnabled`. `WorldMoveListener` re-syncs mode on world change; `JoinQuitListener` clears the flag on quit.
- Note: devs have no team, so a survival dev in a match world is ignored by `WinCheckService`.

## World-reset uid.dat fix (2026-05-27)
- Symptom: `lastwarTowers1` + `lastwarBridge` stuck "restarting" / black in the compass GUI.
- Root cause: their template `lastwarTowers0` had the SAME `uid.dat` as `world`, so `mv clone` produced worlds Bukkit refused to load ("duplicate of another world / Error trying to load world") -> `getWorld()==null` -> `WorldStateResolver` returns RESTARTING -> `ServerSelectionGUI` paints BLACK_CONCRETE. Game worlds (template `lastwarGame0`, unique uid) were fine.
- Fix: `WorldService.clearWorldIdentity()` deletes the cloned world's `uid.dat`/`session.lock` right after `mv clone` so it gets a fresh unique UID on load. Also deleted the template's stale `lastwarTowers0/uid.dat` on disk once. Requires a server restart to re-run the boot auto-reset.

## Hologram persistence fix (2026-05-27)
- Symptom: stat holograms vanished after a match.
- Cause: non-persistent armor stands in `world` were culled when their chunk unloaded (no players in hub during a match).
- Fix: `StatHologramService` force-loads hologram chunks (`addPluginChunkTicket`) + self-heals (re-`init` in `renderAll` if stands became invalid). Tickets removed in `cleanup`.

## Lobby NPC (Citizens, added 2026-05-27)
- `npc/LobbyNpcService.java`: creates one persistent player-NPC near hub spawn (258.5 / 47 / -150.5 in `world`), skin `Notch`, LookClose on. Created id stored in `npc.yml` (idempotent across restarts).
- `listeners/NpcClickListener.java`: right-click the lobby NPC -> `ServerSelectionGUI.open` (server/map picker).
- Wiring in `Main` is guarded by `isPluginEnabled("Citizens")`. `plugin.yml` has `softdepend: [Citizens]`.
- Build dep: `compileOnly files(".../plugins/Citizens-2.0.39-b3899.jar")` (machine-specific path; that jar bundles both API and SkinTrait/LookClose).
- Change skin/position live with `/npc skin <name>` / `/npc move`. Delete: `/npc select` + `/npc remove` (then also clear `npc.yml`).

## Hub double-jump (added 2026-05-27)
- `listeners/DoubleJumpListener.java`: LOBBY players get `setAllowFlight(true)` (in `SessionService.applyStateRules`); double-tapping jump cancels the flight toggle and launches them forward+up with a CLOUD puff + `ENTITY_BAT_TAKEOFF` sound. Re-arms on landing (300ms cooldown). Excluded for PVP_ARENA/other states (survival = no fly).

Note: in-game display names should be English (NPC `LOBBY`, etc.).

## Stage 1: Account Level + Profile + Friends (added 2026-05-27)
- Package `org.money.money.profile`: `PlayerProfile` (uuid/name/level/xp/totalXp/coins/prestige/friends/requests/claimedRewards), `LevelFormula` (`300 + lvl*120 + lvl*lvl*8`), `LevelReward` + `LevelRewards` (hardcoded 1–30, unlocks are placeholders), `ProfileStorage` interface + `YamlProfileStorage` (`playerdata/<uuid>.yml`, swap for SQLite later), `ProfileManager` (singleton: load on join, save on quit, saveAll on disable; addXp w/ level-ups, addCoins, setLevel, claimReward, friend add/accept/deny/remove).
- GUIs (`org.money.money.gui`, identified by `InventoryHolder`): `LevelGUI` (paginated, 28/page, claim on click), `ProfileGUI` (overview + friends/level buttons), `FriendsGUI` (online-first heads). Routed by `listeners/MenuListener`. Helpers in `GuiKeys`.
- Lobby Profile item = Nether Star `§bProfile` (`items/ProfileItem`), given in `SessionService` LOBBY slot 1; right-click handled by `listeners/ProfileItemListener`. Protected by existing `InventoryLockListener`.
- Commands (in `plugin.yml` + `Main`): `/level`, `/profile [player]`, `/friend ...`, and admin `/adminxp give`, `/admincoins give`, `/adminlevel set` (perm `lastwar.admin`).
- ProfileManager init in `Main.onEnable`, profiles loaded for already-online players, `saveAll()` on disable; load/save in `JoinQuitListener`.
- Out of scope (placeholders only): cases, ranked, class unlocks. No DB yet (YAML).

## Class Browser (read-only viewer, added 2026-05-27)
- Package `org.money.money.classbrowser`: `AbilityInfo`, `ClassInfo` (incl. optional `customModelData`), `ClassRegistry` (instance, built in `Main`; 15 classes w/ abilities; `kitgive` strings use REAL keys from `ClassItemManager`, null where unknown — Fukuko/Ishigava/HaoHao/Opera), `ClassBrowserGui` (5x3 grid, holder-based), `ClassProfileGui` (portrait slot 4, abilities 10-16, strengths 29 / weaknesses 33, back 45, close 49, admin kitgive book 53), `ClassBrowserListener` (single listener, both holders, cancels all clicks), `ClassesCommand`.
- `/classes` (aliases `/classlist`, `/kits`) — no permission. Registered in `Main` (one `ClassRegistry`, listener once) + `plugin.yml`.
- Icons: class grid/portrait use `Material.RED_DYE` (matches `ClassSelectionGUI`, which uses RED_DYE for all classes); ability icons stay varied. Set per-class `customModelData` in `ClassRegistry` for textured models later.
- Bilingual EN/RU: `Lang`, `Localized` (en/ru pair), `LangService` (per-player, in-memory), `Labels` (static UI labels). Language toggle = `Material.PAPER`, action `lang`, bottom-left of browser (slot 45) and profile (slot 46); click toggles + re-renders. `ClassInfo`/`AbilityInfo` hold `Localized` text (displayName + ability name kept single).
- Rarity/difficulty/ceiling (2026-05-27): enums `ClassRarity` (COMMON §f / RARE §9 / EPIC §5 / LEGENDARY §6), `ClassDifficulty` (EASY/MEDIUM/HARD/VERY_HARD, `isHard()`), `SkillCeiling` (LOW..EXTREME) — each bilingual + colored `display(lang)`. `ClassInfo.difficulty` is now the enum (the old `Localized difficulty` was removed); added `rarity`, `skillCeiling`. Browser top row = rarity filters (slot 0 All, 1 Common, 2 Rare, 3 Epic, 4 Legendary; action `filter`, intVal = rarity ordinal or -1) + "How Rarity Works" info (slot 8); active filter glows; filter preserved on language toggle (stored in `Holder`). Profile portrait shows rarity/difficulty/skill ceiling + a hard note (HARD/VERY_HARD) or legendary note. No unlocking/shards/selection.
- Selection NOT touched (existing `ClassSelectionService`/`ClassSelectionGUI`). To add "Select" later: add a button in `ClassProfileGui` whose action the listener routes into `ClassSelectionService` — the browser stays unchanged.
- GUI item builders + lore-wrap live in `gui/GuiKeys` (`named`, `glow`, `filler`, `wrap`, `classId`).

## Play compass + Play menu (added 2026-05-27)
- Lobby slot-0 compass is now the "Play" compass (`items/PlayCompassItem`, name `§aPlay`, PDC `lw_item=play_compass`), given in `SessionService` LOBBY. Protected by existing `InventoryLockListener` (LOBBY/WAITING).
- Right-click is intercepted in `InteractRouterListener` BY PDC (before the generic COMPASS→server-menu rule, which is unit-tested and left intact) → opens `gui/PlayMenuGui` ("§8Choose Game Mode", 27): FFA (slot 11), CTF (15), View Classes (22), Close (26).
- `listeners/PlayMenuListener` (holder-based, registered once in `Main` with the class registry+lang): FFA → "not connected yet" (no FFA system exists), CTF → "coming soon", View Classes → `ClassBrowserGui.open(...)` directly, Close → close.
- To connect FFA later: replace the message in `PlayMenuListener` "ffa" case with the FFA join call/command.

## Class Cases (added 2026-05-27)
- Profile: `PlayerProfile.unlockedClasses` (Set<String>, lowercased ids), `openedClassCases`, `duplicateClassDrops`; persisted in `playerdata/<uuid>.yml` (`unlocked-classes`, `opened-class-cases`, `duplicate-class-drops`). New/empty profiles get starters `ProfileManager.STARTER_CLASSES` = naruto/fukuko/opera. `ProfileManager.save()` + `isUnlocked()` added.
- Config: `config.yml` (`saveDefaultConfig()` in Main) → `class-cases.enabled/class-case.price/duplicate-compensation.<RARITY>/rarity-weights.<RARITY>`; read via `cases/ClassCaseConfig` with hardcoded fallbacks.
- `cases/ClassCaseManager`: charges coins + decides reward up front, weighted rarity roll then random class of that rarity (fallback all), spin animation (~3s, slows down), awards once via `finishOpening` (idempotent; also called on GUI close so closing can't dupe/skip); one opening per player. Uses `ProfileManager` coins + `ClassRegistry` (no duplicated data).
- GUIs (`cases/`): `CasesGui` ("§8Class Vault", 27: open 11 / collection 13 / chances 15 / close 22), `CollectionGui` ("§8Class Collection", 54, unlocked=icon+glow / locked=GRAY_DYE, click→`ClassProfileGui`), `CaseAnimationGui` ("§8Opening Class Case...", 27, row 10-16 center 13). Routed by `cases/CasesListener` (holder-based, click+close).
- `/cases` (aliases `/case`,`/classcase`) → `CasesCommand`. `/admincase unlock <p> <class> | reset <p>` (perm lastwar.admin); coins via existing `/admincoins`.
- Lobby: `items/CaseEnderChestItem` (ENDER_CHEST, PDC `lw_item=class_cases`) in `SessionService` LOBBY slot 6; right-click handled by `cases/CaseEnderChestListener`, which ALSO opens the vault from the physical hub ender chest at 247 46 -144 (vanilla open cancelled). `cases/CaseParticleTask` spawns WITCH+PORTAL particles above that chest, and `cases/CaseHologram` floats a 3-line `§5§lCLASS CASES` hologram above it (persistent tagged stands — no chunk ticket to avoid conflict with the stat-hologram tickets; cleaned + re-spawned on each enable).
- `Labels` is now `public` (reused by `CollectionGui`).

## Key Files to Read First Next Session
1. `docs/AI_CONTEXT.md`
2. `docs/ENHANCEMENT_EXECUTION_PLAN.md`
3. `docs/ARCHITECTURE.md`
4. `docs/CONFIGURATION.md`
