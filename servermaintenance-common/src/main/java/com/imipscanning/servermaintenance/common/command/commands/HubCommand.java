package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;

public final class HubCommand extends AbstractSubCommand {
    public HubCommand(MaintenanceCommandServices services) {
        super(
            services,
            "hub",
            List.of("menu", "panel"),
            "Abre el hub interactivo.",
            PermissionService.COMMAND_HUB,
            new CommandSyntax("/maint hub", "/maint hub"),
            "admin"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        context.platform().openHub(context);
        return CommandResult.ok();
    }
}
