package com.imipscanning.servermaintenance.velocity;

import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class VelocityMaintenanceCommand implements SimpleCommand {
    private final ServerMaintenanceVelocityPlugin plugin;

    public VelocityMaintenanceCommand(ServerMaintenanceVelocityPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Invocation invocation) {
        plugin.rootCommand().execute(context(invocation.source(), invocation.arguments()));
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        return plugin.rootCommand().suggest(context(invocation.source(), invocation.arguments()));
    }

    @Override
    public CompletableFuture<List<String>> suggestAsync(Invocation invocation) {
        return CompletableFuture.completedFuture(suggest(invocation));
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        CommandSource source = invocation.source();
        return source.hasPermission(PermissionService.COMMAND_USE) || source.hasPermission(PermissionService.ADMIN);
    }

    private CommandContext context(CommandSource source, String[] args) {
        String name = source instanceof Player player ? player.getUsername() : "console";
        return new CommandContext(
            "maint",
            name,
            Arrays.asList(args),
            source::hasPermission,
            source::sendMessage,
            plugin.commandPlatform(),
            source
        );
    }
}
