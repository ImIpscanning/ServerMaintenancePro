package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.config.MaintenanceSettings;
import com.imipscanning.servermaintenance.common.model.DiscordAlert;
import com.imipscanning.servermaintenance.common.model.MaintenanceEntry;
import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.model.MaintenanceState;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.storage.StorageService;
import com.imipscanning.servermaintenance.common.util.LoggerWrapper;
import com.imipscanning.servermaintenance.common.util.StringSanitizer;
import com.imipscanning.servermaintenance.common.util.TimeFormatter;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class MaintenanceService {
    private final Object lock = new Object();
    private final StorageService storage;
    private final LoggerWrapper logger;
    private final StateSyncService syncService;
    private final DiscordWebhookService discordWebhookService;
    private MaintenanceSettings settings;
    private MaintenanceState state;

    public MaintenanceService(
        StorageService storage,
        MaintenanceSettings settings,
        LoggerWrapper logger,
        StateSyncService syncService,
        DiscordWebhookService discordWebhookService
    ) {
        this.storage = storage;
        this.settings = settings;
        this.logger = logger;
        this.syncService = syncService == null ? StateSyncService.noop() : syncService;
        this.discordWebhookService = discordWebhookService;
        this.discordWebhookService.configure(settings.getDiscord());
        this.state = storage.load();
        this.state.normalize();
    }

    public void configure(MaintenanceSettings settings) {
        synchronized (lock) {
            this.settings = settings;
            discordWebhookService.configure(settings.getDiscord());
        }
    }

    public ServiceResult<MaintenanceEntry> enable(MaintenanceTarget target, String reason, String actor) {
        synchronized (lock) {
            if (state.isEnabled(target)) {
                return ServiceResult.failure("already_enabled", "Maintenance already enabled");
            }
            String cleanReason = StringSanitizer.cleanReason(reason, settings.getDefaultReason());
            MaintenanceEntry entry = state.enable(target, cleanReason, actor, Instant.now());
            persist();
            syncService.publish(new MaintenanceSyncMessage("MAINTENANCE_ENABLED", target, cleanReason, actor, 0L, ""));
            if (settings.getDiscord().isNotifyOnEnable()) {
                discordWebhookService.sendAlert(DiscordAlert.of(
                    "enable",
                    "Mantenimiento activado",
                    target,
                    cleanReason,
                    actor,
                    "",
                    target.isGlobal() ? 0xE74C3C : 0xF39C12
                ));
            }
            return ServiceResult.success(entry.copy());
        }
    }

    public ServiceResult<MaintenanceTarget> disable(MaintenanceTarget target, String actor) {
        synchronized (lock) {
            if (!state.isEnabled(target)) {
                return ServiceResult.failure("already_disabled", "Maintenance is not enabled");
            }
            state.disable(target);
            persist();
            syncService.publish(new MaintenanceSyncMessage("MAINTENANCE_DISABLED", target, "", actor, 0L, ""));
            if (settings.getDiscord().isNotifyOnDisable()) {
                discordWebhookService.sendAlert(DiscordAlert.of(
                    "disable",
                    "Mantenimiento desactivado",
                    target,
                    "",
                    actor,
                    "",
                    0x2ECC71
                ));
            }
            return ServiceResult.success(target);
        }
    }

    public ServiceResult<MaintenanceSchedule> schedule(MaintenanceTarget target, Duration delay, String reason, String actor) {
        synchronized (lock) {
            if (state.schedule(target).isPresent()) {
                return ServiceResult.failure("schedule_exists", "Schedule already exists");
            }
            String cleanReason = StringSanitizer.cleanReason(reason, settings.getDefaultReason());
            Instant startsAt = Instant.now().plus(delay);
            MaintenanceSchedule schedule = state.schedule(target, startsAt, cleanReason, actor, Instant.now());
            persist();
            String formatted = TimeFormatter.formatShort(delay);
            syncService.publish(new MaintenanceSyncMessage("SCHEDULE_CREATED", target, cleanReason, actor, schedule.getStartsAt(), formatted));
            if (settings.getDiscord().isNotifyOnSchedule()) {
                discordWebhookService.sendAlert(DiscordAlert.of(
                    "schedule",
                    "Mantenimiento programado",
                    target,
                    cleanReason,
                    actor,
                    formatted,
                    0x3498DB
                ));
            }
            return ServiceResult.success(schedule.copy());
        }
    }

    public ServiceResult<MaintenanceSchedule> cancelSchedule(MaintenanceTarget target, String actor) {
        synchronized (lock) {
            Optional<MaintenanceSchedule> removed = state.cancelSchedule(target);
            if (removed.isEmpty()) {
                return ServiceResult.failure("no_schedule", "No schedule exists");
            }
            persist();
            syncService.publish(new MaintenanceSyncMessage("SCHEDULE_CANCELLED", target, removed.get().getReason(), actor, removed.get().getStartsAt(), ""));
            if (settings.getDiscord().isNotifyOnCancel()) {
                discordWebhookService.sendAlert(DiscordAlert.of(
                    "cancel",
                    "Mantenimiento programado cancelado",
                    target,
                    removed.get().getReason(),
                    actor,
                    "",
                    0x95A5A6
                ));
            }
            return ServiceResult.success(removed.get().copy());
        }
    }

    public List<MaintenanceSchedule> activateDueSchedules(Instant now) {
        synchronized (lock) {
            List<MaintenanceSchedule> due = state.schedules().stream()
                .filter(schedule -> schedule.getStartsAt() <= now.toEpochMilli())
                .sorted(Comparator.comparingLong(MaintenanceSchedule::getStartsAt))
                .toList();
            if (due.isEmpty()) {
                return List.of();
            }
            List<MaintenanceSchedule> activated = new ArrayList<>();
            for (MaintenanceSchedule schedule : due) {
                MaintenanceTarget target = schedule.target();
                state.cancelSchedule(target);
                if (!state.isEnabled(target)) {
                    state.enable(target, schedule.getReason(), schedule.getCreatedBy(), now);
                    activated.add(schedule.copy());
                    syncService.publish(new MaintenanceSyncMessage("MAINTENANCE_ENABLED", target, schedule.getReason(), schedule.getCreatedBy(), schedule.getStartsAt(), ""));
                    if (settings.getDiscord().isNotifyOnEnable()) {
                        discordWebhookService.sendAlert(DiscordAlert.of(
                            "enable",
                            "Mantenimiento activado",
                            target,
                            schedule.getReason(),
                            schedule.getCreatedBy(),
                            "",
                            target.isGlobal() ? 0xE74C3C : 0xF39C12
                        ));
                    }
                }
            }
            persist();
            return activated;
        }
    }

    public MaintenanceState snapshot() {
        synchronized (lock) {
            return state.copy();
        }
    }

    public boolean isEnabled(MaintenanceTarget target) {
        synchronized (lock) {
            return state.isEnabled(target);
        }
    }

    public Optional<MaintenanceEntry> entry(MaintenanceTarget target) {
        synchronized (lock) {
            return state.entry(target).map(MaintenanceEntry::copy);
        }
    }

    public List<MaintenanceSchedule> schedules() {
        synchronized (lock) {
            return state.schedules().stream().map(MaintenanceSchedule::copy).toList();
        }
    }

    public void save() {
        synchronized (lock) {
            persist();
        }
    }

    private void persist() {
        if (!settings.isPersistState()) {
            return;
        }
        var result = storage.save(state);
        if (!result.success()) {
            logger.warning(result.message());
        }
    }
}
