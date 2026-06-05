package com.imipscanning.servermaintenance.common.command;

import com.imipscanning.servermaintenance.common.service.MessageService;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public abstract class AbstractSubCommand implements SubCommand {
    protected final MaintenanceCommandServices services;
    private final String name;
    private final List<String> aliases;
    private final String description;
    private final String permission;
    private final CommandSyntax syntax;
    private final String category;

    protected AbstractSubCommand(
        MaintenanceCommandServices services,
        String name,
        List<String> aliases,
        String description,
        String permission,
        CommandSyntax syntax,
        String category
    ) {
        this.services = services;
        this.name = name;
        this.aliases = List.copyOf(aliases);
        this.description = description;
        this.permission = permission;
        this.syntax = syntax;
        this.category = category;
    }

    @Override
    public final CommandResult execute(CommandContext context) {
        if (!services.permissionService().has(context.permissionChecker(), permission)) {
            replyKey(context, "errors.no_permission", Map.of(), "&cNo tienes permiso para usar esto.");
            return CommandResult.failed("no_permission");
        }
        try {
            return run(context);
        } catch (CommandException ex) {
            replyKey(context, ex.messageKey(), ex.placeholders(), ex.fallback());
            sendSyntax(context);
            return CommandResult.failed(ex.messageKey());
        } catch (Exception ex) {
            replyKey(context, "errors.invalid_usage", Map.of(), "&cComando invalido.");
            return CommandResult.failed("error");
        }
    }

    protected abstract CommandResult run(CommandContext context);

    @Override
    public List<String> suggest(CommandContext context) {
        return List.of();
    }

    protected void replyKey(CommandContext context, String key, Map<String, ?> placeholders, String fallback) {
        context.reply(services.messageService().component(key, placeholders, fallback));
    }

    protected void replyRaw(CommandContext context, String raw) {
        context.reply(com.imipscanning.servermaintenance.common.util.ColorFormatter.component(raw));
    }

    protected void replyLines(CommandContext context, Collection<Component> lines) {
        lines.forEach(context::reply);
    }

    protected void sendSyntax(CommandContext context) {
        if (syntax == null || syntax.usage() == null || syntax.usage().isBlank()) {
            return;
        }
        MessageService messages = services.messageService();
        context.reply(com.imipscanning.servermaintenance.common.util.ColorFormatter.component("&8Uso: &f" + syntax.usage()));
        if (!syntax.examples().isEmpty()) {
            context.reply(com.imipscanning.servermaintenance.common.util.ColorFormatter.component("&8Ejemplo: &f" + syntax.examples().getFirst()));
        }
    }

    protected List<String> matching(Collection<String> options, String prefix) {
        String lower = prefix == null ? "" : prefix.toLowerCase(java.util.Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(java.util.Locale.ROOT).startsWith(lower)) {
                result.add(option);
            }
        }
        return result;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public List<String> aliases() {
        return aliases;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public String permission() {
        return permission;
    }

    @Override
    public CommandSyntax syntax() {
        return syntax;
    }

    @Override
    public String category() {
        return category;
    }
}
