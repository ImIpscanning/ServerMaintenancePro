package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.model.CountdownAnnouncement;
import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.util.TimeFormatter;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CountdownService {
    private final MaintenanceService maintenanceService;
    private final Set<String> fired = new HashSet<>();
    private List<Duration> thresholds;

    public CountdownService(MaintenanceService maintenanceService, List<Duration> thresholds) {
        this.maintenanceService = maintenanceService;
        this.thresholds = List.copyOf(thresholds);
    }

    public synchronized void configure(List<Duration> thresholds) {
        this.thresholds = List.copyOf(thresholds);
        this.fired.clear();
    }

    public synchronized List<CountdownAnnouncement> poll(Instant now) {
        List<MaintenanceSchedule> schedules = maintenanceService.schedules();
        Set<String> liveKeys = new HashSet<>();
        List<CountdownAnnouncement> result = new ArrayList<>();
        for (MaintenanceSchedule schedule : schedules) {
            long remainingMillis = schedule.getStartsAt() - now.toEpochMilli();
            if (remainingMillis <= 0) {
                continue;
            }
            liveKeys.add(schedule.target().storageKey() + "@" + schedule.getStartsAt());
            Duration remaining = Duration.ofMillis(remainingMillis);
            for (Duration threshold : thresholds) {
                if (remaining.compareTo(threshold) <= 0 && remaining.compareTo(threshold.minusSeconds(1)) > 0) {
                    String key = schedule.target().storageKey() + "@" + schedule.getStartsAt() + ":" + TimeFormatter.formatShort(threshold);
                    if (fired.add(key)) {
                        result.add(new CountdownAnnouncement(schedule.target(), remaining, schedule.getStartsAt(), schedule.getReason(), schedule.getCreatedBy()));
                    }
                }
            }
        }
        fired.removeIf(key -> liveKeys.stream().noneMatch(key::startsWith));
        return result;
    }
}
