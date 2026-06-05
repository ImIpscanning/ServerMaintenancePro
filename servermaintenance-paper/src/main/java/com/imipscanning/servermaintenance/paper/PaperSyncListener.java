package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.model.CountdownAnnouncement;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.MaintenanceSyncMessage;
import com.imipscanning.servermaintenance.common.sync.SyncCodec;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.Instant;

public final class PaperSyncListener implements PluginMessageListener {
    private final ServerMaintenancePaperPlugin plugin;

    public PaperSyncListener(ServerMaintenancePaperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte @NotNull [] message) {
        if (!SyncCodec.CHANNEL.equals(channel) || !plugin.runtimeConfig().syncWithVelocity()) {
            return;
        }
        try {
            plugin.applySync(SyncCodec.decode(message));
        } catch (IllegalStateException ex) {
            plugin.loggerWrapper().warning("Mensaje sync invalido recibido desde Velocity: " + ex.getMessage());
        }
    }
}
