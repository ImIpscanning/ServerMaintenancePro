package com.imipscanning.servermaintenance.paper.gui;

import com.imipscanning.servermaintenance.paper.ServerMaintenancePaperPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.Locale;

public final class MaintenanceGuiListener implements Listener {
    private final ServerMaintenancePaperPlugin plugin;

    public MaintenanceGuiListener(ServerMaintenancePaperPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MaintenanceGuiHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        GuiButton button = holder.button(event.getRawSlot());
        if (button == null) {
            return;
        }
        if (button.permission() != null && !button.permission().isBlank() && !player.hasPermission(button.permission())) {
            play(player, plugin.runtimeConfig().sounds().error());
            player.sendMessage(plugin.services().messageService().component("errors.no_permission", java.util.Map.of(), "&cNo tienes permiso para usar esto."));
            return;
        }
        if ("close".equalsIgnoreCase(button.action())) {
            play(player, plugin.runtimeConfig().sounds().click());
            player.closeInventory();
            return;
        }
        if (button.command() != null && !button.command().isBlank()) {
            play(player, sound(button));
            player.closeInventory();
            player.performCommand(stripSlash(button.command()));
            return;
        }
        if (button.suggestCommand() != null && !button.suggestCommand().isBlank()) {
            play(player, sound(button));
            player.closeInventory();
            String command = "/" + stripSlash(button.suggestCommand());
            player.sendMessage(Component.text("Completa el comando en el chat")
                .clickEvent(ClickEvent.suggestCommand(command))
                .hoverEvent(HoverEvent.showText(Component.text(command))));
        }
    }

    private String stripSlash(String command) {
        return command.startsWith("/") ? command.substring(1) : command;
    }

    private String sound(GuiButton button) {
        if (button.sound() != null && !button.sound().isBlank()) {
            return button.sound();
        }
        return plugin.runtimeConfig().sounds().click();
    }

    private void play(Player player, String soundName) {
        if (!plugin.runtimeConfig().sounds().enabled()) {
            return;
        }
        try {
            Sound sound = Sound.valueOf(soundName.toUpperCase(Locale.ROOT));
            player.playSound(player.getLocation(), sound, 0.8f, 1.1f);
        } catch (IllegalArgumentException ignored) {
            // Invalid sound names should not break the GUI.
        }
    }
}
