package com.franchino961.worldboss.boss;

import com.franchino961.worldboss.WorldBossPlugin;
import com.franchino961.worldboss.config.ConfigManager;
import com.franchino961.worldboss.damage.DamageTracker;
import com.franchino961.worldboss.data.DataManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Task schedulato ogni 60 secondi (1200 tick) che controlla se è il momento
 * del reset settimanale e, in caso affermativo, esegue il reset.
 */
public class BossResetTask {

    private final WorldBossPlugin plugin;
    private final ConfigManager config;
    private final DataManager data;
    private final DamageTracker damageTracker;
    private final BossManager bossManager;

    private BukkitTask task = null;

    public BossResetTask(WorldBossPlugin plugin,
                         ConfigManager config,
                         DataManager data,
                         DamageTracker damageTracker,
                         BossManager bossManager) {
        this.plugin       = plugin;
        this.config       = config;
        this.data         = data;
        this.damageTracker = damageTracker;
        this.bossManager  = bossManager;
    }

    /** Avvia il task di controllo periodico. */
    public void start() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::check, 1200L, 1200L);
    }

    /** Ferma il task. */
    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    /**
     * Eseguito ogni minuto: controlla se adesso corrisponde alla finestra del reset settimanale
     * e se non è già stato eseguito nella stessa finestra temporale.
     */
    private void check() {
        LocalDateTime now = LocalDateTime.now();

        // Verifica giorno della settimana e ora
        if (now.getDayOfWeek() != config.getResetDay()) return;
        if (now.getHour() != config.getResetHour()) return;
        if (now.getMinute() != config.getResetMinute()) return;

        // Verifica che non sia già stato resettato nella stessa finestra (tolleranza ±1 minuto)
        LocalDateTime lastReset = data.getLastReset();
        if (lastReset != null) {
            long minutesDiff = Math.abs(ChronoUnit.MINUTES.between(lastReset, now));
            if (minutesDiff < 2) return; // Già resettato in questa finestra
        }

        // Esegui il reset
        performReset();
    }

    /**
     * Esegue il reset completo: vita boss, leaderboard, broadcast, persistenza.
     * Può essere chiamato anche manualmente (da /worldboss reset).
     */
    public void performReset() {
        // 1. Ripristina la vita del boss
        bossManager.resetHealth();

        // 2. Azzera la leaderboard danno
        damageTracker.clear();

        // 3. Broadcast configurato
        Bukkit.broadcast(
                LegacyComponentSerializer.legacyAmpersand().deserialize(config.getResetBroadcastMessage())
        );

        // 4. Aggiorna il timestamp dell'ultimo reset
        data.setLastReset(LocalDateTime.now());
        data.save();

        plugin.getLogger().info("Reset settimanale eseguito.");
    }
}
