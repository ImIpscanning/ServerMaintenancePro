package com.imipscanning.servermaintenance.velocity;

import com.imipscanning.servermaintenance.common.config.DiscordSettings;
import com.imipscanning.servermaintenance.common.config.MaintenanceSettings;
import com.imipscanning.servermaintenance.common.config.YamlConfig;
import com.imipscanning.servermaintenance.common.util.TimeParser;

import java.time.Duration;
import java.util.List;

public final class VelocityConfigLoader {
    private VelocityConfigLoader() {
    }

    public static VelocityRuntimeConfig load(YamlConfig config) {
        MaintenanceSettings settings = new MaintenanceSettings();
        settings.setLanguage(config.getString("settings.language", "es"));
        settings.setPersistState(config.getBoolean("settings.persist_state", true));
        settings.setStorageFile(config.getString("settings.storage_file", "maintenance-state.json"));
        settings.setDefaultReason(config.getString("settings.default_reason", "Servidor en mantenimiento."));
        settings.setAllowBypassJoin(config.getBoolean("settings.allow_bypass_join", true));
        settings.setRedirectToFallback(config.getBoolean("settings.redirect_to_fallback", true));
        settings.setKickIfNoFallback(config.getBoolean("settings.kick_if_no_fallback", true));
        settings.setSendPlayersOnServerMaintenance(config.getBoolean("settings.send_players_on_server_maintenance", true));
        settings.setKeepBypassPlayersInside(config.getBoolean("settings.keep_bypass_players_inside", true));
        settings.setFallbackServers(config.getStringList("fallback_servers"));
        List<Duration> thresholds = config.getStringList("countdown.announce_times").stream()
            .map(TimeParser::parse)
            .flatMap(java.util.Optional::stream)
            .sorted(java.util.Comparator.reverseOrder())
            .toList();
        if (thresholds.isEmpty()) {
            thresholds = List.of(
                Duration.ofMinutes(30),
                Duration.ofMinutes(15),
                Duration.ofMinutes(10),
                Duration.ofMinutes(5),
                Duration.ofMinutes(1),
                Duration.ofSeconds(30),
                Duration.ofSeconds(10),
                Duration.ofSeconds(5),
                Duration.ofSeconds(4),
                Duration.ofSeconds(3),
                Duration.ofSeconds(2),
                Duration.ofSeconds(1)
            );
        }
        settings.setCountdownTimes(thresholds);

        DiscordSettings discord = new DiscordSettings();
        discord.setEnabled(config.getBoolean("discord.enabled", false));
        discord.setWebhookUrl(config.getString("discord.webhook_url", ""));
        discord.setUsername(config.getString("discord.username", "ServerMaintenance"));
        discord.setAvatarUrl(config.getString("discord.avatar_url", ""));
        discord.setNotifyOnEnable(config.getBoolean("discord.notify_on_enable", true));
        discord.setNotifyOnDisable(config.getBoolean("discord.notify_on_disable", true));
        discord.setNotifyOnSchedule(config.getBoolean("discord.notify_on_schedule", true));
        discord.setNotifyOnCancel(config.getBoolean("discord.notify_on_cancel", true));
        discord.setNotifyOnCountdown(config.getBoolean("discord.notify_on_countdown", false));
        discord.setCooldownSeconds(config.getInt("discord.cooldown_seconds", 15));
        settings.setDiscord(discord);

        return new VelocityRuntimeConfig(
            settings,
            config.getBoolean("countdown.enabled", true),
            config.getBoolean("hub.enabled", true),
            config.getBoolean("hub.show_only_allowed_buttons", true),
            config.getBoolean("proxy_ping.enabled", false)
        );
    }
}
