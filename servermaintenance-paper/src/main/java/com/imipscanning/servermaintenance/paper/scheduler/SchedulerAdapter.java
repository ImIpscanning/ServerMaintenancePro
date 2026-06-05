package com.imipscanning.servermaintenance.paper.scheduler;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

public interface SchedulerAdapter {
    ScheduledTaskHandle runAsync(Runnable task);

    ScheduledTaskHandle runGlobal(Runnable task);

    ScheduledTaskHandle runEntity(Entity entity, Runnable task);

    ScheduledTaskHandle runRegion(Location location, Runnable task);

    ScheduledTaskHandle runLater(Runnable task, long delayTicks);

    ScheduledTaskHandle runRepeating(Runnable task, long delayTicks, long periodTicks);
}
