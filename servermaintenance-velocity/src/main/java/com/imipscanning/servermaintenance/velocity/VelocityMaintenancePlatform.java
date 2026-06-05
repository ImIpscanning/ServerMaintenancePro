package com.imipscanning.servermaintenance.velocity;

import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandPlatform;
import com.imipscanning.servermaintenance.common.model.HubButton;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class VelocityMaintenancePlatform implements CommandPlatform {
    private final ServerMaintenanceVelocityPlugin plugin;

    public VelocityMaintenancePlatform(ServerMaintenanceVelocityPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public Collection<String> registeredServers() {
        return plugin.proxy().getAllServers().stream()
            .map(server -> server.getServerInfo().getName())
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();
    }

    @Override
    public Collection<String> onlinePlayers() {
        return plugin.proxy().getAllPlayers().stream()
            .map(Player::getUsername)
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();
    }

    @Override
    public List<String> fallbackServers() {
        return plugin.runtimeConfig().settings().getFallbackServers();
    }

    @Override
    public boolean serverExists(String server) {
        return plugin.proxy().getServer(server).isPresent();
    }

    @Override
    public boolean playerOnline(String player) {
        return plugin.proxy().getPlayer(player).isPresent();
    }

    @Override
    public void reload() {
        plugin.reloadPlugin();
    }

    @Override
    public void openHub(CommandContext context) {
        if (!plugin.runtimeConfig().hubEnabled()) {
            context.reply(plugin.services().messageService().component("errors.invalid_usage", java.util.Map.of(), "&cHub desactivado en configuracion."));
            return;
        }
        List<HubButton> buttons = plugin.services().hubService().buttons(context.permissionChecker(), showOnlyAllowedHubButtons());
        plugin.services().chatMenu().render(buttons, context.permissionChecker()).forEach(context::reply);
    }

    @Override
    public void openGui(CommandContext context) {
        context.reply(plugin.services().messageService().component("errors.invalid_usage", java.util.Map.of(), "&eLa GUI solo esta disponible en Paper/Purpur. Usa &f/maint hub&e."));
        openHub(context);
    }

    @Override
    public void broadcast(Component component) {
        plugin.proxy().sendMessage(component);
    }

    @Override
    public CompletableFuture<Integer> kickServer(String server) {
        return CompletableFuture.completedFuture(plugin.movePlayersFromServer(server, true));
    }

    @Override
    public CompletableFuture<Integer> sendServer(String server, String fallback) {
        return CompletableFuture.completedFuture(plugin.sendPlayers(server, fallback));
    }

    @Override
    public CompletableFuture<BypassStatus> bypassStatus(String player) {
        return CompletableFuture.completedFuture(plugin.proxy().getPlayer(player)
            .map(found -> new BypassStatus(
                found.getUsername(),
                found.hasPermission(PermissionService.BYPASS_GLOBAL) || found.hasPermission(PermissionService.ADMIN),
                found.hasPermission(PermissionService.BYPASS_SERVER) || found.hasPermission(PermissionService.ADMIN),
                found.hasPermission(PermissionService.ADMIN)
            ))
            .orElse(new BypassStatus(player, false, false, false)));
    }

    @Override
    public void maintenanceEnabled(MaintenanceTarget target, CommandContext context) {
        if (!target.isGlobal() && plugin.runtimeConfig().settings().isSendPlayersOnServerMaintenance()) {
            int affected = plugin.movePlayersFromServer(target.name(), true);
            context.reply(plugin.services().messageService().component(
                "success.sent_to_fallback",
                java.util.Map.of("server", target.displayName(), "count", affected),
                "&aJugadores procesados en &f%server%&a: &f%count%"
            ));
        }
    }

    @Override
    public String localServerName() {
        return "velocity";
    }

    @Override
    public boolean supportsGui() {
        return false;
    }

    @Override
    public boolean showOnlyAllowedHubButtons() {
        return plugin.runtimeConfig().hubShowOnlyAllowed();
    }
}
