package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.config.YamlConfig;
import com.imipscanning.servermaintenance.common.util.ColorFormatter;
import com.imipscanning.servermaintenance.common.util.PlaceholderFormatter;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class MessageService {
    private YamlConfig messages;

    public MessageService(YamlConfig messages) {
        this.messages = messages;
    }

    public void reload(YamlConfig messages) {
        this.messages = messages;
    }

    public String prefix() {
        return messages.getString("prefix", "&8[&bServerMaintenance&8] ");
    }

    public String raw(String key, Map<String, ?> placeholders, String fallback) {
        Map<String, Object> merged = new java.util.LinkedHashMap<>();
        merged.put("prefix", prefix());
        if (placeholders != null) {
            merged.putAll(placeholders);
        }
        return PlaceholderFormatter.format(messages.getString(key, fallback), merged);
    }

    public Component component(String key, Map<String, ?> placeholders, String fallback) {
        return ColorFormatter.component(raw(key, placeholders, fallback));
    }

    public List<Component> list(String key, Map<String, ?> placeholders) {
        Map<String, Object> merged = new java.util.LinkedHashMap<>();
        merged.put("prefix", prefix());
        if (placeholders != null) {
            merged.putAll(placeholders);
        }
        List<Component> output = new ArrayList<>();
        for (String line : messages.getStringList(key)) {
            output.add(ColorFormatter.component(PlaceholderFormatter.format(line, merged)));
        }
        return output;
    }

    public Component prefixed(String key, Map<String, ?> placeholders, String fallback) {
        return ColorFormatter.component(prefix() + raw(key, placeholders, fallback));
    }

    public String decorationLine() {
        return messages.getString("decorations.line", "&8&m------------------------------------");
    }
}
