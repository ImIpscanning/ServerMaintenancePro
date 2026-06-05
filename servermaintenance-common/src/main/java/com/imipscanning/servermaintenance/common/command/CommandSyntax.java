package com.imipscanning.servermaintenance.common.command;

import java.util.List;

public record CommandSyntax(String usage, List<String> examples) {
    public CommandSyntax(String usage, String... examples) {
        this(usage, List.of(examples));
    }
}
