package com.imipscanning.servermaintenance.common.model;

import java.time.Instant;
import java.util.Objects;

public final class MaintenanceSchedule {
    private MaintenanceScope scope;
    private String target;
    private long startsAt;
    private String reason;
    private String createdBy;
    private long createdAt;

    public MaintenanceSchedule() {
        this.scope = MaintenanceScope.GLOBAL;
        this.target = MaintenanceTarget.GLOBAL_KEY;
        this.reason = "";
        this.createdBy = "console";
    }

    public MaintenanceSchedule(MaintenanceTarget target, Instant startsAt, String reason, String createdBy, Instant createdAt) {
        this.scope = target.scope();
        this.target = target.storageKey();
        this.startsAt = startsAt.toEpochMilli();
        this.reason = Objects.requireNonNullElse(reason, "");
        this.createdBy = Objects.requireNonNullElse(createdBy, "console");
        this.createdAt = createdAt.toEpochMilli();
    }

    public MaintenanceTarget target() {
        if (scope == MaintenanceScope.GLOBAL) {
            return MaintenanceTarget.global();
        }
        return MaintenanceTarget.server(target);
    }

    public MaintenanceSchedule copy() {
        return new MaintenanceSchedule(target(), Instant.ofEpochMilli(startsAt), getReason(), getCreatedBy(), Instant.ofEpochMilli(createdAt));
    }

    public MaintenanceScope getScope() {
        return scope == null ? MaintenanceScope.GLOBAL : scope;
    }

    public void setScope(MaintenanceScope scope) {
        this.scope = scope;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public long getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(long startsAt) {
        this.startsAt = startsAt;
    }

    public String getReason() {
        return reason == null ? "" : reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getCreatedBy() {
        return createdBy == null ? "console" : createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
