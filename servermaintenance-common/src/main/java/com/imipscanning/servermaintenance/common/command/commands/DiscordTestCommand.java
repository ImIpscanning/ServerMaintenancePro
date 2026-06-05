package com.imipscanning.servermaintenance.common.command.commands;

import com.imipscanning.servermaintenance.common.command.AbstractSubCommand;
import com.imipscanning.servermaintenance.common.command.CommandContext;
import com.imipscanning.servermaintenance.common.command.CommandException;
import com.imipscanning.servermaintenance.common.command.CommandResult;
import com.imipscanning.servermaintenance.common.command.CommandSyntax;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;
import java.util.Map;

public final class DiscordTestCommand extends AbstractSubCommand {
    public DiscordTestCommand(MaintenanceCommandServices services) {
        super(
            services,
            "discord",
            List.of(),
            "Prueba el webhook de Discord.",
            PermissionService.COMMAND_DISCORD,
            new CommandSyntax("/maint discord test", "/maint discord test"),
            "discord"
        );
    }

    @Override
    protected CommandResult run(CommandContext context) {
        if (context.size() < 1 || !"test".equalsIgnoreCase(context.arg(0))) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        if (!services.discordWebhookService().configured()) {
            replyKey(context, "errors.discord_not_configured", Map.of(), "&cDiscord webhook no esta configurado.");
            return CommandResult.failed("discord_not_configured");
        }
        services.discordWebhookService().sendTest(context.senderName()).thenAccept(success -> {
            if (success) {
                replyKey(context, "success.discord_test_sent", Map.of(), "&aMensaje de prueba enviado a Discord.");
            } else {
                replyKey(context, "errors.discord_not_configured", Map.of(), "&cDiscord webhook no esta configurado.");
            }
        });
        return CommandResult.ok();
    }

    @Override
    public List<String> suggest(CommandContext context) {
        if (context.size() == 1) {
            return matching(List.of("test"), context.arg(0));
        }
        return List.of();
    }
}
