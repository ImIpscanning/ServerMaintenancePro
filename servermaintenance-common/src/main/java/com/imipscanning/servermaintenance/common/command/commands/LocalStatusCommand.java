package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;

public final class LocalStatusCommand extends AbstractSubCommand {
    public LocalStatusCommand(MaintenanceCommandServices services) {
        super(
            services,
            "localstatus",
            List.of("local"),
            "Muestra el estado del servidor local.",
            PermissionService.COMMAND_STATUS,
            new CommandSyntax("/maint localstatus", "/maint localstatus"),
            "server"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        String local = context.platform().localServerName();
        boolean enabled = services.maintenanceService().isEnabled(MaintenanceTarget.server(local));
        replyRaw(context, services.messageService().decorationLine());
        replyRaw(context, "&b&lServerMaintenance Pro &8>> &fLocal");
        replyRaw(context, "&7Servidor: &f" + local);
        replyRaw(context, "&7Estado: " + (enabled ? "&cEn mantenimiento" : "&aDisponible"));
        services.maintenanceService().entry(MaintenanceTarget.server(local))
            .filter(entry -> !entry.getReason().isBlank())
            .ifPresent(entry -> replyRaw(context, "&7Razon: &f" + entry.getReason()));
        replyRaw(context, services.messageService().decorationLine());
        return CommandResult.ok();
    }
}
