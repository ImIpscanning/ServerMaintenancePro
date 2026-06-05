package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.model.CountdownAnnouncement;
import com.imipscanning.servermaintenance.common.util.TimeFormatter;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;

public final class VisualCountdownService {
    private final ServerMaintenancePaperPlugin plugin;

    public VisualCountdownService(ServerMaintenancePaperPlugin plugin) {
        this.plugin = plugin;
    }

    public void show(CountdownAnnouncement announcement) {
        if (!plugin.runtimeConfig().visualCountdown()) {
            return;
        }
        String time = TimeFormatter.formatShort(announcement.remaining());
        Component message = plugin.services().messageService().component(
            "maintenance.countdown",
            Map.of(
                "target", announcement.target().displayName(),
                "server", announcement.target().displayName(),
                "time", time,
                "countdown", time,
                "reason", announcement.reason()
            ),
            "&eMantenimiento de &f%target% &een &c%time%&e. Razon: &f%reason%"
        );
        if (plugin.runtimeConfig().visuals().chat()) {
            Bukkit.getConsoleSender().sendMessage(message);
        }
        BossBar bossBar = null;
        if (plugin.runtimeConfig().visuals().bossbar()) {
            bossBar = BossBar.bossBar(message, 1.0f, bossColor(), bossOverlay());
        }
        BossBar finalBossBar = bossBar;
        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.scheduler().runEntity(player, () -> sendToPlayer(player, message, finalBossBar));
        }
        if (finalBossBar != null) {
            plugin.scheduler().runLater(() -> Bukkit.getOnlinePlayers().forEach(player -> plugin.scheduler().runEntity(player, () -> player.hideBossBar(finalBossBar))), 100L);
        }
    }

    private void sendToPlayer(Player player, Component message, BossBar bossBar) {
        if (plugin.runtimeConfig().visuals().chat()) {
            player.sendMessage(message);
        }
        if (plugin.runtimeConfig().visuals().actionbar()) {
            player.sendActionBar(message);
        }
        if (plugin.runtimeConfig().visuals().title()) {
            player.showTitle(Title.title(Component.text("ServerMaintenance Pro"), message, Title.Times.times(Duration.ofMillis(250), Duration.ofSeconds(3), Duration.ofMillis(500))));
        }
        if (bossBar != null) {
            player.showBossBar(bossBar);
        }
    }

    private BossBar.Color bossColor() {
        try {
            return BossBar.Color.valueOf(plugin.runtimeConfig().visuals().bossbarColor().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return BossBar.Color.RED;
        }
    }

    private BossBar.Overlay bossOverlay() {
        String configured = plugin.runtimeConfig().visuals().bossbarStyle().toUpperCase(Locale.ROOT);
        if ("SEGMENTED_6".equals(configured)) {
            return BossBar.Overlay.NOTCHED_6;
        }
        if ("SEGMENTED_10".equals(configured)) {
            return BossBar.Overlay.NOTCHED_10;
        }
        if ("SEGMENTED_12".equals(configured)) {
            return BossBar.Overlay.NOTCHED_12;
        }
        if ("SEGMENTED_20".equals(configured)) {
            return BossBar.Overlay.NOTCHED_20;
        }
        return BossBar.Overlay.PROGRESS;
    }
}
