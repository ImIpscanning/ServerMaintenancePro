package com.imipscanning.servermaintenance.common.command;

import java.util.List;

@FunctionalInterface
public interface TabCompletionProvider {
    List<String> suggest(CommandContext context);
}
