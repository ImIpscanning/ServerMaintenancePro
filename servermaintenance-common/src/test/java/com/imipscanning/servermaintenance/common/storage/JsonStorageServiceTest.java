package com.imipscanning.servermaintenance.common.storage;

import com.imipscanning.servermaintenance.common.TestLogger;
import com.imipscanning.servermaintenance.common.model.MaintenanceState;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class JsonStorageServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsStateSafely() {
        Path file = tempDir.resolve("maintenance-state.json");
        JsonStorageService storage = new JsonStorageService(file, new TestLogger());
        MaintenanceState state = new MaintenanceState();
        state.enable(MaintenanceTarget.global(), "Update", "Admin", Instant.now());

        StorageResult result = storage.save(state);
        MaintenanceState loaded = storage.load();

        assertThat(result.success()).isTrue();
        assertThat(loaded.isEnabled(MaintenanceTarget.global())).isTrue();
        assertThat(loaded.getGlobal().getReason()).isEqualTo("Update");
    }
}
