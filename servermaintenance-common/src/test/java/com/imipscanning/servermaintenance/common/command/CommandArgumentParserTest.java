package com.imipscanning.servermaintenance.common.command;

import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

class CommandArgumentParserTest {
    @Test
    void parsesTargetAndDurationFromContext() {
        CommandContext context = new CommandContext("maint", "tester", List.of("survival", "10m"), permission -> true, component -> {
        }, new DummyPlatform(), null);

        assertThat(CommandArgumentParser.target(context, 0)).isEqualTo(MaintenanceTarget.server("survival"));
        assertThat(CommandArgumentParser.duration(context, 1)).isEqualTo(Duration.ofMinutes(10));
    }

    private static final class DummyPlatform implements CommandPlatform {
        @Override
        public Collection<String> registeredServers() {
            return List.of("survival");
        }

        @Override
        public Collection<String> onlinePlayers() {
            return List.of();
        }

        @Override
        public List<String> fallbackServers() {
            return List.of();
        }

        @Override
        public boolean serverExists(String server) {
            return true;
        }

        @Override
        public boolean playerOnline(String player) {
            return false;
        }

        @Override
        public void reload() {
        }

        @Override
        public void openHub(CommandContext context) {
        }

        @Override
        public void openGui(CommandContext context) {
        }

        @Override
        public void broadcast(Component component) {
        }

        @Override
        public CompletableFuture<Integer> kickServer(String server) {
            return CompletableFuture.completedFuture(0);
        }

        @Override
        public CompletableFuture<Integer> sendServer(String server, String fallback) {
            return CompletableFuture.completedFuture(0);
        }

        @Override
        public CompletableFuture<BypassStatus> bypassStatus(String player) {
            return CompletableFuture.completedFuture(new BypassStatus(player, false, false, false));
        }

        @Override
        public void maintenanceEnabled(MaintenanceTarget target, CommandContext context) {
        }

        @Override
        public String localServerName() {
            return "survival";
        }

        @Override
        public boolean supportsGui() {
            return false;
        }

        @Override
        public boolean showOnlyAllowedHubButtons() {
            return true;
        }
    }
}
