package com.franchino961.worldboss;

import com.franchino961.worldboss.boss.BossManager;
import com.franchino961.worldboss.boss.BossResetTask;
import com.franchino961.worldboss.command.WorldBossCommand;
import com.franchino961.worldboss.config.ConfigManager;
import com.franchino961.worldboss.damage.DamageTracker;
import com.franchino961.worldboss.data.DataManager;
import com.franchino961.worldboss.docs.DocsGenerator;
import com.franchino961.worldboss.listener.BossDamageListener;
import com.franchino961.worldboss.placeholder.WorldBossExpansion;
import com.franchino961.worldboss.util.NmsHealthUtil;
import io.lumine.mythic.bukkit.MythicBukkit;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class WorldBossPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private DataManager dataManager;
    private DamageTracker damageTracker;
    private BossManager bossManager;
    private BossResetTask bossResetTask;

    @Override
    public void onEnable() {
        // Salva la config di default se non esiste
        saveDefaultConfig();

        // Genera i file di documentazione nella cartella del plugin
        new DocsGenerator(this).generate();

        // Inizializza i manager
        configManager = new ConfigManager(this);
        dataManager = new DataManager(this);
        damageTracker = new DamageTracker();

        // Alza il cap NMS di GENERIC_MAX_HEALTH PRIMA di qualsiasi spawn
        // (Paper 1.20.5+ limita l'attributo a 2048 HP — bypassa via reflection)
        NmsHealthUtil.raiseCap(this, configManager.getMaxHealth() * 10);

        // Valida la configurazione: mondo e mob MythicMobs devono esistere
        String worldName = configManager.getSpawnWorldName();
        String mobName = configManager.getMythicMobsName();

        if (Bukkit.getWorld(worldName) == null) {
            getLogger().severe("Il mondo \"" + worldName + "\" non esiste. Controlla config.yml.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        boolean mobExists = MythicBukkit.inst().getMobManager()
                .getMythicMob(mobName)
                .isPresent();

        if (!mobExists) {
            getLogger().severe("Il mob \"" + mobName + "\" non esiste in MythicMobs. Controlla config.yml.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        // Inizializza il BossManager (gestisce spawn/despawn/leash)
        bossManager = new BossManager(this, configManager, dataManager);
        bossManager.onEnable();

        // Registra il listener per il tracking del danno
        Bukkit.getPluginManager().registerEvents(
                new BossDamageListener(bossManager, damageTracker), this);

        // Avvia il task di reset settimanale
        bossResetTask = new BossResetTask(this, configManager, dataManager, damageTracker, bossManager);
        bossResetTask.start();

        // Avvia il task del leash
        bossManager.startLeashTask();

        // Registra i comandi
        WorldBossCommand commandHandler = new WorldBossCommand(this, bossManager, damageTracker, configManager, dataManager);
        getCommand("worldboss").setExecutor(commandHandler);
        getCommand("worldboss").setTabCompleter(commandHandler);

        // Registra l'espansione PlaceholderAPI
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new WorldBossExpansion(damageTracker).register();
            getLogger().info("PlaceholderAPI expansion registrata.");
        }

        getLogger().info("WorldBoss abilitato con successo!");
    }

    @Override
    public void onDisable() {
        if (bossResetTask != null) {
            bossResetTask.stop();
        }
        if (bossManager != null) {
            bossManager.onDisable();
        }
        getLogger().info("WorldBoss disabilitato.");
    }

    // Getter per accesso esterno se necessario
    public ConfigManager getConfigManager() { return configManager; }
    public DataManager getDataManager() { return dataManager; }
    public DamageTracker getDamageTracker() { return damageTracker; }
    public BossManager getBossManager() { return bossManager; }
}
