package com.imipscanning.servermaintenance.common.command;

import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface CommandPlatform {
    Collection<String> registeredServers();

    Collection<String> onlinePlayers();

    List<String> fallbackServers();

    boolean serverExists(String server);

    boolean playerOnline(String player);

    void reload();

    void openHub(CommandContext context);

    void openGui(CommandContext context);

    void broadcast(Component component);

    CompletableFuture<Integer> kickServer(String server);

    CompletableFuture<Integer> sendServer(String server, String fallback);

    CompletableFuture<BypassStatus> bypassStatus(String player);

    void maintenanceEnabled(MaintenanceTarget target, CommandContext context);

    String localServerName();

    boolean supportsGui();

    boolean showOnlyAllowedHubButtons();

    record BypassStatus(String player, boolean globalBypass, boolean serverBypass, boolean admin) {
    }
}
