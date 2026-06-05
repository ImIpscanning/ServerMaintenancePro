# ServerMaintenance Pro

ServerMaintenance Pro is a production-oriented maintenance suite for Minecraft networks. Velocity is the source of truth for access control, global state, per-server maintenance, schedules, fallback routing and Discord alerts. Paper/Purpur provides local administration, GUI controls and visual countdowns.

## What It Is Not

ServerMaintenance Pro is not an anticheat, anti-exploit, login/auth plugin, account protection system, firewall or ban system. It is an operations plugin for planned network maintenance.

## Features

- Global network maintenance from Velocity.
- Per-backend maintenance for individual servers.
- Scheduled maintenance with automatic countdowns.
- Countdown announcements through chat, title, actionbar and bossbar.
- Join blocking and server-switch blocking for non-staff players.
- Staff bypass permissions for global and server maintenance.
- Fallback/lobby redirection before closing a backend.
- Clean kick message when no fallback is available.
- Discord webhook embeds for enable, disable, schedule, cancel, countdown and tests.
- JSON state persistence with safe temporary-file writes.
- Decorated command hub and paginated help.
- Advanced tab completion for subcommands, servers, players, fallbacks and common times.
- Paper/Purpur inventory GUI with configurable items and actions.
- Velocity to Paper sync over `servermaintenance:sync`.
- Folia-friendly Paper scheduler adapter with global/entity/async entry points.

## Modules

- `servermaintenance-common`: models, services, storage, messages, placeholders, countdowns, Discord, command framework and tests.
- `servermaintenance-velocity`: proxy plugin, listeners, fallback routing, command adapter, chat hub and sync publisher.
- `servermaintenance-paper`: backend plugin, GUI, local commands, visual countdowns and sync receiver.

## Build

Requirements:

- Java 21.
- No system Gradle installation required; use the wrapper.

```bash
./gradlew build
```

Generated jars:

- `servermaintenance-velocity/build/libs/ServerMaintenancePro-Velocity.jar`
- `servermaintenance-paper/build/libs/ServerMaintenancePro-Paper.jar`

On Windows:

```powershell
.\gradlew.bat build
```

## Installation

Velocity:

1. Build the project.
2. Put `ServerMaintenancePro-Velocity.jar` in the Velocity `plugins` folder.
3. Start the proxy once to generate `plugins/servermaintenancepro/config.yml` and `messages.yml`.
4. Configure `fallback_servers` to match your Velocity server names.

Paper/Purpur:

1. Put `ServerMaintenancePro-Paper.jar` in each backend `plugins` folder where you want GUI/visual support.
2. Start the server once to generate `config.yml`, `messages.yml` and `gui.yml`.
3. Set `settings.server_name` to the Velocity backend name for that server.
4. Keep `settings.sync_with_velocity: true` when Velocity is installed.

## Fallback Servers

Velocity config:

```yaml
fallback_servers:
  - "lobby"
  - "lobby2"
```

Fallbacks are tried in order. A fallback that is also in maintenance is skipped. If no fallback is available and `kick_if_no_fallback` is true, the player is disconnected with the configured maintenance message.

## Commands

Aliases:

- `/maintenance`
- `/maint`

Velocity commands:

```text
/maint
/maint help [page|category]
/maint hub
/maint menu
/maint status
/maint reload
/maint on global <reason>
/maint off global
/maint on <server> <reason>
/maint off <server>
/maint schedule global <time> <reason>
/maint schedule <server> <time> <reason>
/maint cancel global
/maint cancel <server>
/maint kick <server>
/maint send <server> <fallback>
/maint list
/maint bypass check <player>
/maint discord test
```

Paper/Purpur commands:

```text
/maint
/maint help
/maint status
/maint reload
/maint localstatus
/maint broadcast <message>
/maint gui
/maint menu
/maint hub
```

Examples:

```text
/maint on global Actualizacion general
/maint on survival Actualizando plugins
/maint schedule survival 10m Reinicio por optimizacion
/maint off survival
/maint status
/maint list
/maint hub
```

## Permissions

```text
servermaintenance.admin
servermaintenance.bypass.global
servermaintenance.bypass.server
servermaintenance.command.use
servermaintenance.command.reload
servermaintenance.command.schedule
servermaintenance.command.cancel
servermaintenance.command.status
servermaintenance.command.kick
servermaintenance.command.discord
servermaintenance.command.gui
servermaintenance.command.hub
```

`servermaintenance.admin` implies command administration and bypass checks in plugin logic.

## Discord Webhook

Enable in Velocity `config.yml`:

```yaml
discord:
  enabled: true
  webhook_url: "https://discord.com/api/webhooks/..."
  username: "ServerMaintenance"
  notify_on_enable: true
  notify_on_disable: true
  notify_on_schedule: true
  notify_on_cancel: true
  notify_on_countdown: false
  cooldown_seconds: 15
```

Test it:

```text
/maint discord test
```

Webhook URLs are never printed in player messages. HTTP failures are logged to console without crashing the plugin.

## Paper GUI

Use:

```text
/maint gui
/maint menu
/maint hub
```

The GUI is configured in `gui.yml`. Each item supports:

- `slot`
- `material`
- `name`
- `lore`
- `command`
- `suggest_command`
- `permission`
- `sound`
- `action: close`

Buttons execute commands, suggest commands with click events, enforce permissions and play configured sounds.

## State Persistence

State is saved as JSON:

```json
{
  "global": {
    "enabled": true,
    "reason": "Actualizacion general",
    "enabledBy": "Admin123",
    "enabledAt": 1710000000000
  },
  "servers": {},
  "schedules": {}
}
```

Writes use a temporary file and an atomic move when the filesystem supports it. Corrupt state files are quarantined with a `.corrupt-<timestamp>` suffix.

## Velocity And Paper Sync

Velocity publishes state and countdown messages over:

```text
servermaintenance:sync
```

Message types:

- `STATE_UPDATE`
- `COUNTDOWN`
- `MAINTENANCE_ENABLED`
- `MAINTENANCE_DISABLED`
- `SCHEDULE_CREATED`
- `SCHEDULE_CANCELLED`

Paper receives these messages and mirrors local state for GUI/status/visual countdowns. Velocity remains the source of truth for strong join and server-switch control.

## Folia Notes

The Paper module declares `folia-supported: true` and routes scheduled work through `SchedulerAdapter`. Entity-facing visual work is dispatched through entity scheduler support when Folia APIs are available, with Bukkit scheduler fallback on normal Paper/Purpur.

## Production Recommendations

- Install the Velocity jar on the proxy for real access control.
- Install the Paper jar on backends where staff needs GUI or visual countdowns.
- Keep fallback server names identical to Velocity server names.
- Give bypass permissions only to trusted staff groups.
- Keep Discord countdown alerts disabled unless you really want repeated countdown messages.
- Back up `maintenance-state.json` before manual edits.
- Test `/maint schedule <server> 10s test` on a staging network before first production use.

## Troubleshooting

- Players are not redirected: confirm `fallback_servers` names exist in Velocity and are not also in maintenance.
- Paper GUI shows local-only state: confirm the Paper jar is installed, `sync_with_velocity` is true and at least one player is online for plugin messaging transport.
- Discord test fails: confirm `discord.enabled` is true and the webhook URL is complete.
- Commands do not appear: confirm the jar matches the platform, Velocity jar on Velocity and Paper jar on Paper/Purpur.
- Folia issues: verify no other plugin is forcing unsafe sync Bukkit scheduler calls around the same workflow.
