# Changelog - WeeklyBoss

All notable changes to the **WeeklyBoss** plugin will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.0.0] - 2026-06-01

### Added
- **Boss Spawning**: Spawns and tracks the weekly World Boss from MythicMobs.
- **Damage Tracking**: In-memory player damage tracking (including projectile sources) via `EntityDamageByEntityEvent`.
- **Leash System**: Automatic leash return pathfinding to spawn point when boss goes out of range, with temporary aggro mechanics.
- **Weekly Reset**: Scheduled weekly automatic reset of boss health and damage leaderboard.
- **PlaceholderAPI Integration**: Expansion with top 10 player name and damage placeholders (`%worldboss_top_player_<rank>%` and `%worldboss_top_damage_<rank>%`).
- **State Persistence**: Persistence for active boss UUID and last reset timestamp in `data.yml` to survive server restarts.
- **Configuration Validation**: Clear configuration validation at startup, disabling itself on invalid setup (missing world or invalid mob name).
- **Admin Commands**: Admin commands `/worldboss <spawn|reset|info|reload>` with permission `worldboss.admin`.

---

## Development Roadmap

### Phase 1 - Initial Release ✅
- Weekly World Boss with MythicMobs integration.
- Damage tracking leaderboard with PlaceholderAPI.
- Leash system and weekly auto-reset.

### Phase 2 - Expansion 📋
- Custom rewards for top damage-dealing players upon reset.
- Detailed multi-world support with multiple boss instances.
- Support for custom leash actions and behaviors.

---

*Format: [Version] - Date*
*Categories: Added, Changed, Fixed, Removed*
