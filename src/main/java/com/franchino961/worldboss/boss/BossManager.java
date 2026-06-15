package com.franchino961.worldboss.boss;

import com.franchino961.worldboss.WorldBossPlugin;
import com.franchino961.worldboss.config.ConfigManager;
import com.franchino961.worldboss.data.DataManager;
import com.franchino961.worldboss.util.NmsHealthUtil;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Optional;
import java.util.UUID;

/**
 * Gestisce spawn, despawn, leash e recupero del boss tra i riavvii.
 */
public class BossManager {

    private final WorldBossPlugin plugin;
    private final ConfigManager config;
    private final DataManager data;

    /** UUID dell'entità boss attualmente in gioco (null se non spawnata). */
    private UUID activeBossUUID = null;

    /** Flag: il boss sta rientrando al punto di spawn. */
    private volatile boolean isReturning = false;

    /** Timestamp dell'ultimo broadcast "out of range" (ms). */
    private long lastOutOfRangeBroadcast = 0L;

    /** Task del leash. */
    private BukkitTask leashTask = null;

    /** Task dell'aggro temporaneo durante il rientro. */
    private BukkitTask temporaryAggroTask = null;

    public BossManager(WorldBossPlugin plugin,
                       ConfigManager config,
                       DataManager data) {
        this.plugin  = plugin;
        this.config  = config;
        this.data    = data;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /**
     * Chiamato in onEnable: cerca il boss salvato in data.yml, oppure ne spawna uno nuovo.
     */
    public void onEnable() {
        UUID saved = data.getBossUUID();
        if (saved != null) {
            World world = Bukkit.getWorld(config.getSpawnWorldName());
            if (world != null) {
                Entity entity = world.getEntity(saved);
                if (entity instanceof LivingEntity le && !le.isDead()) {
                    activeBossUUID = saved;
                    plugin.getLogger().info("Boss recuperato dall'UUID salvato: " + saved);
                    return;
                }
            }
        }
        // Nessun boss valido trovato → spawna un nuovo
        spawnBoss();
    }

    /**
     * Chiamato in onDisable: salva l'UUID e persiste data.yml.
     */
    public void onDisable() {
        if (leashTask != null) {
            leashTask.cancel();
            leashTask = null;
        }
        if (temporaryAggroTask != null) {
            temporaryAggroTask.cancel();
            temporaryAggroTask = null;
        }
        data.setBossUUID(activeBossUUID);
        data.save();
    }

    // ── Spawn / Despawn ───────────────────────────────────────────────────────

    /**
     * Spawna il boss tramite MythicMobs nel punto di spawn configurato.
     * Se esiste già un boss attivo, lo rimuove prima.
     */
    public void spawnBoss() {
        // Rimuovi eventuale boss precedente
        if (activeBossUUID != null) {
            removeBoss();
        }

        World world = Bukkit.getWorld(config.getSpawnWorldName());
        if (world == null) {
            plugin.getLogger().warning("Mondo non trovato: " + config.getSpawnWorldName());
            return;
        }

        Location spawnLoc = new Location(world,
                config.getSpawnX(), config.getSpawnY(), config.getSpawnZ());

        Optional<MythicMob> mythicMobOpt = MythicBukkit.inst()
                .getMobManager()
                .getMythicMob(config.getMythicMobsName());

        if (mythicMobOpt.isEmpty()) {
            plugin.getLogger().severe("[WorldBoss] ERRORE: il mob \""
                    + config.getMythicMobsName()
                    + "\" non esiste in MythicMobs. Controlla config.yml.");
            return;
        }

        // Spawna tramite MythicMobs
        ActiveMob activeMob = MythicBukkit.inst()
                .getMobManager()
                .spawnMob(config.getMythicMobsName(),
                        BukkitAdapter.adapt(spawnLoc));

        if (activeMob == null) {
            plugin.getLogger().severe("Spawn del boss fallito (MythicMobs ha restituito null).");
            return;
        }

        LivingEntity le = (LivingEntity) BukkitAdapter.adapt(activeMob.getEntity());

        activeBossUUID = le.getUniqueId();
        isReturning    = false;

        // Salva subito l'UUID
        data.setBossUUID(activeBossUUID);
        data.save();

        // Broadcast
        broadcastColored(config.getMsgBossSpawned());
        plugin.getLogger().info("Boss spawnato: " + activeBossUUID);

        // ── Vita: delay di 1 tick ────────────────────────────────────────────
        // MythicMobs completa la propria inizializzazione della salute nello
        // stesso tick dello spawn, sovrascrivendo valori impostati subito dopo.
        // Aspettiamo 1 tick per applicare max-health e health DOPO MythicMobs.
        final UUID spawnedUUID = activeBossUUID;
        Bukkit.getScheduler().runTaskLater(plugin, () ->
                MythicBukkit.inst()
                        .getMobManager()
                        .getActiveMob(spawnedUUID)
                        .ifPresent(am -> {
                            LivingEntity boss = (LivingEntity) BukkitAdapter.adapt(am.getEntity());
                            NmsHealthUtil.applyHealth(boss, config.getMaxHealth());
                            plugin.getLogger().info(
                                    "Vita boss impostata a " + (long) config.getMaxHealth() + " HP.");
                        }), 1L);
    }

    /**
     * Rimuove il boss dal mondo (senza drop).
     */
    public void removeBoss() {
        if (activeBossUUID == null) return;

        Optional<ActiveMob> opt = MythicBukkit.inst()
                .getMobManager()
                .getActiveMob(activeBossUUID);

        opt.ifPresent(ActiveMob::remove);

        activeBossUUID = null;
        isReturning    = false;
    }

    // ── Vita ──────────────────────────────────────────────────────────────────

    /**
     * Ripristina la vita del boss al massimo configurato.
     */
    public void resetHealth() {
        if (activeBossUUID == null) return;
        MythicBukkit.inst()
                .getMobManager()
                .getActiveMob(activeBossUUID)
                .ifPresent(am -> {
                    LivingEntity boss = (LivingEntity) BukkitAdapter.adapt(am.getEntity());
                    NmsHealthUtil.applyHealth(boss, config.getMaxHealth());
                });
    }

    // ── Leash ─────────────────────────────────────────────────────────────────

    /**
     * Avvia il task periodico (ogni 20 tick = 1 secondo) che controlla
     * la distanza del boss dallo spawn point e gestisce il rientro.
     */
    public void startLeashTask() {
        leashTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickLeash, 20L, 20L);
    }

