package com.imipscanning.servermaintenance.common.hub;

import com.imipscanning.servermaintenance.common.model.HubButton;
import com.imipscanning.servermaintenance.common.service.MessageService;
import com.imipscanning.servermaintenance.common.util.ColorFormatter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class MaintenanceChatMenu implements HubRenderer {
    private final MessageService messageService;

    public MaintenanceChatMenu(MessageService messageService) {
        this.messageService = messageService;
    }

    @Override
    public Collection<Component> render(Collection<HubButton> buttons, Predicate<String> permissionChecker) {
        List<Component> lines = new ArrayList<>();
        List<Component> header = messageService.list("hub.header", Map.of());
        if (header.isEmpty()) {
            lines.add(ColorFormatter.component(messageService.decorationLine()));
            lines.add(ColorFormatter.component("&b&lServerMaintenance Pro &8>> &fPanel"));
            lines.add(ColorFormatter.component(messageService.decorationLine()));
        } else {
            lines.addAll(header);
        }
        for (HubButton button : buttons) {
            String raw = messageService.raw(
                "hub.button_format",
                Map.of("name", button.name(), "description", button.description()),
                "&b[%name%] &7%description%"
            );
            Component component = ColorFormatter.component(raw)
                .hoverEvent(HoverEvent.showText(ColorFormatter.component("&f" + button.description())))
                .clickEvent(button.suggestsCommand()
                    ? ClickEvent.suggestCommand(button.suggestCommand())
                    : ClickEvent.runCommand(button.command()));
            lines.add(component);
        }
        List<Component> footer = messageService.list("hub.footer", Map.of());
        if (footer.isEmpty()) {
            lines.add(ColorFormatter.component(messageService.decorationLine()));
        } else {
            lines.addAll(footer);
        }
        return lines;
    }
}
