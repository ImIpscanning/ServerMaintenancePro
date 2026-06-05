package com.imipscanning.servermaintenance.common.command;

import com.imipscanning.servermaintenance.common.command.commands.BroadcastCommand;
import com.imipscanning.servermaintenance.common.command.commands.BypassCheckCommand;
import com.imipscanning.servermaintenance.common.command.commands.CancelCommand;
import com.imipscanning.servermaintenance.common.command.commands.DisableCommand;
import com.imipscanning.servermaintenance.common.command.commands.DiscordTestCommand;
import com.imipscanning.servermaintenance.common.command.commands.EnableCommand;
import com.imipscanning.servermaintenance.common.command.commands.GuiCommand;
import com.imipscanning.servermaintenance.common.command.commands.HelpCommand;
import com.imipscanning.servermaintenance.common.command.commands.HubCommand;
import com.imipscanning.servermaintenance.common.command.commands.KickCommand;
import com.imipscanning.servermaintenance.common.command.commands.ListCommand;
import com.imipscanning.servermaintenance.common.command.commands.LocalStatusCommand;
import com.imipscanning.servermaintenance.common.command.commands.ReloadCommand;
import com.imipscanning.servermaintenance.common.command.commands.ScheduleCommand;
import com.imipscanning.servermaintenance.common.command.commands.SendCommand;
import com.imipscanning.servermaintenance.common.command.commands.StatusCommand;

import java.util.List;

public final class RootMaintenanceCommand {
    private final CommandRegistry registry = new CommandRegistry();
    private final MaintenanceCommandServices services;

    public RootMaintenanceCommand(MaintenanceCommandServices services, boolean paperCommands) {
        this.services = services;
        HubCommand hub = new HubCommand(services);
        registry.register(hub);
        registry.defaultCommand(hub);
        registry.register(new HelpCommand(services, registry));
        registry.register(new StatusCommand(services));
        registry.register(new ReloadCommand(services));
        registry.register(new EnableCommand(services));
        registry.register(new DisableCommand(services));
        registry.register(new ScheduleCommand(services));
        registry.register(new CancelCommand(services));
        registry.register(new ListCommand(services));
        registry.register(new DiscordTestCommand(services));
        registry.register(new BypassCheckCommand(services));
        if (paperCommands) {
            registry.register(new GuiCommand(services));
            registry.register(new LocalStatusCommand(services));
            registry.register(new BroadcastCommand(services));
        } else {
            registry.register(new KickCommand(services));
            registry.register(new SendCommand(services));
        }
    }

    public CommandResult execute(CommandContext context) {
        CommandResult result = registry.execute(context);
        if (!result.success() && "unknown".equals(result.code())) {
            context.reply(services.messageService().component("errors.invalid_usage", java.util.Map.of(), "&cComando invalido."));
            new CommandHelpProvider(registry, services.messageService()).render(context, "1").forEach(context::reply);
        }
        return result;
    }

    public List<String> suggest(CommandContext context) {
        return registry.suggest(context);
    }

    public CommandRegistry registry() {
        return registry;
    }
}
