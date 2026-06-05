package com.imipscanning.servermaintenance.paper.gui;

import java.util.List;

public record GuiMenuConfig(
    String title,
    int size,
    boolean fillerEnabled,
    String fillerMaterial,
    String fillerName,
    List<GuiButton> buttons
) {
}
