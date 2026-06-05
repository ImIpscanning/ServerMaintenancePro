package com.imipscanning.servermaintenance.common.command;

import java.util.Map;

public final class CommandException extends RuntimeException {
    private final String messageKey;
    private final String fallback;
    private final Map<String, ?> placeholders;

    public CommandException(String messageKey, String fallback) {
        this(messageKey, fallback, Map.of());
    }

    public CommandException(String messageKey, String fallback, Map<String, ?> placeholders) {
        super(fallback);
        this.messageKey = messageKey;
        this.fallback = fallback;
        this.placeholders = placeholders;
    }

    public String messageKey() {
        return messageKey;
    }

    public String fallback() {
        return fallback;
    }

    public Map<String, ?> placeholders() {
        return placeholders;
    }
}
