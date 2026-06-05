package com.imipscanning.servermaintenance.common.model;

import java.time.Duration;

public record CountdownAnnouncement(
    MaintenanceTarget target,
    Duration remaining,
    long startsAt,
    String reason,
    String createdBy
) {
}
