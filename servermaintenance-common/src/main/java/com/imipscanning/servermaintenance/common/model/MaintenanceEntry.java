package com.imipscanning.servermaintenance.common.model;

import java.time.Instant;
import java.util.Objects;

public final class MaintenanceEntry {
    private MaintenanceScope scope;
    private String target;
    private boolean enabled;
    private String reason;
    private String enabledBy;
    private long enabledAt;

    public MaintenanceEntry() {
        this.scope = MaintenanceScope.GLOBAL;
        this.target = MaintenanceTarget.GLOBAL_KEY;
        this.reason = "";
        this.enabledBy = "console";
    }

    public MaintenanceEntry(MaintenanceTarget target, boolean enabled, String reason, String enabledBy, long enabledAt) {
        this.scope = target.scope();
        this.target = target.storageKey();
        this.enabled = enabled;
        this.reason = Objects.requireNonNullElse(reason, "");
        this.enabledBy = Objects.requireNonNullElse(enabledBy, "console");
        this.enabledAt = enabledAt;
    }

    public static MaintenanceEntry disabledGlobal() {
        return new MaintenanceEntry(MaintenanceTarget.global(), false, "", "system", 0L);
    }

    public static MaintenanceEntry enabled(MaintenanceTarget target, String reason, String actor, Instant now) {
        return new MaintenanceEntry(target, true, reason, actor, now.toEpochMilli());
    }

    public MaintenanceTarget target() {
        if (scope == MaintenanceScope.GLOBAL) {
            return MaintenanceTarget.global();
        }
        return MaintenanceTarget.server(target);
    }

    public MaintenanceEntry copy() {
        return new MaintenanceEntry(target(), enabled, reason, enabledBy, enabledAt);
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getReason() {
        return reason == null ? "" : reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getEnabledBy() {
        return enabledBy == null ? "console" : enabledBy;
    }

    public void setEnabledBy(String enabledBy) {
        this.enabledBy = enabledBy;
    }

    public long getEnabledAt() {
        return enabledAt;
    }

    public void setEnabledAt(long enabledAt) {
        this.enabledAt = enabledAt;
    }
}
