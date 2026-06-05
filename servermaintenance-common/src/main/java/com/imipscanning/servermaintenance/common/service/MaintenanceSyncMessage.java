package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;

public record MaintenanceSyncMessage(
    String type,
    MaintenanceTarget target,
    String reason,
    String actor,
    long startsAt,
    String time
) {
}
