package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.model.MaintenanceState;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.util.TimeFormatter;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public final class ListCommand extends AbstractSubCommand {
    public ListCommand(MaintenanceCommandServices services) {
        super(
            services,
            "list",
            List.of("servers", "lista"),
            "Lista mantenimientos activos y programados.",
            PermissionService.COMMAND_STATUS,
            new CommandSyntax("/maint list", "/maint list"),
            "server"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        MaintenanceState state = services.maintenanceService().snapshot();
        replyRaw(context, services.messageService().decorationLine());
        replyRaw(context, "&b&lServerMaintenance Pro &8>> &fLista");
        replyRaw(context, services.messageService().decorationLine());
        String servers = state.activeServerKeys().isEmpty()
            ? "&7No hay servidores en mantenimiento."
            : "&7Servidores: &f" + state.activeServerKeys().stream().collect(Collectors.joining(", "));
        replyRaw(context, servers);
        if (state.schedules().isEmpty()) {
            replyRaw(context, "&7Programados: &f0");
        } else {
            replyRaw(context, "&7Programados:");
            Instant now = Instant.now();
            for (MaintenanceSchedule schedule : state.schedules()) {
                Duration remaining = Duration.ofMillis(Math.max(0, schedule.getStartsAt() - now.toEpochMilli()));
                replyRaw(context, "&8- &f" + schedule.target().displayName() + " &7en &e" + TimeFormatter.formatShort(remaining) + " &8| &7" + schedule.getReason());
            }
        }
        replyRaw(context, services.messageService().decorationLine());
        return CommandResult.ok();
    }
}
