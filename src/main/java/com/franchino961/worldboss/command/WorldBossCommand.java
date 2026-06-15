package com.franchino961.worldboss.command;

import com.franchino961.worldboss.WorldBossPlugin;
import com.franchino961.worldboss.boss.BossManager;
import com.franchino961.worldboss.config.ConfigManager;
import com.franchino961.worldboss.damage.DamageTracker;
import com.franchino961.worldboss.data.DataManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Gestisce i sottocomandi di /worldboss:
 *   spawn  – spawna (o re-spawna) il boss manualmente
 *   reset  – forza il reset immediato vita + leaderboard
 *   info   – mostra vita, posizione e top 10 danni
 *   reload – ricarica config.yml senza riavviare
 */
public class WorldBossCommand implements CommandExecutor, TabCompleter {

    private static final String PERM = "worldboss.admin";

    private static final NumberFormat NUMBER_FORMAT =
            NumberFormat.getInstance(Locale.ITALY);

    static {
        NUMBER_FORMAT.setMaximumFractionDigits(0);
        NUMBER_FORMAT.setGroupingUsed(true);
    }

    private final WorldBossPlugin plugin;
    private final BossManager bossManager;
    private final DamageTracker damageTracker;
    private final ConfigManager config;
    private final DataManager data;

    // Accesso al BossResetTask per poter eseguire performReset()
    // Lo recuperiamo dal plugin per evitare dipendenze circolari
    public WorldBossCommand(WorldBossPlugin plugin,
                            BossManager bossManager,
                            DamageTracker damageTracker,
                            ConfigManager config,
                            DataManager data) {
        this.plugin        = plugin;
        this.bossManager   = bossManager;
        this.damageTracker = damageTracker;
        this.config        = config;
        this.data          = data;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {

        if (!sender.hasPermission(PERM)) {
            sender.sendMessage(color("&cNon hai i permessi per usare questo comando."));
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "spawn"  -> handleSpawn(sender);
            case "reset"  -> handleReset(sender);
            case "info"   -> handleInfo(sender);
            case "reload" -> handleReload(sender);
            default       -> sendUsage(sender);
        }

        return true;
    }

    // ── Sottocomandi ──────────────────────────────────────────────────────────

    private void handleSpawn(CommandSender sender) {
        bossManager.spawnBoss();
        sender.sendMessage(color("&a[WorldBoss] Boss spawnato con successo."));
    }

    private void handleReset(CommandSender sender) {
        // Recupera il BossResetTask dal plugin e chiama performReset
        // Eseguiamo il reset in-line per semplicità (stessa logica)
        bossManager.resetHealth();
        damageTracker.clear();

        Bukkit.broadcast(
                LegacyComponentSerializer.legacyAmpersand().deserialize(config.getResetBroadcastMessage())
        );

        data.setLastReset(java.time.LocalDateTime.now());
        data.save();

        sender.sendMessage(color("&a[WorldBoss] Reset eseguito: vita boss ripristinata e leaderboard azzerata."));
        plugin.getLogger().info("Reset manuale eseguito da " + sender.getName());
    }

    private void handleInfo(CommandSender sender) {
        sender.sendMessage(color("&6&l=== WorldBoss Info ==="));

        LivingEntity boss = bossManager.getBossEntity();
        if (boss == null) {
            sender.sendMessage(color("&cIl boss non è attualmente in gioco."));
        } else {
            double health    = boss.getHealth(); // salute Bukkit (cappata a 2048, usata solo come indicatore)
            double maxHealth = config.getMaxHealth(); // valore reale da config (gestito da MythicMobs)
            double x = boss.getLocation().getX();
            double y = boss.getLocation().getY();
            double z = boss.getLocation().getZ();

            sender.sendMessage(color("&eVita: &f" + NUMBER_FORMAT.format((long) health)
                    + " / " + NUMBER_FORMAT.format((long) maxHealth)));
            sender.sendMessage(color("&ePosizione: &f"
                    + String.format("%.1f, %.1f, %.1f", x, y, z)
                    + " (" + boss.getWorld().getName() + ")"));
            sender.sendMessage(color("&eStato rientro: &f" + (bossManager.isReturning() ? "SÌ" : "NO")));
        }

        sender.sendMessage(color("&6&l--- Top 10 Danni ---"));
        List<Map.Entry<UUID, Double>> top = damageTracker.getTopN(10);
        if (top.isEmpty()) {
            sender.sendMessage(color("&7Nessun dato di danno disponibile."));
        } else {
            for (int i = 0; i < top.size(); i++) {
                UUID uuid   = top.get(i).getKey();
                double dmg  = top.get(i).getValue();
                String name = Bukkit.getOfflinePlayer(uuid).getName();
                if (name == null) name = uuid.toString();
                sender.sendMessage(color("&e" + (i + 1) + ". &f" + name
                        + " &7— &c" + NUMBER_FORMAT.format((long) dmg)));
            }
        }
    }

    private void handleReload(CommandSender sender) {
        config.reload();
        sender.sendMessage(color("&a[WorldBoss] config.yml ricaricato con successo."));
        plugin.getLogger().info("Config ricaricata da " + sender.getName());
    }

    // ── Tab Completer ─────────────────────────────────────────────────────────

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender,
                                                @NotNull Command command,
                                                @NotNull String alias,
                                                @NotNull String[] args) {
        if (!sender.hasPermission(PERM)) return List.of();

        if (args.length == 1) {
            String prefix = args[0].toLowerCase();
            return Arrays.asList("spawn", "reset", "info", "reload")
                    .stream()
                    .filter(s -> s.startsWith(prefix))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(color("&6[WorldBoss] Uso: &f/worldboss <spawn|reset|info|reload>"));
    }

    private String color(String msg) {
        // Converte i codici & in §, pronti per sendMessage(String)
        return net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
                .legacySection()
                .serialize(LegacyComponentSerializer.legacyAmpersand().deserialize(msg));
    }
}
