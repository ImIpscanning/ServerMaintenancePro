package com.imipscanning.servermaintenance.paper.gui;

import com.imipscanning.servermaintenance.common.util.ColorFormatter;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public final class GuiItemBuilder {
    private GuiItemBuilder() {
    }

    public static ItemStack button(GuiButton button) {
        ItemStack item = new ItemStack(material(button.material(), Material.STONE));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorFormatter.component(button.name()));
            meta.lore(button.lore().stream().map(ColorFormatter::component).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack filler(String materialName, String name) {
        ItemStack item = new ItemStack(material(materialName, Material.GRAY_STAINED_GLASS_PANE));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorFormatter.component(name));
            meta.lore(List.of(Component.empty()));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static Material material(String name, Material fallback) {
        Material material = Material.matchMaterial(name == null ? "" : name);
        return material == null ? fallback : material;
    }
}
