package com.franchino961.worldboss.docs;

import com.franchino961.worldboss.WorldBossPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Genera (o sovrascrive) i file di documentazione nella cartella del plugin
 * ogni volta che il plugin viene abilitato:
 *
 *   plugins/WorldBoss/PLACEHOLDERS.md  – elenco e spiegazione di tutti i placeholder
 *   plugins/WorldBoss/README.md        – guida al funzionamento del plugin
 */
public class DocsGenerator {

    private final WorldBossPlugin plugin;

    public DocsGenerator(WorldBossPlugin plugin) {
        this.plugin = plugin;
    }

    /** Genera entrambi i file. Sovrascrive eventuali versioni precedenti. */
    public void generate() {
        plugin.getDataFolder().mkdirs();
        writePlaceholders();
        writeReadme();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PLACEHOLDERS.md
    // ─────────────────────────────────────────────────────────────────────────

    private void writePlaceholders() {
        File file = new File(plugin.getDataFolder(), "PLACEHOLDERS.md");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            pw.println("# WorldBoss — Placeholder PlaceholderAPI");
            pw.println();
            pw.println("Tutti i placeholder sono forniti dall'espansione `worldboss` e richiedono");
            pw.println("[PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) installato sul server.");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Panoramica");
            pw.println();
            pw.println("I placeholder espongono la **top 10** dei giocatori che hanno inflitto più danno");
            pw.println("al boss nella **sessione corrente** (dal l'ultimo reset settimanale o dall'avvio del server).");
            pw.println("Vengono azzerati automaticamente ad ogni reset settimanale.");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Elenco placeholder");
            pw.println();
            pw.println("### Nome giocatore per posizione");
            pw.println();
            pw.println("| Placeholder | Tipo | Descrizione |");
            pw.println("|---|---|---|");
            for (int i = 1; i <= 10; i++) {
                pw.printf("| `%%worldboss_top_player_%d%%` | `String` | Nome del giocatore al %d° posto per danno |%n", i, i);
            }
            pw.println();
            pw.println("### Danno totale per posizione");
            pw.println();
            pw.println("| Placeholder | Tipo | Descrizione |");
            pw.println("|---|---|---|");
            for (int i = 1; i <= 10; i++) {
                pw.printf("| `%%worldboss_top_damage_%d%%` | `String` | Danno totale del giocatore al %d° posto |%n", i, i);
            }
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Formato del danno");
            pw.println();
            pw.println("Il danno viene restituito come **numero intero con il punto come separatore delle migliaia**.");
            pw.println();
            pw.println("Esempi:");
            pw.println("- `1.234`");
            pw.println("- `15.234`");
            pw.println("- `1.204.876`");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Valori vuoti");
            pw.println();
            pw.println("Se una posizione non è ancora occupata (es. solo 3 giocatori hanno combattuto");
            pw.println("e si richiede `%worldboss_top_player_5%`), il placeholder restituisce una **stringa vuota** `\"\"`.");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Esempi di utilizzo");
            pw.println();
            pw.println("### Ologramma (HolographicDisplays / DecentHolograms)");
            pw.println("```");
            pw.println("&6&l TOP DANNI AL BOSS");
            pw.println("&e1. %worldboss_top_player_1% &f— &c%worldboss_top_damage_1%");
            pw.println("&e2. %worldboss_top_player_2% &f— &c%worldboss_top_damage_2%");
            pw.println("&e3. %worldboss_top_player_3% &f— &c%worldboss_top_damage_3%");
            pw.println("```");
            pw.println();
            pw.println("### Scoreboard / TAB plugin");
            pw.println("```");
            pw.println("&6Top Danno Boss:");
            pw.println("&e#1 &f%worldboss_top_player_1%  &c%worldboss_top_damage_1%");
            pw.println("&e#2 &f%worldboss_top_player_2%  &c%worldboss_top_damage_2%");
            pw.println("```");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Plugin compatibili");
            pw.println();
            pw.println("I placeholder funzionano in qualsiasi plugin che supporta PlaceholderAPI:");
            pw.println();
            pw.println("- HolographicDisplays");
            pw.println("- DecentHolograms");
            pw.println("- CMI");
            pw.println("- TAB");
            pw.println("- ScoreboardPlugin");
            pw.println("- AnimatedScoreboard");
            pw.println("- FeatherBoard");
            pw.println("- E qualsiasi altro plugin PAPI-compatibile");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("*Generato automaticamente da WorldBoss v1.0.0*");
        } catch (IOException e) {
            plugin.getLogger().warning("Impossibile scrivere PLACEHOLDERS.md: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // README.md
    // ─────────────────────────────────────────────────────────────────────────

    private void writeReadme() {
        File file = new File(plugin.getDataFolder(), "README.md");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            pw.println("# WorldBoss — Guida al Plugin");
            pw.println();
            pw.println("| Campo | Valore |");
            pw.println("|---|---|");
            pw.println("| **Versione** | 1.0.0 |");
            pw.println("| **Autore** | Franchino961 |");
            pw.println("| **API target** | Paper/Spigot 1.20.x |");
            pw.println("| **Dipendenze** | MythicMobs 5.x, PlaceholderAPI 2.11.x |");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Cos'è WorldBoss?");
            pw.println();
            pw.println("WorldBoss è un plugin Paper/Spigot che gestisce un **boss settimanale persistente**");
            pw.println("basato su MythicMobs. Il boss ha una vita talmente alta da non poter essere ucciso");
            pw.println("in condizioni normali. Ogni settimana la vita viene resettata e una leaderboard");
            pw.println("esposta tramite PlaceholderAPI mostra i 10 giocatori che hanno inflitto più danno.");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Funzionalità");
            pw.println();
            pw.println("### 1. Spawn automatico del boss");
            pw.println();
            pw.println("- All'avvio del server il plugin cerca il boss tramite l'UUID salvato in `data.yml`.");
            pw.println("- Se il boss è ancora in vita, viene ricollegato senza spawnarne un secondo.");
            pw.println("- Se non viene trovato (server riavviato dopo morte o primo avvio), ne spawna uno nuovo");
            pw.println("  nel punto configurato in `config.yml`.");
            pw.println();
            pw.println("### 2. Leash — Rientro al territorio");
            pw.println();
            pw.println("- Il boss ha un **range massimo** configurabile (`leash-range` in blocchi).");
            pw.println("- Se viene trascinato oltre quel range, entra in **modalità rientro**:");
            pw.println("  - Smette di attaccare.");
            pw.println("  - Cammina autonomamente verso il punto di spawn.");
            pw.println("  - Viene inviato un messaggio broadcast (max 1 ogni 30 secondi).");
            pw.println("- Appena rientra nel range, torna al comportamento normale.");
            pw.println("- **Eccezione:** se viene attaccato durante il rientro, si volta brevemente");
            pw.println("  sull'attaccante per 5 secondi, poi riprende il percorso.");
            pw.println();
            pw.println("### 3. Reset settimanale");
            pw.println();
            pw.println("- Ogni settimana (giorno e ora configurabili) il plugin esegue automaticamente:");
            pw.println("  1. Ripristina la vita del boss al massimo.");
            pw.println("  2. Azzera la leaderboard danno.");
            pw.println("  3. Invia un messaggio broadcast a tutti i giocatori online.");
            pw.println("- Il timestamp dell'ultimo reset viene salvato in `data.yml` per evitare doppi reset.");
            pw.println();
            pw.println("### 4. Tracking del danno");
            pw.println();
            pw.println("- Ogni danno inflitto al boss viene registrato per giocatore.");
            pw.println("- Supporta sia il **danno diretto** (spada, ascia, ecc.) sia quello tramite **proiettili**");
            pw.println("  (frecce, tridenti, ecc.).");
            pw.println("- Il danno registrato è quello **finale** (dopo armatura e incantesimi).");
            pw.println("- I dati sono in memoria durante la sessione e si azzerano al reset.");
            pw.println();
            pw.println("### 5. Leaderboard via PlaceholderAPI");
            pw.println();
            pw.println("- La top 10 è accessibile tramite i placeholder `%worldboss_top_player_N%` e");
            pw.println("  `%worldboss_top_damage_N%` (vedi `PLACEHOLDERS.md` per i dettagli completi).");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Comandi");
            pw.println();
            pw.println("Tutti i comandi richiedono il permesso `worldboss.admin` (default: OP).");
            pw.println();
            pw.println("| Comando | Descrizione |");
            pw.println("|---|---|");
            pw.println("| `/worldboss spawn` | Spawna (o re-spawna) il boss manualmente, rimuovendo quello esistente |");
            pw.println("| `/worldboss reset` | Forza il reset immediato: vita ripristinata + leaderboard azzerata |");
            pw.println("| `/worldboss info` | Mostra in chat: vita attuale, posizione, stato rientro e top 10 danni |");
            pw.println("| `/worldboss reload` | Ricarica `config.yml` senza riavviare il server |");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## File di configurazione");
            pw.println();
            pw.println("### `config.yml`");
            pw.println();
            pw.println("```yaml");
            pw.println("boss:");
            pw.println("  mythicmobs-name: \"WorldDragon\"   # Nome interno del mob in MythicMobs");
            pw.println("  spawn:");
            pw.println("    world: \"world\"                  # Nome del mondo");
            pw.println("    x: 0.5");
            pw.println("    y: 64");
            pw.println("    z: 0.5");
            pw.println("  leash-range: 150                  # Range massimo in blocchi (2D)");
            pw.println("  max-health: 100000                # HP interni (2 HP = 1 cuore)");
            pw.println();
            pw.println("reset:");
            pw.println("  day: MONDAY                       # Giorno della settimana del reset");
            pw.println("  time: \"00:00\"                     # Ora del reset (HH:mm, timezone server)");
            pw.println("  broadcast-message: \"&c[WorldBoss] Il boss si è rigenerato!\"");
            pw.println();
            pw.println("messages:");
            pw.println("  boss-spawned: \"&a[WorldBoss] Il boss è apparso nel mondo!\"");
            pw.println("  boss-out-of-range: \"&e[WorldBoss] Il boss sta tornando al suo territorio...\"");
            pw.println("```");
            pw.println();
            pw.println("### `data.yml`");
            pw.println();
            pw.println("Generato automaticamente. **Non modificare manualmente.**");
            pw.println();
            pw.println("```yaml");
            pw.println("boss-uuid: \"xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx\"  # UUID del boss in gioco");
            pw.println("last-reset: \"2024-01-15T00:00:00\"                  # Timestamp ultimo reset");
            pw.println("```");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Permessi");
            pw.println();
            pw.println("| Permesso | Default | Descrizione |");
            pw.println("|---|---|---|");
            pw.println("| `worldboss.admin` | OP | Accesso a tutti i comandi `/worldboss` |");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Dipendenze richieste");
            pw.println();
            pw.println("| Plugin | Versione | Note |");
            pw.println("|---|---|---|");
            pw.println("| [MythicMobs](https://www.mythicmobs.net/) | 5.x | Spawning e AI del boss |");
            pw.println("| [PlaceholderAPI](https://www.spigotmc.org/resources/6245/) | 2.11.x | Esposizione placeholder |");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("## Note importanti");
            pw.println();
            pw.println("- Il boss **non viene mai ucciso** by design: la vita è abbastanza alta da garantirlo");
            pw.println("  in condizioni normali. Usa `/worldboss reset` come valvola di sicurezza.");
            pw.println("- **MythicMobs** gestisce autonomamente AI, abilità e aspetto del boss.");
            pw.println("  WorldBoss si occupa solo di spawn, leash, reset vita, tracking danno e placeholder.");
            pw.println("- La **leaderboard è in-memory**: non viene salvata su disco tra un reset e l'altro.");
            pw.println("  Solo UUID boss e timestamp reset sopravvivono ai riavvii.");
            pw.println("- Il jar finale prodotto da `mvn package` si chiama `WorldBoss-1.0.0.jar`");
            pw.println("  e va copiato nella cartella `plugins/` del server.");
            pw.println();
            pw.println("---");
            pw.println();
            pw.println("*Generato automaticamente da WorldBoss v1.0.0 — per la documentazione completa dei");
            pw.println("placeholder vedi `PLACEHOLDERS.md` nella stessa cartella.*");
        } catch (IOException e) {
            plugin.getLogger().warning("Impossibile scrivere README.md: " + e.getMessage());
        }
    }
}
