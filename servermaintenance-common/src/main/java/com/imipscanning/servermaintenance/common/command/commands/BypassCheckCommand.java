package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandPlatform;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;

public final class BypassCheckCommand extends AbstractSubCommand {
    public BypassCheckCommand(MaintenanceCommandServices services) {
        super(
            services,
            "bypass",
            List.of(),
            "Comprueba permisos bypass de un jugador online.",
            PermissionService.ADMIN,
            new CommandSyntax("/maint bypass check <player>", "/maint bypass check Admin123"),
            "admin"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 2 || !"check".equalsIgnoreCase(context.arg(0))) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        String player = context.arg(1);
        if (!context.platform().playerOnline(player)) {
            throw new CommandException("errors.invalid_usage", "&cJugador no encontrado.");
        }
        context.platform().bypassStatus(player).thenAccept(status -> sendStatus(context, status));
        return CommandResult.ok();
    }

    @Override
    public List<String> suggest(CommandContext context) {
        if (context.size() == 1) {
            return matching(List.of("check"), context.arg(0));
        }
        if (context.size() == 2) {
            return matching(context.platform().onlinePlayers(), context.arg(1));
        }
        return List.of();
    }

    private void sendStatus(CommandContext context, CommandPlatform.BypassStatus status) {
        replyRaw(context, services.messageService().decorationLine());
        replyRaw(context, "&b&lServerMaintenance Pro &8>> &fBypass");
        replyRaw(context, "&7Jugador: &f" + status.player());
        replyRaw(context, "&7Admin: " + color(status.admin()));
        replyRaw(context, "&7Bypass global: " + color(status.globalBypass()));
        replyRaw(context, "&7Bypass servidor: " + color(status.serverBypass()));
        replyRaw(context, services.messageService().decorationLine());
    }

    private String color(boolean value) {
        return value ? "&aSi" : "&cNo";
    }
}
