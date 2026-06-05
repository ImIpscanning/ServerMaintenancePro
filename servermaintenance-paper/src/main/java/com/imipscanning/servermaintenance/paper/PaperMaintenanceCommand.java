package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public final class PaperMaintenanceCommand implements CommandExecutor, TabCompleter {
    private final ServerMaintenancePaperPlugin plugin;

    public PaperMaintenanceCommand(ServerMaintenancePaperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(PermissionService.COMMAND_USE) && !sender.hasPermission(PermissionService.ADMIN)) {
            sender.sendMessage(plugin.services().messageService().component("errors.no_permission", java.util.Map.of(), "&cNo tienes permiso para usar esto."));
            return true;
        }
        plugin.rootCommand().execute(context(sender, label, args));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        return plugin.rootCommand().suggest(context(sender, label, args));
    }

    private CommandContext context(CommandSender sender, String label, String[] args) {
        String name = sender instanceof Player player ? player.getName() : "console";
        return new CommandContext(
            label,
            name,
            Arrays.asList(args),
            sender::hasPermission,
            sender::sendMessage,
            plugin.commandPlatform(),
            sender
        );
    }
}
