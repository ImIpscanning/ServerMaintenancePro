package com.imipscanning.servermaintenance.common.hub;

import com.imipscanning.servermaintenance.common.TestLogger;
import com.imipscanning.servermaintenance.common.config.YamlConfig;
import com.imipscanning.servermaintenance.common.service.MessageService;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class MaintenanceChatMenuTest {
    @TempDir
    Path tempDir;

    @Test
    void rendersClickableHubButtons() throws Exception {
        Path file = tempDir.resolve("messages.yml");
        Files.writeString(file, """
            prefix: "&8[&bSMP&8] "
            hub:
              button_format: "&b[%name%] &7%description%"
            """);
        MessageService messages = new MessageService(YamlConfig.load(file, null, new TestLogger()));
        MaintenanceHubService hub = new MaintenanceHubService(new PermissionService());
        MaintenanceChatMenu menu = new MaintenanceChatMenu(messages);

        var lines = menu.render(hub.buttons(permission -> true, true), permission -> true);

        assertThat(lines).hasSizeGreaterThan(3);
    }
}
