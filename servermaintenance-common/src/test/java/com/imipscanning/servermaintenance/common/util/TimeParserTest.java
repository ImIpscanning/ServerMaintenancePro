package com.imipscanning.servermaintenance.common.util;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class TimeParserTest {
    @Test
    void parsesSupportedUnitsAndCombinations() {
        assertThat(TimeParser.parse("10s")).contains(Duration.ofSeconds(10));
        assertThat(TimeParser.parse("5m")).contains(Duration.ofMinutes(5));
        assertThat(TimeParser.parse("1h30m")).contains(Duration.ofMinutes(90));
        assertThat(TimeParser.parse("2d")).contains(Duration.ofDays(2));
    }

    @Test
    void rejectsInvalidTimes() {
        assertThat(TimeParser.parse("0s")).isEmpty();
        assertThat(TimeParser.parse("ten")).isEmpty();
        assertThat(TimeParser.parse("1w")).isEmpty();
    }
}
