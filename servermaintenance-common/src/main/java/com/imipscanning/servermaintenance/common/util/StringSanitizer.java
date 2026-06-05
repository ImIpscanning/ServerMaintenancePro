package com.imipscanning.servermaintenance.common.util;

import java.util.Locale;
import java.util.Objects;

public final class StringSanitizer {
    private StringSanitizer() {
    }

    public static String cleanReason(String reason, String fallback) {
        String cleaned = Objects.toString(reason, "").replace('\n', ' ').replace('\r', ' ').trim();
        if (cleaned.isBlank()) {
            cleaned = Objects.toString(fallback, "Servidor en mantenimiento.").trim();
        }
        if (cleaned.length() > 180) {
            cleaned = cleaned.substring(0, 180).trim();
        }
        return cleaned;
    }

    public static String targetKey(String input) {
        return Objects.toString(input, "").trim().toLowerCase(Locale.ROOT);
    }
}
