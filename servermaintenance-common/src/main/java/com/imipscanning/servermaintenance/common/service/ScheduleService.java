package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class ScheduleService {
    private final MaintenanceService maintenanceService;

    public ScheduleService(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    public ServiceResult<MaintenanceSchedule> schedule(MaintenanceTarget target, Duration delay, String reason, String actor) {
        return maintenanceService.schedule(target, delay, reason, actor);
    }

    public ServiceResult<MaintenanceSchedule> cancel(MaintenanceTarget target, String actor) {
        return maintenanceService.cancelSchedule(target, actor);
    }

    public List<MaintenanceSchedule> activateDue(Instant now) {
        return maintenanceService.activateDueSchedules(now);
    }
}
