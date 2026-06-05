package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandPlatform;
import com.imipscanning.servermaintenance.common.model.HubButton;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class PaperMaintenancePlatform implements CommandPlatform {
    private final ServerMaintenancePaperPlugin plugin;

    public PaperMaintenancePlatform(ServerMaintenancePaperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public Collection<String> registeredServers() {
        return List.of(plugin.runtimeConfig().serverName());
    }

    @Override
    public Collection<String> onlinePlayers() {
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    @Override
    public List<String> fallbackServers() {
        return List.of();
    }

    @Override
    public boolean serverExists(String server) {
        return server != null && !server.isBlank();
    }

    @Override
    public boolean playerOnline(String player) {
        return Bukkit.getPlayerExact(player) != null;
    }

    @Override
    public void reload() {
        plugin.reloadPlugin();
    }

    @Override
    public void openHub(CommandContext context) {
        if (plugin.runtimeConfig().hub().openGuiWhenUsingMaintWithoutArgs()
            && context.nativeSender() instanceof Player player
            && plugin.runtimeConfig().hub().guiEnabled()) {
            plugin.guiMenu().open(player);
            return;
        }
        if (!plugin.runtimeConfig().hub().chatHubEnabled()) {
            context.reply(plugin.services().messageService().component("errors.invalid_usage", java.util.Map.of(), "&cHub de chat desactivado."));
            return;
        }
        List<HubButton> buttons = plugin.services().hubService().buttons(context.permissionChecker(), showOnlyAllowedHubButtons());
        plugin.services().chatMenu().render(buttons, context.permissionChecker()).forEach(context::reply);
    }

    @Override
    public void openGui(CommandContext context) {
        if (!(context.nativeSender() instanceof Player player)) {
            context.reply(plugin.services().messageService().component("errors.invalid_usage", java.util.Map.of(), "&cSolo un jugador puede abrir la GUI."));
            return;
        }
        if (!plugin.runtimeConfig().hub().guiEnabled()) {
            context.reply(plugin.services().messageService().component("errors.invalid_usage", java.util.Map.of(), "&cGUI desactivada en configuracion."));
            return;
        }
        plugin.guiMenu().open(player);
    }

    @Override
    public void broadcast(Component component) {
        Bukkit.getConsoleSender().sendMessage(component);
        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.scheduler().runEntity(player, () -> player.sendMessage(component));
        }
    }

    @Override
    public CompletableFuture<Integer> kickServer(String server) {
        if (!server.equalsIgnoreCase(plugin.runtimeConfig().serverName())) {
            return CompletableFuture.completedFuture(0);
        }
        Component message = plugin.services().messageService().component("maintenance.join_denied_server", java.util.Map.of("server", server, "reason", "Mantenimiento"), "&cServidor en mantenimiento.");
        int count = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!plugin.services().permissionService().canBypassServer(player::hasPermission)) {
                plugin.scheduler().runEntity(player, () -> player.kick(message));
                count++;
            }
        }
        return CompletableFuture.completedFuture(count);
    }

    @Override
    public CompletableFuture<Integer> sendServer(String server, String fallback) {
        return CompletableFuture.completedFuture(0);
    }

    @Override
    public CompletableFuture<BypassStatus> bypassStatus(String player) {
        Player found = Bukkit.getPlayerExact(player);
        if (found == null) {
            return CompletableFuture.completedFuture(new BypassStatus(player, false, false, false));
        }
        return CompletableFuture.completedFuture(new BypassStatus(
            found.getName(),
            found.hasPermission(PermissionService.BYPASS_GLOBAL) || found.hasPermission(PermissionService.ADMIN),
            found.hasPermission(PermissionService.BYPASS_SERVER) || found.hasPermission(PermissionService.ADMIN),
            found.hasPermission(PermissionService.ADMIN)
        ));
    }

    @Override
    public void maintenanceEnabled(MaintenanceTarget target, CommandContext context) {
        if (!target.isGlobal() && target.name().equalsIgnoreCase(plugin.runtimeConfig().serverName())) {
            broadcast(plugin.services().messageService().component(
                "success.server_enabled",
                java.util.Map.of("server", target.displayName(), "reason", "Mantenimiento"),
                "&aMantenimiento activado para &f%server%&a."
            ));
        }
    }

    @Override
    public String localServerName() {
        return plugin.runtimeConfig().serverName();
    }

    @Override
    public boolean supportsGui() {
        return true;
    }

    @Override
    public boolean showOnlyAllowedHubButtons() {
        return true;
    }
}
