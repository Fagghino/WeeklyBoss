package com.franchino961.worldboss.config;

import com.franchino961.worldboss.WorldBossPlugin;
import org.bukkit.configuration.file.FileConfiguration;

import java.time.DayOfWeek;

/**
 * Legge e valida tutte le chiavi da config.yml.
 * Espone getter tipizzati per il resto del plugin.
 */
public class ConfigManager {

    private final WorldBossPlugin plugin;

    // Valori cachati al caricamento
    private String mythicMobsName;
    private String spawnWorldName;
    private double spawnX;
    private double spawnY;
    private double spawnZ;
    private double leashRange;
    private double maxHealth;

    private DayOfWeek resetDay;
    private int resetHour;
    private int resetMinute;
    private String resetBroadcastMessage;

    private String msgBossSpawned;
    private String msgBossOutOfRange;

    public ConfigManager(WorldBossPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    /** Ricarica i valori da config.yml (usato da /worldboss reload). */
    public void reload() {
        plugin.reloadConfig();
        load();
    }

    private void load() {
        FileConfiguration cfg = plugin.getConfig();

        mythicMobsName    = cfg.getString("boss.mythicmobs-name", "WorldDragon");
        spawnWorldName    = cfg.getString("boss.spawn.world", "world");
        spawnX            = cfg.getDouble("boss.spawn.x", 0.5);
        spawnY            = cfg.getDouble("boss.spawn.y", 64);
        spawnZ            = cfg.getDouble("boss.spawn.z", 0.5);
        leashRange        = cfg.getDouble("boss.leash-range", 150);
        maxHealth         = cfg.getDouble("boss.max-health", 100000);

        String dayStr     = cfg.getString("reset.day", "MONDAY").toUpperCase();
        resetDay          = DayOfWeek.valueOf(dayStr);

        String timeStr    = cfg.getString("reset.time", "00:00");
        String[] parts    = timeStr.split(":");
        resetHour         = Integer.parseInt(parts[0]);
        resetMinute       = Integer.parseInt(parts[1]);

        resetBroadcastMessage = cfg.getString("reset.broadcast-message",
                "&c[WorldBoss] Il boss si è rigenerato!");

        msgBossSpawned    = cfg.getString("messages.boss-spawned",
                "&a[WorldBoss] Il boss è apparso nel mondo!");
        msgBossOutOfRange = cfg.getString("messages.boss-out-of-range",
                "&e[WorldBoss] Il boss sta tornando al suo territorio...");
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getMythicMobsName()      { return mythicMobsName; }
    public String getSpawnWorldName()      { return spawnWorldName; }
    public double getSpawnX()              { return spawnX; }
    public double getSpawnY()              { return spawnY; }
    public double getSpawnZ()              { return spawnZ; }
    public double getLeashRange()          { return leashRange; }
    public double getMaxHealth()           { return maxHealth; }
    public DayOfWeek getResetDay()         { return resetDay; }
    public int getResetHour()              { return resetHour; }
    public int getResetMinute()            { return resetMinute; }
    public String getResetBroadcastMessage(){ return resetBroadcastMessage; }
    public String getMsgBossSpawned()      { return msgBossSpawned; }
    public String getMsgBossOutOfRange()   { return msgBossOutOfRange; }
}
