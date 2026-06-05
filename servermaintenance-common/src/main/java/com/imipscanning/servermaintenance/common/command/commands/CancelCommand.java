package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandArgumentParser;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.service.ServiceResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CancelCommand extends AbstractSubCommand {
    public CancelCommand(MaintenanceCommandServices services) {
        super(
            services,
            "cancel",
            List.of("cancelar"),
            "Cancela una programacion de mantenimiento.",
            PermissionService.COMMAND_CANCEL,
            new CommandSyntax("/maint cancel <global|server>", "/maint cancel global", "/maint cancel survival"),
            "schedule"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 1) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        MaintenanceTarget target = CommandArgumentParser.target(context, 0);
        ServiceResult<MaintenanceSchedule> result = services.scheduleService().cancel(target, context.senderName());
        if (!result.success()) {
            replyKey(context, "errors.no_schedule", Map.of(), "&cNo hay programacion para ese objetivo.");
            return CommandResult.failed(result.code());
        }
        replyKey(context, "success.cancelled", Map.of("target", target.displayName()), "&aProgramacion cancelada para &f%target%&a.");
        return CommandResult.ok();
    }

    @Override
    public List<String> suggest(CommandContext context) {
        if (context.size() == 1) {
            List<String> options = new ArrayList<>();
            options.add("global");
            options.addAll(context.platform().registeredServers());
            return matching(options, context.arg(0));
        }
        return List.of();
    }
}
