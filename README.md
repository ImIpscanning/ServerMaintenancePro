<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:111827,50:374151,100:E5E7EB&height=210&section=header&text=ServerMaintenance%20Pro&fontSize=48&fontColor=FFFFFF&animation=fadeIn&fontAlignY=38&desc=Production-ready%20maintenance%20suite%20for%20Minecraft%20networks&descAlignY=58&descSize=15" alt="ServerMaintenance Pro Header" />

<img src="https://readme-typing-svg.demolab.com?font=JetBrains+Mono&size=19&duration=2600&pause=900&color=E5E7EB&center=true&vCenter=true&width=820&height=40&lines=Control+network+maintenance+from+Velocity.;Schedule+global+and+per-server+maintenance.;Redirect+players+with+fallback+routing.;Plan.+Notify.+Redirect.+Maintain." alt="Typing Animation" />

<p>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Platform-Velocity%20%7C%20Paper%20%7C%20Purpur-374151?style=for-the-badge" alt="Platforms" />
  <img src="https://img.shields.io/badge/Build-Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle" />
  <img src="https://img.shields.io/badge/Focus-Network%20Maintenance-111827?style=for-the-badge" alt="Network Maintenance" />
</p>

</div>

---

## Overview

**ServerMaintenance Pro** is a production-oriented maintenance suite for Minecraft networks.

It is designed to manage planned maintenance across **Velocity** and **Paper/Purpur** environments with global maintenance, per-server maintenance, scheduled countdowns, fallback routing, Discord alerts, GUI controls and synchronized state between proxy and backend servers.

Velocity acts as the main source of truth for network access control, while Paper/Purpur provides local administration, GUI tools and visual countdowns.

```diff
+ Global network maintenance
+ Per-server maintenance
+ Scheduled maintenance windows
+ Player redirection to fallback servers
+ Discord webhook notifications
+ Paper/Purpur GUI support
+ Velocity to Paper state synchronization
+ JSON state persistence

- Not an anticheat
- Not an anti-exploit plugin
- Not an auth/login system
- Not a firewall
- Not a ban system
```

---

## Features

```txt
Global maintenance mode
Per-backend maintenance mode
Scheduled maintenance with countdowns
Chat, title, actionbar and bossbar announcements
Join blocking for non-staff players
Server-switch blocking during maintenance
Staff bypass permissions
Fallback/lobby redirection
Clean kick message when no fallback is available
Discord webhook embeds
JSON state persistence
Decorated command hub
Paginated help menu
Advanced tab completion
Paper/Purpur inventory GUI
Velocity to Paper sync channel
Folia-friendly scheduler adapter
```

---

## Modules

```txt
servermaintenance-common
Shared models, services, storage, messages, placeholders,
countdowns, Discord logic, command framework and tests.

servermaintenance-velocity
Velocity proxy plugin, listeners, fallback routing, command adapter,
chat hub and sync publisher.

servermaintenance-paper
Paper/Purpur backend plugin, GUI, local commands, visual countdowns
and sync receiver.
```

---

## Build

### Requirements

```txt
Java 21
Gradle Wrapper included
```

### Linux / macOS

```bash
./gradlew build
```

### Windows

```powershell
.\gradlew.bat build
```

### Generated Jars

```txt
servermaintenance-velocity/build/libs/ServerMaintenancePro-Velocity.jar
servermaintenance-paper/build/libs/ServerMaintenancePro-Paper.jar
```

---

## Installation

### Velocity

```txt
1. Build the project.
2. Place ServerMaintenancePro-Velocity.jar inside the Velocity plugins folder.
3. Start the proxy once to generate the configuration files.
4. Configure fallback_servers with your real Velocity server names.
```

```txt
velocity/
└── plugins/
    └── ServerMaintenancePro-Velocity.jar
```

Generated files:

```txt
plugins/servermaintenancepro/config.yml
plugins/servermaintenancepro/messages.yml
```

### Paper / Purpur

```txt
1. Place ServerMaintenancePro-Paper.jar inside each backend plugins folder.
2. Start the server once to generate the files.
3. Set settings.server_name to the exact Velocity backend name.
4. Keep settings.sync_with_velocity enabled when Velocity is installed.
```

```txt
paper-server/
└── plugins/
    └── ServerMaintenancePro-Paper.jar
```

Generated files:

```txt
config.yml
messages.yml
gui.yml
```

---

## Fallback Servers

Fallback servers are used to redirect players before closing or blocking access to a backend server.

```yaml
fallback_servers:
  - "lobby"
  - "lobby2"
```

Fallbacks are tried in order.  
If a fallback server is also in maintenance, it is skipped.

If no fallback is available and `kick_if_no_fallback` is enabled, the player is disconnected with the configured maintenance message.

---

## Commands

Aliases:

```txt
/maintenance
/maint
```

### Velocity Commands

```txt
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

### Paper / Purpur Commands

```txt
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

