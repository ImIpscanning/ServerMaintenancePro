package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.model.MaintenanceState;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.util.ColorFormatter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class StatusCommand extends AbstractSubCommand {
    public StatusCommand(MaintenanceCommandServices services) {
        super(
            services,
            "status",
            List.of("estado"),
            "Muestra el estado actual del mantenimiento.",
            PermissionService.COMMAND_STATUS,
            new CommandSyntax("/maint status", "/maint status"),
            "admin"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        MaintenanceState state = services.maintenanceService().snapshot();
        String activeServers = state.activeServerKeys().isEmpty()
            ? "ninguno"
            : state.activeServerKeys().stream().map(this::display).collect(Collectors.joining(", "));
        String schedules = state.schedules().isEmpty()
            ? "0"
            : String.valueOf(state.schedules().size());
        String globalStatus = state.getGlobal().isEnabled() ? "&cActivado" : "&aDesactivado";
        Map<String, Object> placeholders = Map.of(
            "status", globalStatus,
            "reason", state.getGlobal().getReason().isBlank() ? "-" : state.getGlobal().getReason(),
            "servers", activeServers,
            "schedules", schedules,
            "fallback", context.platform().fallbackServers().isEmpty() ? "ninguno" : String.join(", ", context.platform().fallbackServers()),
            "discord_status", services.discordWebhookService().configured() ? "&aConfigurado" : "&cNo configurado"
        );

        List<net.kyori.adventure.text.Component> configuredHeader = services.messageService().list("status.header", placeholders);
        if (configuredHeader.isEmpty()) {
            replyRaw(context, services.messageService().decorationLine());
            replyRaw(context, "&b&lServerMaintenance Pro &8>> &fEstado");
            replyRaw(context, services.messageService().decorationLine());
        } else {
            replyLines(context, configuredHeader);
        }
        context.reply(ColorFormatter.component(services.messageService().raw("status.line_global", placeholders, "&7Global: %status%")));
        context.reply(ColorFormatter.component(services.messageService().raw("status.line_reason", placeholders, "&7Razon: &f%reason%")));
        context.reply(ColorFormatter.component(services.messageService().raw("status.line_servers", placeholders, "&7Servidores en mantenimiento: &f%servers%")));
        context.reply(ColorFormatter.component(services.messageService().raw("status.line_schedules", placeholders, "&7Programados: &f%schedules%")));
        context.reply(ColorFormatter.component(services.messageService().raw("status.line_fallback", placeholders, "&7Fallback: &f%fallback%")));
        context.reply(ColorFormatter.component(services.messageService().raw("status.line_discord", placeholders, "&7Discord: %discord_status%")));
        List<net.kyori.adventure.text.Component> footer = services.messageService().list("status.footer", placeholders);
        if (footer.isEmpty()) {
            replyRaw(context, services.messageService().decorationLine());
        } else {
            replyLines(context, footer);
        }
        return CommandResult.ok();
    }

    private String display(String input) {
        return input.isBlank() ? input : Character.toUpperCase(input.charAt(0)) + input.substring(1);
    }
}
