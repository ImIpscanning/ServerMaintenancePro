package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandArgumentParser;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.model.MaintenanceEntry;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.service.ServiceResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class EnableCommand extends AbstractSubCommand {
    public EnableCommand(MaintenanceCommandServices services) {
        super(
            services,
            "on",
            List.of("enable", "activar"),
            "Activa mantenimiento global o de un servidor.",
            PermissionService.ADMIN,
            new CommandSyntax("/maint on <global|server> <reason>", "/maint on global Actualizacion general", "/maint on survival Actualizando plugins"),
            "global"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 2) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        MaintenanceTarget target = CommandArgumentParser.target(context, 0);
        validateTarget(context, target);
        String reason = CommandArgumentParser.reason(context, 1);
        ServiceResult<MaintenanceEntry> result = services.maintenanceService().enable(target, reason, context.senderName());
        if (!result.success()) {
            replyFailure(context, result.code());
            return CommandResult.failed(result.code());
        }
        Map<String, Object> placeholders = Map.of(
            "target", target.displayName(),
            "server", target.displayName(),
            "reason", result.value().getReason(),
            "player", context.senderName()
        );
        replyRaw(context, services.messageService().decorationLine());
        if (target.isGlobal()) {
            replyKey(context, "success.global_enabled", placeholders, "&aMantenimiento global activado. Razon: &f%reason%");
        } else {
            replyKey(context, "success.server_enabled", placeholders, "&aMantenimiento activado para &f%server%&a. Razon: &f%reason%");
        }
        replyRaw(context, "&7Ejecutado por: &f" + context.senderName());
        replyRaw(context, services.messageService().decorationLine());
        context.platform().maintenanceEnabled(target, context);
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

    private void validateTarget(CommandContext context, MaintenanceTarget target) {
        if (!target.isGlobal() && !context.platform().serverExists(target.name())) {
            throw new CommandException("errors.invalid_server", "&cEse servidor no existe.");
        }
    }

    private void replyFailure(CommandContext context, String code) {
        if ("already_enabled".equals(code)) {
            replyKey(context, "errors.already_enabled", Map.of(), "&eEse mantenimiento ya esta activo.");
        } else {
            replyKey(context, "errors.invalid_usage", Map.of(), "&cComando invalido.");
        }
    }
}
