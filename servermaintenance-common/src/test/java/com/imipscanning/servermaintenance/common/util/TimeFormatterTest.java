package com.imipscanning.servermaintenance.common.util;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class TimeFormatterTest {
    @Test
    void formatsShortDurations() {
        assertThat(TimeFormatter.formatShort(Duration.ofSeconds(45))).isEqualTo("45s");
        assertThat(TimeFormatter.formatShort(Duration.ofMinutes(5).plusSeconds(10))).isEqualTo("5m 10s");
        assertThat(TimeFormatter.formatShort(Duration.ofHours(2).plusMinutes(15))).isEqualTo("2h 15m");
    }
}
