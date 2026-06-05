package com.imipscanning.servermaintenance.common.util;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class PlaceholderFormatter {
    private final Map<String, String> values = new LinkedHashMap<>();

    public PlaceholderFormatter with(String key, Object value) {
        values.put(normalize(key), Objects.toString(value, ""));
        return this;
    }

    public PlaceholderFormatter withAll(Map<String, ?> input) {
        if (input != null) {
            input.forEach(this::with);
        }
        return this;
    }

    public String apply(String input) {
        String result = Objects.toString(input, "");
        for (Map.Entry<String, String> entry : values.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return result;
    }

    public Map<String, String> values() {
        return Map.copyOf(values);
    }

    public static String format(String input, Map<String, ?> placeholders) {
        return new PlaceholderFormatter().withAll(placeholders).apply(input);
    }

    private static String normalize(String key) {
        String normalized = Objects.toString(key, "");
        if (normalized.startsWith("%") && normalized.endsWith("%") && normalized.length() > 2) {
            normalized = normalized.substring(1, normalized.length() - 1);
        }
        return normalized;
    }
}
