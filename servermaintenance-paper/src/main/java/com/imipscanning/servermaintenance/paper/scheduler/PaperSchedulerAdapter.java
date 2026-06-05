package com.imipscanning.servermaintenance.paper.scheduler;

import com.imipscanning.servermaintenance.common.util.LoggerWrapper;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class PaperSchedulerAdapter implements SchedulerAdapter {
    private final Plugin plugin;
    private final LoggerWrapper logger;
    private final boolean foliaApiPresent;

    public PaperSchedulerAdapter(Plugin plugin, LoggerWrapper logger) {
        this.plugin = plugin;
        this.logger = logger;
        this.foliaApiPresent = hasMethod(Bukkit.class, "getGlobalRegionScheduler") && hasMethod(Bukkit.class, "getAsyncScheduler");
    }

    @Override
    public ScheduledTaskHandle runAsync(Runnable task) {
        if (foliaApiPresent) {
            return invokeScheduler("getAsyncScheduler", "runNow", new Class<?>[]{Plugin.class, Consumer.class}, new Object[]{plugin, consumer(task)});
        }
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
        return bukkitTask::cancel;
    }

    @Override
    public ScheduledTaskHandle runGlobal(Runnable task) {
        if (foliaApiPresent) {
            return invokeScheduler("getGlobalRegionScheduler", "run", new Class<?>[]{Plugin.class, Consumer.class}, new Object[]{plugin, consumer(task)});
        }
        BukkitTask bukkitTask = Bukkit.getScheduler().runTask(plugin, task);
        return bukkitTask::cancel;
    }

    @Override
    public ScheduledTaskHandle runEntity(Entity entity, Runnable task) {
        if (foliaApiPresent) {
            try {
                Object scheduler = entity.getClass().getMethod("getScheduler").invoke(entity);
                Method run = scheduler.getClass().getMethod("run", Plugin.class, Consumer.class, Runnable.class);
                Object handle = run.invoke(scheduler, plugin, consumer(task), (Runnable) () -> {
                });
                return cancelHandle(handle);
            } catch (ReflectiveOperationException ex) {
                logger.warning("No se pudo usar EntityScheduler; usando global scheduler: " + ex.getMessage());
            }
        }
        return runGlobal(task);
    }

    @Override
    public ScheduledTaskHandle runRegion(Location location, Runnable task) {
        return runGlobal(task);
    }

    @Override
    public ScheduledTaskHandle runLater(Runnable task, long delayTicks) {
        if (foliaApiPresent) {
            return invokeScheduler("getGlobalRegionScheduler", "runDelayed", new Class<?>[]{Plugin.class, Consumer.class, long.class}, new Object[]{plugin, consumer(task), delayTicks});
        }
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskLater(plugin, task, delayTicks);
        return bukkitTask::cancel;
    }

    @Override
    public ScheduledTaskHandle runRepeating(Runnable task, long delayTicks, long periodTicks) {
        if (foliaApiPresent) {
            return invokeScheduler("getGlobalRegionScheduler", "runAtFixedRate", new Class<?>[]{Plugin.class, Consumer.class, long.class, long.class}, new Object[]{plugin, consumer(task), delayTicks, periodTicks});
        }
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimer(plugin, task, delayTicks, periodTicks);
        return bukkitTask::cancel;
    }

    private ScheduledTaskHandle invokeScheduler(String getter, String method, Class<?>[] types, Object[] args) {
        try {
            Object scheduler = Bukkit.class.getMethod(getter).invoke(null);
            Method run = scheduler.getClass().getMethod(method, types);
            Object handle = run.invoke(scheduler, args);
            return cancelHandle(handle);
        } catch (ReflectiveOperationException ex) {
            logger.warning("Scheduler Folia no disponible para " + method + ": " + ex.getMessage());
            return ScheduledTaskHandle.noop();
        }
    }

    private ScheduledTaskHandle cancelHandle(Object handle) {
        return () -> {
            try {
                handle.getClass().getMethod("cancel").invoke(handle);
            } catch (ReflectiveOperationException ex) {
                logger.warning("No se pudo cancelar tarea: " + ex.getMessage());
            }
        };
    }

    private Consumer<Object> consumer(Runnable task) {
        return ignored -> task.run();
    }

    private boolean hasMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
