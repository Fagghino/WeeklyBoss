# Changelog - WeeklyBoss

Tutte le modifiche rilevanti al plugin **WeeklyBoss** saranno documentate in questo file.

Il formato è basato su [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
e questo progetto segue il [Versionamento Semantico](https://semver.org/spec/v2.0.0.html).

---

## [1.0.0] - 2026-06-01

### Aggiunto
- **Spawn Boss**: Spawn e tracciamento del World Boss settimanale da MythicMobs.
- **Tracciamento Danni**: Tracciamento in memoria dei danni dei giocatori (incluse le fonti dei proiettili) tramite `EntityDamageByEntityEvent`.
- **Sistema Leash**: Pathfinding di rientro automatico allo spawn point (leash) quando il boss esce dal range, con meccaniche di aggro temporaneo.
- **Reset Settimanale**: Reset settimanale programmato automatico della vita del boss e della classifica danni.
- **Integrazione PlaceholderAPI**: Espansione con placeholder per nome e danno dei primi 10 giocatori (`%worldboss_top_player_<rank>%` e `%worldboss_top_damage_<rank>%`).
- **Persistenza Stato**: Persistenza dell'UUID del boss attivo e del timestamp dell'ultimo reset nel file `data.yml` per sopravvivere ai riavvii del server.
- **Validazione Configurazione**: Validazione della configurazione all'avvio, con disattivazione del plugin in caso di setup errato (mondo mancante o mob inesistente).
- **Comandi Admin**: Comandi admin `/worldboss <spawn|reset|info|reload>` con permesso `worldboss.admin`.

---

## Roadmap di Sviluppo

### Fase 1 - Prima Release ✅
- World Boss settimanale con integrazione MythicMobs.
- Classifica danni con PlaceholderAPI.
- Sistema leash e reset automatico settimanale.

### Fase 2 - Espansione 📋
- Ricompense personalizzate per i migliori giocatori al reset.
- Supporto multi-mondo avanzato con più istanze di boss.
- Supporto per azioni ed effetti personalizzati durante il leash.

---

*Formato: [Versione] - Data*
*Categorie: Aggiunto, Modificato, Risolto, Rimosso*
