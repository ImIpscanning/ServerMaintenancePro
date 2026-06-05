package com.imipscanning.servermaintenance.velocity;

import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;

import java.util.Map;
import java.util.Optional;

public final class VelocityMaintenanceListener {
    private final ServerMaintenanceVelocityPlugin plugin;

    public VelocityMaintenanceListener(ServerMaintenanceVelocityPlugin plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onLogin(LoginEvent event) {
        if (!plugin.services().maintenanceService().isEnabled(MaintenanceTarget.global())) {
            return;
        }
        Player player = event.getPlayer();
        if (plugin.permissionService().canBypassGlobal(player::hasPermission) && plugin.runtimeConfig().settings().isAllowBypassJoin()) {
            return;
        }
        Component denial = plugin.globalDeniedMessage();
        event.setResult(ResultedEvent.ComponentResult.denied(denial));
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        Player player = event.getPlayer();
        if (plugin.services().maintenanceService().isEnabled(MaintenanceTarget.global())
            && plugin.permissionService().canBypassGlobal(player::hasPermission)) {
            player.sendMessage(plugin.services().messageService().component(
                "maintenance.bypass_notice",
                Map.of("target", "global"),
                "&eEntraste usando bypass de mantenimiento global."
            ));
        }
    }

    @Subscribe
    public void onServerPreConnect(ServerPreConnectEvent event) {
        RegisteredServer targetServer = event.getOriginalServer();
        String target = targetServer.getServerInfo().getName();
        MaintenanceTarget maintenanceTarget = MaintenanceTarget.server(target);
        if (!plugin.services().maintenanceService().isEnabled(maintenanceTarget)) {
            return;
        }
        Player player = event.getPlayer();
        if (plugin.permissionService().canBypassServer(player::hasPermission)) {
            player.sendMessage(plugin.services().messageService().component(
                "maintenance.bypass_notice",
                Map.of("target", target),
                "&eEntraste usando bypass de mantenimiento para &f%target%&e."
            ));
            return;
        }

        Optional<RegisteredServer> fallback = plugin.findFallback(target);
        if (plugin.runtimeConfig().settings().isRedirectToFallback() && fallback.isPresent()) {
            event.setResult(ServerPreConnectEvent.ServerResult.allowed(fallback.get()));
            player.sendMessage(plugin.serverDeniedMessage(target));
            return;
        }

        event.setResult(ServerPreConnectEvent.ServerResult.denied());
        Component message = plugin.serverDeniedMessage(target);
        if (player.getCurrentServer().isEmpty() && plugin.runtimeConfig().settings().isKickIfNoFallback()) {
            player.disconnect(message);
        } else {
            player.sendMessage(message);
        }
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        // Registered for operational visibility and future audit integrations.
    }

    @Subscribe
    public void onProxyPing(ProxyPingEvent event) {
        if (!plugin.runtimeConfig().proxyPingEnabled()) {
            return;
        }
        if (!plugin.services().maintenanceService().isEnabled(MaintenanceTarget.global())) {
            return;
        }
        event.setPing(event.getPing().asBuilder()
            .description(plugin.globalDeniedMessage())
            .build());
    }
}
