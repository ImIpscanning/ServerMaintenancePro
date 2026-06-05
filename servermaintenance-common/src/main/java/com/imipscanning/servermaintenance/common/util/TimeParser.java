package com.imipscanning.servermaintenance.common.util;

import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeParser {
    private static final Pattern TOKEN = Pattern.compile("(\\d+)([smhd])", Pattern.CASE_INSENSITIVE);

    private TimeParser() {
    }

    public static Optional<Duration> parse(String input) {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }
        String normalized = input.trim().toLowerCase(Locale.ROOT).replace(" ", "");
        Matcher matcher = TOKEN.matcher(normalized);
        int consumed = 0;
        Duration total = Duration.ZERO;
        while (matcher.find()) {
            if (matcher.start() != consumed) {
                return Optional.empty();
            }
            long amount;
            try {
                amount = Long.parseLong(matcher.group(1));
            } catch (NumberFormatException ex) {
                return Optional.empty();
            }
            if (amount <= 0) {
                return Optional.empty();
            }
            total = total.plus(switch (matcher.group(2).toLowerCase(Locale.ROOT)) {
                case "s" -> Duration.ofSeconds(amount);
                case "m" -> Duration.ofMinutes(amount);
                case "h" -> Duration.ofHours(amount);
                case "d" -> Duration.ofDays(amount);
                default -> Duration.ZERO;
            });
            consumed = matcher.end();
        }
        if (consumed != normalized.length() || total.isZero() || total.isNegative()) {
            return Optional.empty();
        }
        return Optional.of(total);
    }

    public static Duration parseRequired(String input) {
        return parse(input).orElseThrow(() -> new IllegalArgumentException("Tiempo invalido: " + input));
    }
}
