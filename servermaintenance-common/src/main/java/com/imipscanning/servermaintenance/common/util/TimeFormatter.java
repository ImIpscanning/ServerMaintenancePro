package com.imipscanning.servermaintenance.common.util;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class TimeFormatter {
    private TimeFormatter() {
    }

    public static String formatShort(Duration duration) {
        long seconds = Math.max(0L, duration.toSeconds());
        long days = seconds / 86_400;
        seconds %= 86_400;
        long hours = seconds / 3_600;
        seconds %= 3_600;
        long minutes = seconds / 60;
        seconds %= 60;

        List<String> parts = new ArrayList<>();
        if (days > 0) {
            parts.add(days + "d");
        }
        if (hours > 0) {
            parts.add(hours + "h");
        }
        if (minutes > 0) {
            parts.add(minutes + "m");
        }
        if (seconds > 0 || parts.isEmpty()) {
            parts.add(seconds + "s");
        }
        return String.join(" ", parts.size() > 2 ? parts.subList(0, 2) : parts);
    }

    public static String formatSpanish(Duration duration) {
        long seconds = Math.max(0L, duration.toSeconds());
        if (seconds < 60) {
            return seconds + " segundo" + (seconds == 1 ? "" : "s");
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " minuto" + (minutes == 1 ? "" : "s");
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " hora" + (hours == 1 ? "" : "s");
        }
        long days = hours / 24;
        return days + " dia" + (days == 1 ? "" : "s");
    }
}