### Examples

```txt
/maint on global Actualizacion general
/maint on survival Actualizando plugins
/maint schedule survival 10m Reinicio por optimizacion
/maint off survival
/maint status
/maint list
/maint hub
```

---

## Permissions

```txt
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

`servermaintenance.admin` implies command administration and bypass checks in the plugin logic.

---

## Discord Webhook

ServerMaintenance Pro can send Discord webhook embeds for maintenance events.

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

Test the webhook:

```txt
/maint discord test
```

Webhook URLs are never printed in player messages. HTTP failures are logged to console without crashing the plugin.

---

## Paper GUI

Paper/Purpur includes an inventory GUI for easier staff control.

```txt
/maint gui
/maint menu
/maint hub
```

The GUI is configured in:

```txt
gui.yml
```

Each GUI item can define:

```txt
slot
material
name
lore
command
suggest_command
permission
sound
action: close
```

Buttons can execute commands, suggest commands with click events, enforce permissions and play configured sounds.

---

## State Persistence

Maintenance state is saved as JSON.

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

State writes use a temporary file and an atomic move when the filesystem supports it.

If a state file becomes corrupt, it is quarantined with a `.corrupt-<timestamp>` suffix.

---

## Velocity And Paper Sync

Velocity publishes state and countdown messages through:

```txt
servermaintenance:sync
```

Message types:

```txt
STATE_UPDATE
COUNTDOWN
MAINTENANCE_ENABLED
MAINTENANCE_DISABLED
SCHEDULE_CREATED
SCHEDULE_CANCELLED
```

Paper receives these messages and mirrors local state for GUI, status commands and visual countdowns.

Velocity remains the source of truth for strong join and server-switch control.

---

## Folia Notes

The Paper module declares:

```yaml
folia-supported: true
```

Scheduled work is routed through a scheduler adapter with global, entity and async entry points.

Entity-facing visual work is dispatched through entity scheduler support when Folia APIs are available, with Bukkit scheduler fallback on normal Paper/Purpur.

---

## Production Recommendations

```txt
Install the Velocity jar on the proxy for real access control.
Install the Paper jar on backends where staff needs GUI or visual countdowns.
Keep fallback server names identical to Velocity server names.
Give bypass permissions only to trusted staff groups.
Keep Discord countdown alerts disabled unless repeated countdown messages are needed.
Back up maintenance-state.json before manual edits.
Test /maint schedule <server> 10s test on a staging network before production use.
```

---

## Troubleshooting

```txt
Players are not redirected
Confirm fallback_servers names exist in Velocity and are not also in maintenance.

Paper GUI shows local-only state
Confirm the Paper jar is installed, sync_with_velocity is true and at least one player is online for plugin messaging transport.

Discord test fails
Confirm discord.enabled is true and the webhook URL is complete.

Commands do not appear
Confirm the correct jar is installed on the correct platform.

Folia issues
Verify no other plugin is forcing unsafe sync Bukkit scheduler calls around the same workflow.
```

---

## Project Structure

```txt
ServerMaintenancePro/
├── .github/
│   └── workflows/
├── gradle/
│   └── wrapper/
├── servermaintenance-common/
├── servermaintenance-paper/
├── servermaintenance-velocity/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

---

## Technologies

<p align="center">
  <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/java/java-original.svg" width="46" height="46" alt="Java" />
  <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/gradle/gradle-original.svg" width="46" height="46" alt="Gradle" />
  <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/git/git-original.svg" width="46" height="46" alt="Git" />
  <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/github/github-original.svg" width="46" height="46" alt="GitHub" />
</p>

---

## Operational Philosophy

```txt
Plan.
Notify.
Redirect.
Maintain.
Restore.
```

ServerMaintenance Pro is designed to make network maintenance safer, cleaner and easier to coordinate across proxy and backend servers.

---

## Status

```diff
+ Velocity source-of-truth access control
+ Global and per-server maintenance
+ Scheduled countdowns
+ Fallback routing
+ Discord webhook alerts
+ Paper/Purpur GUI support
+ JSON state persistence
+ Velocity to Paper sync
+ Folia-friendly scheduler support
```

---

## Author

Developed by **ipscanning**.

```txt
Better maintenance control.
Cleaner staff workflow.
Safer network operations.
```

<div align="center">

<img src="https://readme-typing-svg.demolab.com?font=JetBrains+Mono&size=18&duration=2600&pause=1000&color=E5E7EB&center=true&vCenter=true&width=720&height=40&lines=Thanks+for+checking+out+ServerMaintenance+Pro.;Built+for+Minecraft+network+operations.;Plan.+Notify.+Redirect.+Maintain." alt="Footer Typing" />

<strong>ServerMaintenance Pro</strong> — Minecraft Network Maintenance Suite

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:E5E7EB,50:374151,100:111827&height=110&section=footer" alt="Footer" />

</div>
