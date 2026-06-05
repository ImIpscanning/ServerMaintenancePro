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
import com.imipscanning.servermaintenance.common.util.TimeFormatter;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ScheduleCommand extends AbstractSubCommand {
    private static final List<String> TIMES = List.of("10s", "30s", "1m", "5m", "10m", "30m", "1h");

    public ScheduleCommand(MaintenanceCommandServices services) {
        super(
            services,
            "schedule",
            List.of("programar"),
            "Programa mantenimiento con countdown automatico.",
            PermissionService.COMMAND_SCHEDULE,
            new CommandSyntax("/maint schedule <global|server> <time> <reason>", "/maint schedule survival 10m Reinicio rapido"),
            "schedule"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 3) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        MaintenanceTarget target = CommandArgumentParser.target(context, 0);
        if (!target.isGlobal() && !context.platform().serverExists(target.name())) {
            throw new CommandException("errors.invalid_server", "&cEse servidor no existe.");
        }
        Duration delay = CommandArgumentParser.duration(context, 1);
        String reason = CommandArgumentParser.reason(context, 2);
        ServiceResult<MaintenanceSchedule> result = services.scheduleService().schedule(target, delay, reason, context.senderName());
        if (!result.success()) {
            if ("schedule_exists".equals(result.code())) {
                replyKey(context, "errors.schedule_exists", Map.of(), "&eYa existe una programacion para ese objetivo.");
            } else {
                replyKey(context, "errors.invalid_usage", Map.of(), "&cComando invalido.");
            }
            return CommandResult.failed(result.code());
        }
        Map<String, Object> placeholders = Map.of(
            "target", target.displayName(),
            "server", target.displayName(),
            "time", TimeFormatter.formatShort(delay),
            "reason", result.value().getReason()
        );
        replyRaw(context, services.messageService().decorationLine());
        replyRaw(context, "&b&lServerMaintenance Pro &8>> &fProgramacion");
        replyKey(context, "success.scheduled", placeholders, "&aMantenimiento programado para &f%target% &aen &f%time%&a.");
        replyRaw(context, "&7Razon: &f" + result.value().getReason());
        replyRaw(context, services.messageService().decorationLine());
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
        if (context.size() == 2) {
            return matching(TIMES, context.arg(1));
        }
        return List.of();
    }
}
