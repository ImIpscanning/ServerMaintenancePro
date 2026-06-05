package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.TestLogger;
import com.imipscanning.servermaintenance.common.config.YamlConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MessageServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void formatsMessagesWithPrefixAndPlaceholders() throws Exception {
        Path file = tempDir.resolve("messages.yml");
        Files.writeString(file, """
            prefix: "&8[&bSMP&8] "
            success:
              scheduled: "&a%target% en %time%"
            """);
        MessageService service = new MessageService(YamlConfig.load(file, null, new TestLogger()));

        String raw = service.raw("success.scheduled", Map.of("target", "global", "time", "10m"), "");

        assertThat(raw).isEqualTo("&aglobal en 10m");
    }
}
