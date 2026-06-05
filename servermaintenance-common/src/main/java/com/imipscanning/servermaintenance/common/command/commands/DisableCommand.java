package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandArgumentParser;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.service.ServiceResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class DisableCommand extends AbstractSubCommand {
    public DisableCommand(MaintenanceCommandServices services) {
        super(
            services,
            "off",
            List.of("disable", "desactivar"),
            "Desactiva mantenimiento global o de un servidor.",
            PermissionService.ADMIN,
            new CommandSyntax("/maint off <global|server>", "/maint off global", "/maint off survival"),
            "global"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 1) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        MaintenanceTarget target = CommandArgumentParser.target(context, 0);
        if (!target.isGlobal() && !context.platform().serverExists(target.name())) {
            throw new CommandException("errors.invalid_server", "&cEse servidor no existe.");
        }
        ServiceResult<MaintenanceTarget> result = services.maintenanceService().disable(target, context.senderName());
        if (!result.success()) {
            replyKey(context, "errors.already_disabled", Map.of(), "&eEse mantenimiento no esta activo.");
            return CommandResult.failed(result.code());
        }
        Map<String, Object> placeholders = Map.of("target", target.displayName(), "server", target.displayName());
        if (target.isGlobal()) {
            replyKey(context, "success.global_disabled", placeholders, "&aMantenimiento global desactivado.");
        } else {
            replyKey(context, "success.server_disabled", placeholders, "&aMantenimiento desactivado para &f%server%&a.");
        }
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
