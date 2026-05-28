package org.money.money;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.money.money.config.MapDefinition;
import org.money.money.config.MapRegistry;
import org.money.money.gui.GuiAutoRefreshTask;
import org.money.money.listeners.*;
import org.money.money.match.WorldService;
import org.money.money.session.SessionService;

public final class Main extends JavaPlugin {

    private static Main instance;
    public static Main getInstance() { return instance; }

    private MapRegistry mapRegistry;
    public MapRegistry getMapRegistry() { return mapRegistry; }

    @Override
    public void onEnable() {
        instance = this;

        // load config.yml (class-cases settings) with defaults
        saveDefaultConfig();

        // ✅ 1) Init registries/services first
        mapRegistry = new MapRegistry(this);
        SessionService.init(this);
        org.money.money.stats.StatsService.init(this);
        org.money.money.profile.ProfileManager.init(this);

        // ✅ 2) Register listeners
        Bukkit.getPluginManager().registerEvents(new JoinQuitListener(), this);
        Bukkit.getPluginManager().registerEvents(new InventoryLockListener(), this);
        Bukkit.getPluginManager().registerEvents(new ProtectionListener(), this);
        Bukkit.getPluginManager().registerEvents(new InteractRouterListener(), this);
        Bukkit.getPluginManager().registerEvents(new GuiClickListener(), this);
        Bukkit.getPluginManager().registerEvents(new WorldMoveListener(), this);
        Bukkit.getPluginManager().registerEvents(new ClassSelectorListener(), this);
        Bukkit.getPluginManager().registerEvents(new FreezeMoveListener(), this);
        Bukkit.getPluginManager().registerEvents(new OnDeathListener(), this);
        Bukkit.getPluginManager().registerEvents(new SpectatorInventoryMenuClickListener(), this);
        Bukkit.getPluginManager().registerEvents(new PvpArenaListener(), this);
        Bukkit.getPluginManager().registerEvents(new CombatStatsListener(), this);
        Bukkit.getPluginManager().registerEvents(new DoubleJumpListener(), this);
        Bukkit.getPluginManager().registerEvents(new MenuListener(), this);
        Bukkit.getPluginManager().registerEvents(new ProfileItemListener(), this);


        // ✅ auto reset all maps on startup
        Bukkit.getScheduler().runTaskLater(this, () -> {
            for (MapDefinition m : mapRegistry.getMaps()) {
                if (!m.enabled) continue;
                WorldService.resetWorld(m.worldName);
            }
            getLogger().info("[Boot] Auto-reset finished.");
        }, 1L);

        getCommand("endgame").setExecutor(new org.money.money.commands.EndGameCommand());
        getCommand("hub").setExecutor(new org.money.money.commands.HubCommand());
        getCommand("development").setExecutor(new org.money.money.commands.DevelopmentCommand());
        getCommand("dev").setExecutor(new org.money.money.commands.DevCommand());

        // class browser (read-only viewer) — one registry + lang service, listener registered once
        org.money.money.classbrowser.ClassRegistry classRegistry = new org.money.money.classbrowser.ClassRegistry();
        org.money.money.classbrowser.LangService classLangs = new org.money.money.classbrowser.LangService();
        Bukkit.getPluginManager().registerEvents(new org.money.money.classbrowser.ClassBrowserListener(classRegistry, classLangs), this);
        getCommand("classes").setExecutor(new org.money.money.classbrowser.ClassesCommand(classRegistry, classLangs));

        // Play (game-mode) menu opened by the lobby Play compass; opens the class browser directly
        Bukkit.getPluginManager().registerEvents(new PlayMenuListener(classRegistry, classLangs), this);

        // class cases (open a case to unlock a random class)
        org.money.money.cases.ClassCaseConfig caseConfig = new org.money.money.cases.ClassCaseConfig(this);
        org.money.money.cases.ClassCaseManager caseManager =
                new org.money.money.cases.ClassCaseManager(this, classRegistry, caseConfig);
        Bukkit.getPluginManager().registerEvents(new org.money.money.cases.CasesListener(caseManager, classRegistry, classLangs), this);
        Bukkit.getPluginManager().registerEvents(new org.money.money.cases.CaseEnderChestListener(caseManager, classRegistry), this);
        getCommand("cases").setExecutor(new org.money.money.cases.CasesCommand(caseManager, classRegistry));
        getCommand("admincase").setExecutor(new org.money.money.cases.AdminCaseCommand(classRegistry));
        org.money.money.cases.CaseParticleTask.start(this);
        Bukkit.getScheduler().runTaskLater(this, org.money.money.cases.CaseHologram::spawn, 40L);

        getCommand("level").setExecutor(new org.money.money.commands.LevelCommand());
        getCommand("profile").setExecutor(new org.money.money.commands.ProfileCommand());
        getCommand("friend").setExecutor(new org.money.money.commands.FriendCommand());
        org.money.money.commands.AdminCommand admin = new org.money.money.commands.AdminCommand();
        getCommand("adminxp").setExecutor(admin);
        getCommand("admincoins").setExecutor(admin);
        getCommand("adminlevel").setExecutor(admin);

        // load profiles for players already online (e.g. on /reload)
        for (org.bukkit.entity.Player online : Bukkit.getOnlinePlayers()) {
            org.money.money.profile.ProfileManager.get().onJoin(online);
        }

        Bukkit.getPluginManager().registerEvents(new org.money.money.listeners.TeamSelectListener(), this);

        GuiAutoRefreshTask.start();

        // ✅ spawn persistent stat holograms once the hub world is ready
        Bukkit.getScheduler().runTaskLater(this, org.money.money.stats.StatHologramService::init, 40L);

        // ✅ lobby NPC (only if Citizens is installed)
        if (Bukkit.getPluginManager().isPluginEnabled("Citizens")) {
            Bukkit.getPluginManager().registerEvents(new NpcClickListener(), this);
            Bukkit.getScheduler().runTaskLater(this, org.money.money.npc.LobbyNpcService::ensure, 60L);
        } else {
            getLogger().warning("[LwLogic2] Citizens not found — lobby NPC disabled.");
        }

        getLogger().info("[LwLogic2] Enabled. maps=" + mapRegistry.getMaps().size());
    }

    @Override
    public void onDisable() {
        org.money.money.stats.StatHologramService.shutdown();
        org.money.money.cases.CaseHologram.shutdown();
        org.money.money.stats.StatsService.get().save();
        org.money.money.profile.ProfileManager.get().saveAll();
        getLogger().info("[LwLogic2] Disabled.");
    }
}
