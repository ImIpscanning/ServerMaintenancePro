package com.imipscanning.servermaintenance.common.util;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PlaceholderFormatterTest {
    @Test
    void replacesPercentPlaceholders() {
        String result = PlaceholderFormatter.format("Hola %player%, %target% en %time%", Map.of(
            "player", "Admin",
            "target", "Survival",
            "time", "10m"
        ));

        assertThat(result).isEqualTo("Hola Admin, Survival en 10m");
    }
}
