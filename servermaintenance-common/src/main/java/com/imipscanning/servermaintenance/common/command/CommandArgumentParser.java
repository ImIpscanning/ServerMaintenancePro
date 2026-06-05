package com.imipscanning.servermaintenance.common.command;

import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.util.TimeParser;

import java.time.Duration;

public final class CommandArgumentParser {
    private CommandArgumentParser() {
    }

    public static MaintenanceTarget target(CommandContext context, int index) {
        String raw = context.arg(index);
        if (raw.isBlank()) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        return MaintenanceTarget.fromInput(raw);
    }

    public static Duration duration(CommandContext context, int index) {
        String raw = context.arg(index);
        return TimeParser.parse(raw)
            .orElseThrow(() -> new CommandException("errors.invalid_time", "&cTiempo invalido. Usa formatos como 10s, 5m, 1h o 2d."));
    }

    public static String reason(CommandContext context, int index) {
        String reason = context.remainingFrom(index);
        if (reason.isBlank()) {
            throw new CommandException("errors.invalid_usage", "&cComando invalido.");
        }
        return reason;
    }

    public static int page(CommandContext context, int index, int fallback) {
        if (context.size() <= index) {
            return fallback;
        }
        try {
            return Math.max(1, Integer.parseInt(context.arg(index)));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
