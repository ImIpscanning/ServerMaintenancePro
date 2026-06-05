package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;

import java.util.Collection;

public final class ValidationService {
    public boolean targetExists(MaintenanceTarget target, Collection<String> servers) {
        if (target.isGlobal()) {
            return true;
        }
        return servers.stream().anyMatch(server -> server.equalsIgnoreCase(target.name()));
    }

    public boolean reasonPresent(String reason) {
        return reason != null && !reason.trim().isBlank();
    }
}
