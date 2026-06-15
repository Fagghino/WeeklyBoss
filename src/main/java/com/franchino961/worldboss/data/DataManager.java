package com.franchino961.worldboss.data;

import com.franchino961.worldboss.WorldBossPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Gestisce la lettura e scrittura di data.yml.
 * Contiene: UUID del boss attivo e timestamp dell'ultimo reset.
 */
public class DataManager {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final WorldBossPlugin plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;

    public DataManager(WorldBossPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    /** Carica (o crea) data.yml dal disco. */
    private void load() {
        if (!dataFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Impossibile creare data.yml: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    /** Salva su disco il contenuto attuale di dataConfig. */
    public void save() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Impossibile salvare data.yml: " + e.getMessage());
        }
    }

    // ── UUID del boss ─────────────────────────────────────────────────────────

    /**
     * Restituisce l'UUID salvato del boss, o null se non presente.
     */
    public UUID getBossUUID() {
        String raw = dataConfig.getString("boss-uuid");
        if (raw == null || raw.isBlank()) return null;
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Salva l'UUID del boss su data.yml (non scrive su disco: chiama save() separatamente).
     */
    public void setBossUUID(UUID uuid) {
        if (uuid == null) {
            dataConfig.set("boss-uuid", null);
        } else {
            dataConfig.set("boss-uuid", uuid.toString());
        }
    }

    // ── Timestamp ultimo reset ────────────────────────────────────────────────

    /**
     * Restituisce il timestamp dell'ultimo reset, o null se non presente.
     */
    public LocalDateTime getLastReset() {
        String raw = dataConfig.getString("last-reset");
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDateTime.parse(raw, FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Imposta il timestamp dell'ultimo reset (non scrive su disco: chiama save() separatamente).
     */
    public void setLastReset(LocalDateTime dt) {
        if (dt == null) {
            dataConfig.set("last-reset", null);
        } else {
            dataConfig.set("last-reset", dt.format(FORMATTER));
        }
    }
}
