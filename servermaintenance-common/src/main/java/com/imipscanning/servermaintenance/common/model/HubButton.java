package com.imipscanning.servermaintenance.common.model;

public record HubButton(
    String id,
    HubCategory category,
    String name,
    String description,
    String command,
    String suggestCommand,
    String permission
) {
    public boolean suggestsCommand() {
        return suggestCommand != null && !suggestCommand.isBlank();
    }

    public String effectiveCommand() {
        return suggestsCommand() ? suggestCommand : command;
    }
}
