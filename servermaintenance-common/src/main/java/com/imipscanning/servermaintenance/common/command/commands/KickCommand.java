package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;

public final class KickCommand extends AbstractSubCommand {
    public KickCommand(MaintenanceCommandServices services) {
        super(
            services,
            "kick",
            List.of("expulsar"),
            "Expulsa jugadores de un servidor backend.",
            PermissionService.COMMAND_KICK,
            new CommandSyntax("/maint kick <server>", "/maint kick survival"),
            "server"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 1) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        String server = context.arg(0);
        if (!context.platform().serverExists(server)) {
            throw new CommandException("errors.invalid_server", "&cEse servidor no existe.");
        }
        context.platform().kickServer(server).thenAccept(count -> replyRaw(context, "&aJugadores expulsados/enviados desde &f" + server + "&a: &f" + count));
        return CommandResult.ok();
    }

    @Override
    public List<String> suggest(CommandContext context) {
        if (context.size() == 1) {
            return matching(context.platform().registeredServers(), context.arg(0));
        }
        return List.of();
    }
}
