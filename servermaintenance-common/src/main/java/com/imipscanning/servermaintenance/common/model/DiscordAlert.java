package com.imipscanning.servermaintenance.common.model;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public record DiscordAlert(
    String action,
    String title,
    MaintenanceTarget target,
    String reason,
    String actor,
    String time,
    int color,
    Instant timestamp,
    Map<String, String> fields
) {
    public static DiscordAlert of(String action, String title, MaintenanceTarget target, String reason, String actor, String time, int color) {
        return new DiscordAlert(action, title, target, reason, actor, time, color, Instant.now(), new LinkedHashMap<>());
    }

    public DiscordAlert withField(String name, String value) {
        Map<String, String> next = new LinkedHashMap<>(fields);
        next.put(name, value);
        return new DiscordAlert(action, title, target, reason, actor, time, color, timestamp, next);
    }
}
