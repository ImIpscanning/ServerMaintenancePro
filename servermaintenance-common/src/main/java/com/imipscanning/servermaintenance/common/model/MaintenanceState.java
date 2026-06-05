package com.imipscanning.servermaintenance.common.model;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class MaintenanceState {
    private MaintenanceEntry global = MaintenanceEntry.disabledGlobal();
    private Map<String, MaintenanceEntry> servers = new LinkedHashMap<>();
    private Map<String, MaintenanceSchedule> schedules = new LinkedHashMap<>();

    public void normalize() {
        if (global == null) {
            global = MaintenanceEntry.disabledGlobal();
        }
        if (servers == null) {
            servers = new LinkedHashMap<>();
        }
        if (schedules == null) {
            schedules = new LinkedHashMap<>();
        }
        global.setScope(MaintenanceScope.GLOBAL);
        global.setTarget(MaintenanceTarget.GLOBAL_KEY);
        servers = servers.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> MaintenanceTarget.server(entry.getKey()).storageKey(),
                entry -> normalizeServerEntry(entry.getKey(), entry.getValue()),
                (first, second) -> second,
                LinkedHashMap::new
            ));
        schedules = schedules.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> normalizeScheduleKey(entry.getKey(), entry.getValue()),
                entry -> normalizeSchedule(entry.getKey(), entry.getValue()),
                (first, second) -> second,
                LinkedHashMap::new
            ));
    }

    public MaintenanceState copy() {
        normalize();
        MaintenanceState copy = new MaintenanceState();
        copy.global = global.copy();
        copy.servers = servers.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().copy(), (a, b) -> b, LinkedHashMap::new));
        copy.schedules = schedules.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().copy(), (a, b) -> b, LinkedHashMap::new));
        return copy;
    }

    public boolean isEnabled(MaintenanceTarget target) {
        normalize();
        if (target.isGlobal()) {
            return global.isEnabled();
        }
        MaintenanceEntry entry = servers.get(target.storageKey());
        return entry != null && entry.isEnabled();
    }

    public Optional<MaintenanceEntry> entry(MaintenanceTarget target) {
        normalize();
        if (target.isGlobal()) {
            return Optional.of(global);
        }
        return Optional.ofNullable(servers.get(target.storageKey()));
    }

    public MaintenanceEntry enable(MaintenanceTarget target, String reason, String actor, Instant now) {
        normalize();
        MaintenanceEntry entry = MaintenanceEntry.enabled(target, reason, actor, now);
        if (target.isGlobal()) {
            global = entry;
        } else {
            servers.put(target.storageKey(), entry);
        }
        return entry;
    }

    public boolean disable(MaintenanceTarget target) {
        normalize();
        if (target.isGlobal()) {
            if (!global.isEnabled()) {
                return false;
            }
            global = MaintenanceEntry.disabledGlobal();
            return true;
        }
        return servers.remove(target.storageKey()) != null;
    }

    public MaintenanceSchedule schedule(MaintenanceTarget target, Instant startsAt, String reason, String actor, Instant now) {
        normalize();
        MaintenanceSchedule schedule = new MaintenanceSchedule(target, startsAt, reason, actor, now);
        schedules.put(target.storageKey(), schedule);
        return schedule;
    }

    public Optional<MaintenanceSchedule> cancelSchedule(MaintenanceTarget target) {
        normalize();
        return Optional.ofNullable(schedules.remove(target.storageKey()));
    }

    public Optional<MaintenanceSchedule> schedule(MaintenanceTarget target) {
        normalize();
        return Optional.ofNullable(schedules.get(target.storageKey()));
    }

    public Collection<MaintenanceSchedule> schedules() {
        normalize();
        return schedules.values();
    }

    public Set<String> activeServerKeys() {
        normalize();
        return servers.entrySet().stream()
            .filter(entry -> entry.getValue().isEnabled())
            .map(Map.Entry::getKey)
            .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    public MaintenanceEntry getGlobal() {
        normalize();
        return global;
    }

    public void setGlobal(MaintenanceEntry global) {
        this.global = global;
    }

    public Map<String, MaintenanceEntry> getServers() {
        normalize();
        return servers;
    }

    public void setServers(Map<String, MaintenanceEntry> servers) {
        this.servers = servers;
    }

    public Map<String, MaintenanceSchedule> getSchedules() {
        normalize();
        return schedules;
    }

    public void setSchedules(Map<String, MaintenanceSchedule> schedules) {
        this.schedules = schedules;
    }

    private static MaintenanceEntry normalizeServerEntry(String key, MaintenanceEntry entry) {
        MaintenanceEntry safe = entry == null ? new MaintenanceEntry(MaintenanceTarget.server(key), true, "", "unknown", 0L) : entry;
        safe.setScope(MaintenanceScope.SERVER);
        safe.setTarget(MaintenanceTarget.server(key).storageKey());
        return safe;
    }

    private static String normalizeScheduleKey(String key, MaintenanceSchedule schedule) {
        if (schedule != null) {
            return schedule.target().storageKey();
        }
        return MaintenanceTarget.fromInput(key).storageKey();
    }

    private static MaintenanceSchedule normalizeSchedule(String key, MaintenanceSchedule schedule) {
        if (schedule == null) {
            return new MaintenanceSchedule(MaintenanceTarget.fromInput(key), Instant.EPOCH, "", "unknown", Instant.EPOCH);
        }
        MaintenanceTarget target = schedule.target();
        schedule.setScope(target.scope());
        schedule.setTarget(target.storageKey());
        return schedule;
    }
}
