package com.imipscanning.servermaintenance.common.service;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PermissionServiceTest {
    private final PermissionService permissions = new PermissionService();

    @Test
    void adminImpliesBypass() {
        Set<String> granted = Set.of(PermissionService.ADMIN);

        assertThat(permissions.canBypassGlobal(granted::contains)).isTrue();
        assertThat(permissions.canBypassServer(granted::contains)).isTrue();
    }

    @Test
    void specificBypassWorksWithoutAdmin() {
        Set<String> granted = Set.of(PermissionService.BYPASS_SERVER);

        assertThat(permissions.canBypassGlobal(granted::contains)).isFalse();
        assertThat(permissions.canBypassServer(granted::contains)).isTrue();
    }
}
