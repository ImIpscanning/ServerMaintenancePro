package com.imipscanning.servermaintenance.paper.gui;

import java.util.List;

public record GuiButton(
    String id,
    int slot,
    String material,
    String name,
    List<String> lore,
    String command,
    String suggestCommand,
    String permission,
    String action,
    String sound
) {
}
