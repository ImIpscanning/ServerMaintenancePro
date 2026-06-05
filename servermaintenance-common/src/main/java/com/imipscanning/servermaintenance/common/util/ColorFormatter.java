package com.imipscanning.servermaintenance.common.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class ColorFormatter {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private ColorFormatter() {
    }

    public static Component component(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        if (input.indexOf('&') >= 0) {
            return LEGACY.deserialize(input);
        }
        return MINI_MESSAGE.deserialize(input);
    }

    public static String stripLegacy(String input) {
        if (input == null) {
            return "";
        }
        return input.replaceAll("(?i)&[0-9A-FK-OR]", "");
    }
}
