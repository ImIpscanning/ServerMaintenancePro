package com.imipscanning.servermaintenance.common.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class MaintenanceStateTest {
    @Test
    void enablesAndDisablesGlobalAndServerMaintenance() {
        MaintenanceState state = new MaintenanceState();

        state.enable(MaintenanceTarget.global(), "Network update", "Admin", Instant.now());
        state.enable(MaintenanceTarget.server("Survival"), "Plugin update", "Admin", Instant.now());

        assertThat(state.isEnabled(MaintenanceTarget.global())).isTrue();
        assertThat(state.isEnabled(MaintenanceTarget.server("survival"))).isTrue();
        assertThat(state.activeServerKeys()).containsExactly("survival");

        assertThat(state.disable(MaintenanceTarget.server("survival"))).isTrue();
        assertThat(state.isEnabled(MaintenanceTarget.server("survival"))).isFalse();
    }
}
