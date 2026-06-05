package com.imipscanning.servermaintenance.velocity;

import com.imipscanning.servermaintenance.common.config.MaintenanceSettings;

public record VelocityRuntimeConfig(
    MaintenanceSettings settings,
    boolean countdownEnabled,
    boolean hubEnabled,
    boolean hubShowOnlyAllowed,
    boolean proxyPingEnabled
) {
}
