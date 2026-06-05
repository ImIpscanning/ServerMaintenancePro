package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.config.DiscordSettings;
import com.imipscanning.servermaintenance.common.config.MaintenanceSettings;
import com.imipscanning.servermaintenance.common.config.YamlConfig;
import com.imipscanning.servermaintenance.common.util.TimeParser;

import java.time.Duration;
import java.util.List;

public final class PaperConfigLoader {
    private PaperConfigLoader() {
    }

    public static PaperRuntimeConfig load(YamlConfig config) {
        MaintenanceSettings settings = new MaintenanceSettings();
        settings.setPersistState(config.getBoolean("settings.persist_state", true));
        settings.setStorageFile(config.getString("settings.storage_file", "maintenance-state.json"));
        settings.setDefaultReason(config.getString("settings.default_reason", "Servidor en mantenimiento."));
        settings.setFallbackServers(List.of());
        List<Duration> thresholds = config.getStringList("countdown.announce_times").stream()
            .map(TimeParser::parse)
            .flatMap(java.util.Optional::stream)
            .sorted(java.util.Comparator.reverseOrder())
            .toList();
        if (thresholds.isEmpty()) {
            thresholds = List.of(Duration.ofMinutes(5), Duration.ofMinutes(1), Duration.ofSeconds(30), Duration.ofSeconds(10), Duration.ofSeconds(5), Duration.ofSeconds(1));
        }
        settings.setCountdownTimes(thresholds);

        DiscordSettings discord = new DiscordSettings();
        discord.setEnabled(config.getBoolean("discord.enabled", false));
        discord.setWebhookUrl(config.getString("discord.webhook_url", ""));
        discord.setUsername(config.getString("discord.username", "ServerMaintenance"));
        settings.setDiscord(discord);

        return new PaperRuntimeConfig(
            settings,
            config.getString("settings.server_name", "survival"),
            config.getBoolean("settings.sync_with_velocity", true),
            config.getBoolean("settings.visual_countdown", true),
            new PaperRuntimeConfig.VisualOptions(
                config.getBoolean("visuals.chat", true),
                config.getBoolean("visuals.title", true),
                config.getBoolean("visuals.actionbar", true),
                config.getBoolean("visuals.bossbar", true),
                config.getString("visuals.bossbar_color", "RED"),
                config.getString("visuals.bossbar_style", "SOLID")
            ),
            new PaperRuntimeConfig.HubOptions(
                config.getBoolean("hub.gui_enabled", true),
                config.getBoolean("hub.chat_hub_enabled", true),
                config.getBoolean("hub.open_gui_when_using_maint_without_args", true)
            ),
            new PaperRuntimeConfig.SoundOptions(
                config.getBoolean("sounds.enabled", true),
                config.getString("sounds.click", "UI_BUTTON_CLICK"),
                config.getString("sounds.error", "ENTITY_VILLAGER_NO"),
                config.getString("sounds.success", "ENTITY_EXPERIENCE_ORB_PICKUP")
            )
        );
    }
}
