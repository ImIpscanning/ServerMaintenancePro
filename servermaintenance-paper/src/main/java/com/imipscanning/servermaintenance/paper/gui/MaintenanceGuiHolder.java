package com.imipscanning.servermaintenance.paper.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public final class MaintenanceGuiHolder implements InventoryHolder {
    private Inventory inventory;
    private final Map<Integer, GuiButton> buttons;

    public MaintenanceGuiHolder(Map<Integer, GuiButton> buttons) {
        this.buttons = buttons;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public void inventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public GuiButton button(int slot) {
        return buttons.get(slot);
    }
}
