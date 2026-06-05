package com.imipscanning.servermaintenance.common.service;

public interface StateSyncService {
    void publish(MaintenanceSyncMessage message);

    static StateSyncService noop() {
        return message -> {
        };
    }
}
