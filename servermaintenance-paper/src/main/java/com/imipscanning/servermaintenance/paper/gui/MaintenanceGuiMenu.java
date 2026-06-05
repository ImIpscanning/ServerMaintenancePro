package com.imipscanning.servermaintenance.paper.gui;

import com.imipscanning.servermaintenance.common.config.YamlConfig;
import com.imipscanning.servermaintenance.common.util.ColorFormatter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MaintenanceGuiMenu {
    private GuiMenuConfig config;

    public MaintenanceGuiMenu(YamlConfig yamlConfig) {
        reload(yamlConfig);
    }

    public void reload(YamlConfig yamlConfig) {
        this.config = read(yamlConfig);
    }

    public void open(Player player) {
        Map<Integer, GuiButton> bySlot = new LinkedHashMap<>();
        for (GuiButton button : config.buttons()) {
            bySlot.put(button.slot(), button);
        }
        MaintenanceGuiHolder holder = new MaintenanceGuiHolder(bySlot);
        Inventory inventory = Bukkit.createInventory(holder, config.size(), ColorFormatter.component(config.title()));
        holder.inventory(inventory);
        if (config.fillerEnabled()) {
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                inventory.setItem(slot, GuiItemBuilder.filler(config.fillerMaterial(), config.fillerName()));
            }
        }
        for (GuiButton button : config.buttons()) {
            if (button.slot() >= 0 && button.slot() < inventory.getSize()) {
                inventory.setItem(button.slot(), GuiItemBuilder.button(button));
            }
        }
        player.openInventory(inventory);
    }

    public GuiMenuConfig config() {
        return config;
    }

    @SuppressWarnings("unchecked")
    private GuiMenuConfig read(YamlConfig yaml) {
        String title = yaml.getString("main_menu.title", "&8ServerMaintenance Pro");
        int size = Math.max(9, Math.min(54, yaml.getInt("main_menu.size", 45)));
        if (size % 9 != 0) {
            size = 45;
        }
        boolean fillerEnabled = yaml.getBoolean("main_menu.filler.enabled", true);
        String fillerMaterial = yaml.getString("main_menu.filler.material", "GRAY_STAINED_GLASS_PANE");
        String fillerName = yaml.getString("main_menu.filler.name", " ");
        Map<String, Object> items = yaml.getSection("main_menu.items");
        List<GuiButton> buttons = new ArrayList<>();
        for (Map.Entry<String, Object> entry : items.entrySet()) {
            if (!(entry.getValue() instanceof Map<?, ?> raw)) {
                continue;
            }
            Map<String, Object> section = new LinkedHashMap<>();
            raw.forEach((key, value) -> section.put(String.valueOf(key), value));
            buttons.add(new GuiButton(
                entry.getKey(),
                intValue(section.get("slot"), 0),
                string(section.get("material"), "STONE"),
                string(section.get("name"), "&f" + entry.getKey()),
                list(section.get("lore")),
                string(section.get("command"), ""),
                string(section.get("suggest_command"), ""),
                string(section.get("permission"), ""),
                string(section.get("action"), ""),
                string(section.get("sound"), "")
            ));
        }
        return new GuiMenuConfig(title, size, fillerEnabled, fillerMaterial, fillerName, buttons);
    }

    private int intValue(Object value, int fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private String string(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    private List<String> list(Object value) {
        if (value instanceof List<?> raw) {
            return raw.stream().map(String::valueOf).toList();
        }
        return List.of();
    }
}
