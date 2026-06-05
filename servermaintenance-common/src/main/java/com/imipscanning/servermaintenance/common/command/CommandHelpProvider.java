package com.imipscanning.servermaintenance.common.command;

import com.imipscanning.servermaintenance.common.service.MessageService;
import com.imipscanning.servermaintenance.common.util.ColorFormatter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CommandHelpProvider {
    private static final int PER_PAGE = 4;
    private final CommandRegistry registry;
    private final MessageService messages;

    public CommandHelpProvider(CommandRegistry registry, MessageService messages) {
        this.registry = registry;
        this.messages = messages;
    }

    public List<Component> render(CommandContext context, String query) {
        List<SubCommand> allowed = registry.uniqueCommands().stream()
            .filter(command -> context.hasPermission(command.permission()))
            .filter(command -> query == null || query.isBlank() || isPage(query) || command.category().equalsIgnoreCase(query))
            .sorted(Comparator.comparing(SubCommand::category).thenComparing(SubCommand::name))
            .toList();
        int pages = Math.max(1, (int) Math.ceil(allowed.size() / (double) PER_PAGE));
        int page = isPage(query) ? Math.max(1, Math.min(pages, Integer.parseInt(query))) : 1;
        int from = Math.min((page - 1) * PER_PAGE, allowed.size());
        int to = Math.min(from + PER_PAGE, allowed.size());
        List<Component> lines = new ArrayList<>();
        List<Component> header = messages.list("help.header", Map.of("page", page, "pages", pages, "next_page", Math.min(page + 1, pages)));
        if (header.isEmpty()) {
            lines.add(ColorFormatter.component(messages.decorationLine()));
            lines.add(ColorFormatter.component("&b&lServerMaintenance Pro &8>> &fAyuda"));
            lines.add(ColorFormatter.component(messages.decorationLine()));
        } else {
            lines.addAll(header);
        }
        for (SubCommand command : allowed.subList(from, to)) {
            lines.add(ColorFormatter.component("&b" + command.syntax().usage())
                .hoverEvent(HoverEvent.showText(ColorFormatter.component("&7" + command.description())))
                .clickEvent(ClickEvent.suggestCommand(command.syntax().usage().replace("<", "").replace(">", ""))));
            lines.add(ColorFormatter.component("&7" + command.description()));
            lines.add(ColorFormatter.component("&8Permiso: &f" + (command.permission().isBlank() ? "ninguno" : command.permission())));
            if (!command.syntax().examples().isEmpty()) {
                lines.add(ColorFormatter.component("&8Ejemplo: &f" + command.syntax().examples().getFirst()));
            }
        }
        List<Component> footer = messages.list("help.footer", Map.of("page", page, "pages", pages, "next_page", Math.min(page + 1, pages)));
        if (footer.isEmpty()) {
            lines.add(ColorFormatter.component(messages.decorationLine()));
            lines.add(ColorFormatter.component("&7Pagina &f" + page + "&7/&f" + pages + " &8| &7Usa &f/maint help " + Math.min(page + 1, pages)));
            lines.add(ColorFormatter.component(messages.decorationLine()));
        } else {
            lines.addAll(footer);
        }
        return lines;
    }

    private boolean isPage(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }
        return input.toLowerCase(Locale.ROOT).chars().allMatch(Character::isDigit);
    }
}
