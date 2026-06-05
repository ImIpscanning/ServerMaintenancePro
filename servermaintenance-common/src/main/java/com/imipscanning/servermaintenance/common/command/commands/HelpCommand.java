package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandHelpProvider;
import com.imipscanning.servermaintenance.common.command.CommandRegistry;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;

public final class HelpCommand extends AbstractSubCommand {
    private final CommandRegistry registry;

    public HelpCommand(MaintenanceCommandServices services, CommandRegistry registry) {
        super(
            services,
            "help",
            List.of("ayuda"),
            "Muestra ayuda paginada y por categorias.",
            PermissionService.COMMAND_USE,
            new CommandSyntax("/maint help [page|category]", "/maint help 2", "/maint help schedule"),
            "admin"
        );
        this.registry = registry;
    }

    @Override
    protected CommandResult run(CommandContext context) {
        String query = context.size() == 0 ? "1" : context.arg(0);
        replyLines(context, new CommandHelpProvider(registry, services.messageService()).render(context, query));
        return CommandResult.ok();
    }

    @Override
    public List<String> suggest(CommandContext context) {
        if (context.size() <= 1) {
            return matching(List.of("1", "2", "3", "global", "server", "schedule", "discord", "admin"), context.arg(0));
        }
        return List.of();
    }
}
