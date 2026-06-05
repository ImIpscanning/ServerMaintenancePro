package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Map;

public final class PaperPlayerListener implements Listener {
    private final ServerMaintenancePaperPlugin plugin;

    public PaperPlayerListener(ServerMaintenancePaperPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        MaintenanceTarget local = MaintenanceTarget.server(plugin.runtimeConfig().serverName());
        if (!plugin.services().maintenanceService().isEnabled(local)) {
            return;
        }
        plugin.services().maintenanceService().entry(local).ifPresent(entry -> event.getPlayer().sendMessage(plugin.services().messageService().component(
            "maintenance.local_status_join",
            Map.of("server", local.displayName(), "reason", entry.getReason()),
            "&eEste servidor esta marcado en mantenimiento. Razon: &f%reason%"
        )));
    }
}
