package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;
import java.util.Map;

public final class ReloadCommand extends AbstractSubCommand {
    public ReloadCommand(MaintenanceCommandServices services) {
        super(
            services,
            "reload",
            List.of("rl"),
            "Recarga configuracion y mensajes.",
            PermissionService.COMMAND_RELOAD,
            new CommandSyntax("/maint reload", "/maint reload"),
            "admin"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        context.platform().reload();
        replyKey(context, "success.reloaded", Map.of(), "&aConfiguracion recargada correctamente.");
        return CommandResult.ok();
    }
}
