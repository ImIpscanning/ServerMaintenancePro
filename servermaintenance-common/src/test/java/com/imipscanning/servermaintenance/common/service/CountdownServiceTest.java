package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.TestLogger;
import com.imipscanning.servermaintenance.common.config.MaintenanceSettings;
import com.imipscanning.servermaintenance.common.model.CountdownAnnouncement;
import com.imipscanning.servermaintenance.common.model.MaintenanceState;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.storage.StorageResult;
import com.imipscanning.servermaintenance.common.storage.StorageService;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CountdownServiceTest {
    @Test
    void emitsCountdownOncePerThreshold() {
        MaintenanceService maintenance = service();
        maintenance.schedule(MaintenanceTarget.global(), Duration.ofSeconds(2), "Restart", "Admin");
        CountdownService countdown = new CountdownService(maintenance, List.of(Duration.ofSeconds(2)));

        List<CountdownAnnouncement> first = countdown.poll(Instant.now());
        List<CountdownAnnouncement> second = countdown.poll(Instant.now());

        assertThat(first).hasSize(1);
        assertThat(second).isEmpty();
    }

    @Test
    void activatesDueSchedules() {
        MaintenanceService maintenance = service();
        maintenance.schedule(MaintenanceTarget.server("survival"), Duration.ofSeconds(1), "Update", "Admin");

        List<?> activated = maintenance.activateDueSchedules(Instant.now().plusSeconds(2));

        assertThat(activated).hasSize(1);
        assertThat(maintenance.isEnabled(MaintenanceTarget.server("survival"))).isTrue();
    }

    private MaintenanceService service() {
        MaintenanceSettings settings = new MaintenanceSettings();
        settings.setPersistState(false);
        DiscordWebhookService discord = new DiscordWebhookService(new TestLogger());
        return new MaintenanceService(new MemoryStorage(), settings, new TestLogger(), StateSyncService.noop(), discord);
    }

    private static final class MemoryStorage implements StorageService {
        private MaintenanceState state = new MaintenanceState();

        @Override
        public MaintenanceState load() {
            return state.copy();
        }

        @Override
        public StorageResult save(MaintenanceState state) {
            this.state = state.copy();
            return StorageResult.ok("ok");
        }
    }
}
