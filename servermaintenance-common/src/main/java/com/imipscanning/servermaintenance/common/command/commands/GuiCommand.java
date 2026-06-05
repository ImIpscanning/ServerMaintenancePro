package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;

public final class GuiCommand extends AbstractSubCommand {
    public GuiCommand(MaintenanceCommandServices services) {
        super(
            services,
            "gui",
            List.of(),
            "Abre la GUI administrativa en Paper/Purpur.",
            PermissionService.COMMAND_GUI,
            new CommandSyntax("/maint gui", "/maint gui"),
            "admin"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (!context.platform().supportsGui()) {
            context.platform().openHub(context);
            return CommandResult.ok();
        }
        context.platform().openGui(context);
        return CommandResult.ok();
    }
}
