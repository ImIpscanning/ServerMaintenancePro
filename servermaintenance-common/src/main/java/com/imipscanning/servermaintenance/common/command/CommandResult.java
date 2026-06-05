package com.imipscanning.servermaintenance.common.command;

public record CommandResult(boolean success, String code) {
    public static CommandResult ok() {
        return new CommandResult(true, "ok");
    }

    public static CommandResult failed(String code) {
        return new CommandResult(false, code);
    }
}
