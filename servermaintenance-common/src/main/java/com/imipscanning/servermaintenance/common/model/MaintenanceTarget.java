package com.imipscanning.servermaintenance.common.model;

import java.util.Locale;
import java.util.Objects;

public record MaintenanceTarget(MaintenanceScope scope, String name) {
    public static final String GLOBAL_KEY = "global";

    public MaintenanceTarget {
        Objects.requireNonNull(scope, "scope");
        name = normalizeName(scope, name);
    }

    public static MaintenanceTarget global() {
        return new MaintenanceTarget(MaintenanceScope.GLOBAL, GLOBAL_KEY);
    }

    public static MaintenanceTarget server(String server) {
        return new MaintenanceTarget(MaintenanceScope.SERVER, server);
    }

    public static MaintenanceTarget fromInput(String input) {
        String normalized = normalize(input);
        if (normalized.equals(GLOBAL_KEY)) {
            return global();
        }
        return server(normalized);
    }

    public boolean isGlobal() {
        return scope == MaintenanceScope.GLOBAL;
    }

    public String storageKey() {
        return isGlobal() ? GLOBAL_KEY : name;
    }

    public String displayName() {
        if (isGlobal()) {
            return "global";
        }
        if (name.isEmpty()) {
            return name;
        }
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static String normalizeName(MaintenanceScope scope, String name) {
        if (scope == MaintenanceScope.GLOBAL) {
            return GLOBAL_KEY;
        }
        return normalize(name);
    }

    private static String normalize(String input) {
        return Objects.requireNonNullElse(input, "")
            .trim()
            .toLowerCase(Locale.ROOT);
    }
}
