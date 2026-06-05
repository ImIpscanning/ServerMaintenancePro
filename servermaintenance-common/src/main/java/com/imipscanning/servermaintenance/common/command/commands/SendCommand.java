package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;

public final class SendCommand extends AbstractSubCommand {
    public SendCommand(MaintenanceCommandServices services) {
        super(
            services,
            "send",
            List.of("move"),
            "Envia jugadores de un servidor a un fallback.",
            PermissionService.COMMAND_KICK,
            new CommandSyntax("/maint send <server> <fallback>", "/maint send survival lobby"),
            "server"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 2) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        String server = context.arg(0);
        String fallback = context.arg(1);
        if (!context.platform().serverExists(server) || !context.platform().serverExists(fallback)) {
            throw new CommandException("errors.invalid_server", "&cEse servidor no existe.");
        }
        context.platform().sendServer(server, fallback).thenAccept(count -> replyRaw(context, "&aJugadores enviados desde &f" + server + " &aa &f" + fallback + "&a: &f" + count));
        return CommandResult.ok();
    }

    @Override
    public List<String> suggest(CommandContext context) {
        if (context.size() == 1) {
            return matching(context.platform().registeredServers(), context.arg(0));
        }
        if (context.size() == 2) {
            return matching(context.platform().fallbackServers().isEmpty() ? context.platform().registeredServers() : context.platform().fallbackServers(), context.arg(1));
        }
        return List.of();
    }
}
