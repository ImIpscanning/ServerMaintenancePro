package com.imipscanning.servermaintenance.common.command;

import java.util.List;

public interface SubCommand {
    String name();

    List<String> aliases();

    String description();

    String permission();

    CommandSyntax syntax();

    String category();

    CommandResult execute(CommandContext context);

    List<String> suggest(CommandContext context);

    default boolean matches(String input) {
        if (name().equalsIgnoreCase(input)) {
            return true;
        }
        return aliases().stream().anyMatch(alias -> alias.equalsIgnoreCase(input));
    }
}