    private void tickLeash() {
        LivingEntity le = getBossEntity();
        if (le == null || le.isDead()) return;

        Location spawnLoc = getSpawnLocation();
        // Distanza 2D (ignora Y)
        double dx = le.getLocation().getX() - spawnLoc.getX();
        double dz = le.getLocation().getZ() - spawnLoc.getZ();
        double dist2D = Math.sqrt(dx * dx + dz * dz);

        if (dist2D > config.getLeashRange()) {
            // Fuori range → rientro
            isReturning = true;

            Optional<ActiveMob> opt = MythicBukkit.inst()
                    .getMobManager()
                    .getActiveMob(activeBossUUID);

            opt.ifPresent(am -> {
                // Cancella il target durante il rientro (a meno di aggro temporaneo attivo)
                if (temporaryAggroTask == null) {
                    am.setTarget(null);
                }
                // Pathfinding verso spawn tramite Paper Pathfinder API
                Entity entity = BukkitAdapter.adapt(am.getEntity());
                if (entity instanceof Mob mob) {
                    mob.getPathfinder().moveTo(spawnLoc, 1.2);
                }
            });

            // Broadcast throttled (max 1 ogni 30 secondi)
            long now = System.currentTimeMillis();
            if (now - lastOutOfRangeBroadcast >= 30_000L) {
                broadcastColored(config.getMsgBossOutOfRange());
                lastOutOfRangeBroadcast = now;
            }

        } else if (isReturning) {
            // Tornato nel range → ripristina comportamento normale
            isReturning = false;
        }
    }

    /**
     * Gestisce l'aggro temporaneo: se il boss sta rientrando e viene attaccato,
     * lo dirige verso l'attaccante per 5 secondi, poi riprende il percorso.
     */
    public void handleTemporaryAggro(Player attacker) {
        if (!isReturning) return;

        Optional<ActiveMob> opt = MythicBukkit.inst()
                .getMobManager()
                .getActiveMob(activeBossUUID);

        opt.ifPresent(am -> {
            // Cancella eventuale aggro precedente
            if (temporaryAggroTask != null) {
                temporaryAggroTask.cancel();
                temporaryAggroTask = null;
            }

            // Imposta il target sull'attaccante tramite MythicMobs
            am.setTarget(BukkitAdapter.adapt(attacker));

            // Dopo 5 secondi (100 tick) rimuove il target e riprende il rientro
            temporaryAggroTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (isReturning) {
                    am.setTarget(null);
                    Location spawnLoc = getSpawnLocation();
                    // Riprende il pathfinding verso spawn
                    Entity entity = BukkitAdapter.adapt(am.getEntity());
                    if (entity instanceof Mob mob) {
                        mob.getPathfinder().moveTo(spawnLoc, 1.2);
                    }
                }
                temporaryAggroTask = null;
            }, 100L);
        });
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    /**
     * Restituisce l'entità LivingEntity del boss, o null se non disponibile.
     */
    public LivingEntity getBossEntity() {
        if (activeBossUUID == null) return null;
        World world = Bukkit.getWorld(config.getSpawnWorldName());
        if (world == null) return null;
        Entity e = world.getEntity(activeBossUUID);
        if (e instanceof LivingEntity le && !le.isDead()) return le;
        return null;
    }

    public UUID getActiveBossUUID() { return activeBossUUID; }

    public boolean isReturning() { return isReturning; }

    public Location getSpawnLocation() {
        World world = Bukkit.getWorld(config.getSpawnWorldName());
        return new Location(world, config.getSpawnX(), config.getSpawnY(), config.getSpawnZ());
    }

    /**
     * Invia un messaggio broadcast con supporto colori (&) tramite Adventure API (non deprecated).
     */
    private void broadcastColored(String message) {
        Bukkit.broadcast(
                LegacyComponentSerializer.legacyAmpersand().deserialize(message)
        );
    }
}
