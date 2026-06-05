package com.imipscanning.servermaintenance.common.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class CommandRegistry {
    private final Map<String, SubCommand> commands = new LinkedHashMap<>();
    private SubCommand defaultCommand;

    public void register(SubCommand command) {
        commands.put(command.name().toLowerCase(Locale.ROOT), command);
        for (String alias : command.aliases()) {
            commands.put(alias.toLowerCase(Locale.ROOT), command);
        }
    }

    public void defaultCommand(SubCommand command) {
        this.defaultCommand = command;
    }

    public Optional<SubCommand> find(String input) {
        return Optional.ofNullable(commands.get(input.toLowerCase(Locale.ROOT)));
    }

    public Collection<SubCommand> uniqueCommands() {
        return commands.values().stream().distinct().toList();
    }

    public CommandResult execute(CommandContext context) {
        if (context.arguments().isEmpty()) {
            if (defaultCommand != null) {
                return defaultCommand.execute(context);
            }
            return CommandResult.failed("empty");
        }
        Optional<SubCommand> command = find(context.arg(0));
        if (command.isEmpty()) {
            return CommandResult.failed("unknown");
        }
        return command.get().execute(context.withArguments(context.arguments().subList(1, context.arguments().size())));
    }

    public List<String> suggest(CommandContext context) {
        if (context.arguments().isEmpty()) {
            return List.of();
        }
        if (context.arguments().size() == 1) {
            String prefix = context.arg(0);
            List<String> result = new ArrayList<>();
            for (SubCommand command : uniqueCommands()) {
                if (command.name().startsWith(prefix.toLowerCase(Locale.ROOT))
                    && context.hasPermission(command.permission())) {
                    result.add(command.name());
                }
            }
            return result;
        }
        return find(context.arg(0))
            .map(command -> command.suggest(context.withArguments(context.arguments().subList(1, context.arguments().size()))))
            .orElse(List.of());
    }
}
