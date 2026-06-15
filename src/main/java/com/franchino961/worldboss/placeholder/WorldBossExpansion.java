package com.franchino961.worldboss.placeholder;

import com.franchino961.worldboss.damage.DamageTracker;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Espansione PlaceholderAPI che espone la top 10 della leaderboard danno.
 *
 * Placeholder disponibili:
 *   %worldboss_top_player_1%  ... %worldboss_top_player_10%
 *   %worldboss_top_damage_1%  ... %worldboss_top_damage_10%
 *
 * I valori sono riferiti alla sessione corrente (dall'ultimo reset).
 * Restituisce "" per posizioni non ancora occupate.
 */
public class WorldBossExpansion extends PlaceholderExpansion {

    private final DamageTracker damageTracker;

    /** Formattatore con separatore punti per le migliaia (IT locale). */
    private static final NumberFormat NUMBER_FORMAT =
            NumberFormat.getInstance(Locale.ITALY);

    static {
        NUMBER_FORMAT.setMaximumFractionDigits(0);
        NUMBER_FORMAT.setGroupingUsed(true);
    }

    public WorldBossExpansion(DamageTracker damageTracker) {
        this.damageTracker = damageTracker;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "worldboss";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Franchino961";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        // Rimane registrata anche quando il plugin viene disabilitato e riabilitato
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        // %worldboss_top_player_N%
        if (params.startsWith("top_player_")) {
            int pos = parsePosition(params.substring("top_player_".length()));
            if (pos < 1) return "";
            return getTopPlayerName(pos);
        }

        // %worldboss_top_damage_N%
        if (params.startsWith("top_damage_")) {
            int pos = parsePosition(params.substring("top_damage_".length()));
            if (pos < 1) return "";
            return getTopDamage(pos);
        }

        return null; // Placeholder non riconosciuto
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int parsePosition(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Nome del giocatore in posizione {@code pos} (1-based).
     * Restituisce "" se la posizione non è occupata.
     */
    private String getTopPlayerName(int pos) {
        List<Map.Entry<UUID, Double>> top = damageTracker.getTopN(10);
        if (pos > top.size()) return "";
        UUID uuid = top.get(pos - 1).getKey();
        OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
        String name = op.getName();
        return (name != null) ? name : uuid.toString();
    }

    /**
     * Danno del giocatore in posizione {@code pos} (1-based) formattato con separatori di migliaia.
     * Restituisce "" se la posizione non è occupata.
     */
    private String getTopDamage(int pos) {
        List<Map.Entry<UUID, Double>> top = damageTracker.getTopN(10);
        if (pos > top.size()) return "";
        double damage = top.get(pos - 1).getValue();
        return NUMBER_FORMAT.format((long) damage);
    }
}
