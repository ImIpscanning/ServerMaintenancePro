package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandArgumentParser;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.util.ColorFormatter;

import java.util.List;

public final class BroadcastCommand extends AbstractSubCommand {
    public BroadcastCommand(MaintenanceCommandServices services) {
        super(
            services,
            "broadcast",
            List.of("bc"),
            "Envia un aviso local de mantenimiento.",
            PermissionService.ADMIN,
            new CommandSyntax("/maint broadcast <message>", "/maint broadcast &eReinicio en 5 minutos"),
            "admin"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 1) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        String message = CommandArgumentParser.reason(context, 0);
        context.platform().broadcast(ColorFormatter.component(services.messageService().prefix() + message));
        replyRaw(context, "&aBroadcast enviado.");
        return CommandResult.ok();
    }
}
