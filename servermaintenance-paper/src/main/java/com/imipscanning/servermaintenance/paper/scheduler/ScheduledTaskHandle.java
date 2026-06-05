package com.imipscanning.servermaintenance.paper.scheduler;

@FunctionalInterface
public interface ScheduledTaskHandle {
    void cancel();

    static ScheduledTaskHandle noop() {
        return () -> {
        };
    }
}
