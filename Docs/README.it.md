# 🔌 WorldBoss

[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)]()
[![Minecraft](https://img.shields.io/badge/Minecraft-1.20+-green.svg)](https://www.minecraft.net/)
[![Spigot](https://img.shields.io/badge/Spigot%2FPaper-1.20-orange.svg)](https://www.spigotmc.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](../LICENSE)

**WorldBoss** è un plugin Spigot/Paper per Minecraft 1.20+ che gestisce un World Boss settimanale basato su MythicMobs, con sistema di tracking del danno esposto tramite PlaceholderAPI.

[![en](https://img.shields.io/badge/lang-en-red.svg)](../README.md)
[![it](https://img.shields.io/badge/lang-it-green.svg)](README.it.md)

> 📝 **Changelog**: Consulta [CHANGELOG.it.md](CHANGELOG.it.md) per la cronologia delle versioni.

---

## ✨ Caratteristiche

- **👾 Integrazione con MythicMobs**: Spawna e gestisce un boss specifico dalla configurazione di MythicMobs.
- **🛡️ Leash Intelligente**: Impedisce al boss di allontanarsi troppo dall'arena. Attiva automaticamente la navigazione verso il punto di spawn con meccaniche di aggro temporaneo se i giocatori lo attaccano durante il rientro.
- **🔄 Reset Settimanale Automatico**: Ripristina periodicamente la vita del boss e la classifica dei danni in un giorno e un orario configurabili, avvisando i giocatori con un messaggio broadcast.
- **📊 Supporto PlaceholderAPI**: Si integra con PlaceholderAPI per esporre una classifica dei primi 10 giocatori per danno inflitto.
- **💾 Salvataggio dello Stato**: Salva e ripristina automaticamente l'UUID del boss attivo e il timestamp dell'ultimo reset nel file `data.yml` per sopravvivere ai riavvii del server.
- **🔬 Gestione Errori Avanzata**: Si disattiva automaticamente e logga errori chiari in console se il mondo o il mob di MythicMobs configurato non sono validi, garantendo la stabilità del server.

---

## 📦 Requisiti

- **Java**: 17 o superiore
- **Server**: Spigot 1.20.x o Paper 1.20.x (consigliato Paper per migliori performance)
- **Dipendenze**:
  - [MythicMobs](https://www.spigotmc.org/resources/mythicmobs.5702/) v5.x (Free o Premium)
  - [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) v2.11.x

---

## 🚀 Installazione

1. Scarica l'ultima release `WorldBoss-1.0.0.jar` dalla sezione [Releases](../../releases).
2. Posiziona il file JAR nella cartella `plugins/` del tuo server.
3. Assicurati che le dipendenze richieste (**MythicMobs** e **PlaceholderAPI**) siano installate.
4. Riavvia il server per generare automaticamente i file di configurazione di default.
5. Modifica `plugins/WorldBoss/config.yml` secondo le tue preferenze.
6. Ricarica la configurazione del plugin usando il comando `/worldboss reload`.

---

## 🎮 Comandi

| Comando | Descrizione | Permesso | Default |
|---------|-------------|----------|---------|
| `/worldboss spawn` | Spawna il boss manualmente (sostituisce l'eventuale boss attivo) | `worldboss.admin` | OP |
| `/worldboss reset` | Forza il reset immediato della vita del boss e della classifica danni | `worldboss.admin` | OP |
| `/worldboss info` | Mostra la vita attuale del boss, le coordinate e la top 10 danni | `worldboss.admin` | OP |
| `/worldboss reload` | Ricarica il file `config.yml` senza riavviare il server | `worldboss.admin` | OP |

---

## 🔑 Permessi

| Permesso | Descrizione | Default |
|----------|-------------|---------|
| `worldboss.admin` | Accesso completo a tutti i comandi amministrativi del plugin | OP |

---

## ⚙️ Configurazione

### config.yml

Ecco il file di configurazione principale generato in `plugins/WorldBoss/config.yml`:

```yaml
boss:
  # Nome interno del mob in MythicMobs (deve corrispondere esattamente)
  mythicmobs-name: "WorldDragon"

  # Punto di spawn
  spawn:
    world: "world"
    x: 0.5
    y: 64
    z: 0.5

  # Range massimo dal punto di spawn (in blocchi) prima che si attivi il leash
  leash-range: 150

  # Vita massima del boss (in HP interni, 2 HP = 1 cuore)
  # Esempio: 100000 = 50.000 cuori
  max-health: 100000

# Reset settimanale
reset:
  # Giorno del reset: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
  day: MONDAY
  # Ora del reset in formato HH:mm (fuso orario del server)
  time: "00:00"
  # Messaggio inviato a tutti i giocatori al momento del reset
  broadcast-message: "&c[WorldBoss] Il boss si è rigenerato! &7Tornate a combatterlo!"

# Messaggi generali del plugin
messages:
  boss-spawned: "&a[WorldBoss] Il boss è apparso nel mondo!"
  boss-out-of-range: "&e[WorldBoss] Il boss sta tornando al suo territorio..."
```

### data.yml

File contenente gli stati persistenti a runtime, salvato in `plugins/WorldBoss/data.yml`. Non modificare manualmente:

```yaml
# UUID dell'entità boss attualmente attiva in gioco
boss-uuid: "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"

# Timestamp ISO-8601 dell'ultimo reset eseguito
last-reset: "2026-01-15T00:00:00"
```

---

## 📖 Come Funziona

### Tracciamento Danno & Classifica
- Il plugin registra il danno inflitto al boss dai giocatori (sia direttamente che tramite proiettili) utilizzando l'evento `EntityDamageByEntityEvent`.
- Accumula il danno finale (dopo le riduzioni dell'armatura) in un database in-memory per la sessione settimanale corrente.
- La classifica dei danni viene azzerata automaticamente all'orario di reset configurato.

### Meccanismo di Leash Intelligente
- Un task viene eseguito ogni **20 tick (1 secondo)** per calcolare la distanza orizzontale 2D (ignorando l'altezza per gestire terreni irregolari) tra il boss e il suo spawn point.
- Se la distanza supera il valore `leash-range`:
  - Il boss entra in modalità di rientro (`isReturning = true`).
  - Il suo bersaglio viene cancellato e naviga verso lo spawn tramite le API di MythicMobs.
  - L'avviso di rientro è limitato a un massimo di una volta ogni **30 secondi** per evitare spam.
  - Se un giocatore attacca il boss durante il rientro, questo risponderà all'attacco per **5 secondi** (aggro temporaneo) prima di riprendere la strada verso casa.

### Reset Settimanale
- Un task controlla ogni **60 tick (1 minuto)** se il giorno e l'ora correnti corrispondono a quelli impostati in configurazione.
- In caso positivo, ripristina la vita del boss, cancella la classifica danni, invia l'annuncio broadcast e aggiorna la data di `last-reset` in `data.yml` per prevenire doppi reset.

---

## 🔬 Dettagli Tecnici

### Panoramica dell'Architettura

```
WorldBoss
├── WorldBossPlugin.java            ← Entry point: registra manager, comandi e task
├── config/
│   └── ConfigManager.java          ← Caricamento e validazione della configurazione
├── data/
│   └── DataManager.java            ← Lettura e scrittura dello stato persistente (data.yml)
├── boss/
│   ├── BossManager.java            ← Gestione spawn, leash e recupero UUID all'avvio
│   └── BossResetTask.java          ← Task di controllo periodico per il reset settimanale
├── damage/
│   └── DamageTracker.java          ← Registri dei danni in memoria e sorting top-10
├── listener/
│   └── BossDamageListener.java     ← Listener dei danni ed aggro temporaneo durante il rientro
└── placeholder/
    └── WorldBossExpansion.java     ← Espansione PAPI per la classifica dei danni
```

### Flusso Evento (Registrazione Danno)
```
EntityDamageByEntityEvent triggerato
→ L'entità colpita è il World Boss (controllo tramite UUID)?
  → SÌ
    → Chi ha inflitto il danno è un Player o un Projectile scagliato da un Player?
      → SÌ
        → Recupera il danno finale (event.getFinalDamage())
        → Somma il danno al totale del giocatore in DamageTracker
        → Interrompe il rientro se isReturning è true (aggro temporaneo per 5 secondi)
```

---

## 🗂️ Struttura del Progetto

```
WeeklyBoss/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/franchino961/worldboss/
│       │       ├── WorldBossPlugin.java
│       │       ├── boss/
│       │       │   ├── BossManager.java
│       │       │   └── BossResetTask.java
│       │       ├── command/
│       │       │   └── WorldBossCommand.java
│       │       ├── config/
│       │       │   └── ConfigManager.java
│       │       ├── damage/
│       │       │   └── DamageTracker.java
│       │       ├── data/
│       │       │   └── DataManager.java
│       │       ├── listener/
│       │       │   └── BossDamageListener.java
│       │       ├── placeholder/
│       │       │   └── WorldBossExpansion.java
│       │       └── util/
│       │           └── NmsHealthUtil.java
│       └── resources/
│           ├── config.yml
│           └── plugin.yml
├── Docs/
│   ├── CHANGELOG.en.md
│   ├── CHANGELOG.it.md
│   ├── README.it.md
│   └── Worldboss_plugin_spec.md
├── LICENSE
├── pom.xml
└── README.md
```

---

## 🔨 Compilazione

Compila il codice sorgente usando Maven:
```bash
git clone https://github.com/franchino961/WeeklyBoss.git
cd WeeklyBoss
mvn clean package
```
Il file `.jar` compilato sarà generato in `target/WorldBoss-1.0.0.jar`.

---

## 📚 Dipendenze Maven

```xml
<repositories>
    <!-- Paper -->
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
    <!-- MythicMobs -->
    <repository>
        <id>lumine-releases</id>
        <url>https://mvn.lumine.io/repository/maven-public/</url>
    </repository>
    <!-- PlaceholderAPI -->
    <repository>
        <id>placeholderapi</id>
        <url>https://repo.extendedclip.com/content/repositories/placeholderapi/</url>
    </repository>
</repositories>

<dependencies>
    <!-- Paper API -->
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.20.4-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
    <!-- MythicMobs -->
    <dependency>
        <groupId>io.lumine</groupId>
        <artifactId>Mythic-Dist</artifactId>
        <version>5.6.1</version>
        <scope>provided</scope>
    </dependency>
    <!-- PlaceholderAPI -->
    <dependency>
        <groupId>me.clip</groupId>
        <artifactId>placeholderapi</artifactId>
        <version>2.11.6</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

---

## 🔗 Integrazione PlaceholderAPI

Per mostrare la classifica dei primi 10 giocatori, registra l'espansione e utilizza questi placeholder:

| Placeholder | Tipo Ritorno | Descrizione |
|-------------|--------------|-------------|
| `%worldboss_top_player_<posizione>%` | `String` | Nome del giocatore alla posizione specificata (1-10) |
| `%worldboss_top_damage_<posizione>%` | `String` | Danno totale del giocatore alla posizione specificata (1-10) |

*Nota: Il danno è formattato con il punto come separatore delle migliaia (es. `1.234.567`). Le posizioni vuote restituiscono una stringa vuota (`""`).*

### Esempio configurazione Ologrammi (es. DecentHolograms):
```
&6&lTOP WEEKLY BOSS DAMAGE
&e1. &f%worldboss_top_player_1% &7- &c%worldboss_top_damage_1%
&e2. &f%worldboss_top_player_2% &7- &c%worldboss_top_damage_2%
&e3. &f%worldboss_top_player_3% &7- &c%worldboss_top_damage_3%
```

---

## ❓ FAQ

**Q: Il plugin è compatibile con Paper?**  
A: Sì, funziona sia con Spigot che con Paper (si consiglia l'uso di Paper).

**Q: Le statistiche vengono salvate in caso di riavvio del server?**  
A: Le statistiche rimangono in memoria durante la sessione settimanale corrente. Sopravvivono ai riavvii del server perché l'UUID del boss e il timestamp dell'ultimo reset vengono persistiti, ma si azzerano al raggiungimento del reset programmato.

**Q: I giocatori possono uccidere il boss?**  
A: Di base, la vita del boss configurata in `config.yml` dovrebbe essere impostata a un valore estremamente alto in modo che non possa essere ucciso prima del reset settimanale.

---

## 🐛 Risoluzione Problemi

### Il plugin si disattiva all'avvio
- Verifica che **MythicMobs** e **PlaceholderAPI** siano installati e caricati correttamente sul server.
- Assicurati che il nome del mondo in `config.yml` esista.
- Assicurati che il nome del mob specificato in `config.yml` esista nei file di configurazione di MythicMobs.

### Il boss spawna più di una volta
- Il plugin legge l'UUID del boss da `data.yml`. Se cancelli il file `data.yml` o se il boss viene eliminato esternamente al plugin, al riavvio successivo verrà spawnato un nuovo boss.

---

## 📄 Licenza

Questo progetto è rilasciato sotto licenza **MIT** — vedi il file [LICENSE](../LICENSE) per i dettagli.

---

## 👤 Autore

**Franchino961** — [GitHub](https://github.com/franchino961)

---

## 🤝 Contributi

I contributi sono benvenuti!
- Apri una [Issue](../../issues) per segnalare bug o suggerire nuove feature.
- Apri una [Pull Request](../../pulls) per contribuire direttamente al codice.

---

## 💬 Supporto

- 🐛 [Apri una Issue su GitHub](../../issues)
- 💬 Discord: `franchino961`
