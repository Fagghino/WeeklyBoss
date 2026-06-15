package com.franchino961.worldboss.listener;

import com.franchino961.worldboss.boss.BossManager;
import com.franchino961.worldboss.damage.DamageTracker;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.projectiles.ProjectileSource;

import java.util.UUID;

/**
 * Intercetta EntityDamageByEntityEvent per:
 * 1. Tracciare il danno inflitto al boss dai giocatori (diretto o tramite proiettile)
 * 2. Gestire l'aggro temporaneo durante il rientro al punto di spawn
 */
public class BossDamageListener implements Listener {

    private final BossManager bossManager;
    private final DamageTracker damageTracker;

    public BossDamageListener(BossManager bossManager, DamageTracker damageTracker) {
        this.bossManager   = bossManager;
        this.damageTracker = damageTracker;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        UUID bossUUID = bossManager.getActiveBossUUID();
        if (bossUUID == null) return;

        Entity damaged = event.getEntity();
        if (!damaged.getUniqueId().equals(bossUUID)) return;

        // Identifica il giocatore che ha inflitto il danno
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null) return;

        // Somma il danno finale (dopo armatura e incantesimi)
        damageTracker.addDamage(attacker.getUniqueId(), event.getFinalDamage());

        // Aggro temporaneo durante il rientro al punto di spawn
        if (bossManager.isReturning()) {
            bossManager.handleTemporaryAggro(attacker);
        }
    }

    /**
     * Risale al giocatore che ha causato il danno:
     * - Danno diretto → il Player stesso
     * - Proiettile    → lo shooter del proiettile se è un Player
     */
    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile) {
            ProjectileSource shooter = projectile.getShooter();
            if (shooter instanceof Player player) {
                return player;
            }
        }
        return null;
    }
}
