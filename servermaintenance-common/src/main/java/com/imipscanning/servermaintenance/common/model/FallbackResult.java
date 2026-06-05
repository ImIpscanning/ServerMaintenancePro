package com.imipscanning.servermaintenance.common.model;

public record FallbackResult(Type type, String player, String fromServer, String fallbackServer, String message) {
    public enum Type {
        REDIRECTED,
        KICKED,
        BYPASS_ALLOWED,
        NO_FALLBACK,
        NOT_NEEDED
    }
}
