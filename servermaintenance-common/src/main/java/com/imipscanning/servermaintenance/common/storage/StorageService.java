package com.imipscanning.servermaintenance.common.storage;

import com.imipscanning.servermaintenance.common.model.MaintenanceState;

public interface StorageService {
    MaintenanceState load();

    StorageResult save(MaintenanceState state);
}
