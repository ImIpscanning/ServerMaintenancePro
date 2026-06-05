package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.command.RootMaintenanceCommand;
import com.imipscanning.servermaintenance.common.config.YamlConfig;
import com.imipscanning.servermaintenance.common.hub.MaintenanceChatMenu;
import com.imipscanning.servermaintenance.common.hub.MaintenanceHubService;
import com.imipscanning.servermaintenance.common.model.CountdownAnnouncement;
import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.CountdownService;
import com.imipscanning.servermaintenance.common.service.DiscordWebhookService;
import com.imipscanning.servermaintenance.common.service.MaintenanceService;
import com.imipscanning.servermaintenance.common.service.MaintenanceSyncMessage;
import com.imipscanning.servermaintenance.common.service.MessageService;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.service.ScheduleService;
import com.imipscanning.servermaintenance.common.service.StateSyncService;
import com.imipscanning.servermaintenance.common.service.ValidationService;
import com.imipscanning.servermaintenance.common.storage.JsonStorageService;
import com.imipscanning.servermaintenance.common.sync.SyncCodec;
import com.imipscanning.servermaintenance.common.util.LoggerWrapper;
import com.imipscanning.servermaintenance.paper.gui.MaintenanceGuiListener;
import com.imipscanning.servermaintenance.paper.gui.MaintenanceGuiMenu;
import com.imipscanning.servermaintenance.paper.scheduler.PaperSchedulerAdapter;
import com.imipscanning.servermaintenance.paper.scheduler.ScheduledTaskHandle;
import com.imipscanning.servermaintenance.paper.scheduler.SchedulerAdapter;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class ServerMaintenancePaperPlugin extends JavaPlugin {
    private LoggerWrapper loggerWrapper;
    private SchedulerAdapter scheduler;
    private ScheduledTaskHandle ticker = ScheduledTaskHandle.noop();
    private PermissionService permissionService;
    private PaperRuntimeConfig runtimeConfig;
    private MaintenanceCommandServices services;
    private PaperMaintenancePlatform commandPlatform;
    private RootMaintenanceCommand rootCommand;
    private MaintenanceGuiMenu guiMenu;
    private VisualCountdownService visualCountdownService;

    @Override
    public void onEnable() {
        loggerWrapper = new PaperPluginLogger(getLogger());
        permissionService = new PermissionService();
        scheduler = new PaperSchedulerAdapter(this, loggerWrapper);
        reloadPlugin();
        PluginCommand command = getCommand("maintenance");
        if (command != null) {
            PaperMaintenanceCommand executor = new PaperMaintenanceCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
        getServer().getPluginManager().registerEvents(new MaintenanceGuiListener(this), this);
        getServer().getPluginManager().registerEvents(new PaperPlayerListener(this), this);
        getServer().getMessenger().registerIncomingPluginChannel(this, SyncCodec.CHANNEL, new PaperSyncListener(this));
        getServer().getMessenger().registerOutgoingPluginChannel(this, SyncCodec.CHANNEL);
        getLogger().info("ServerMaintenancePro Paper enabled.");
    }

    @Override
    public void onDisable() {
        ticker.cancel();
        if (services != null) {
            services.maintenanceService().save();
        }
    }

    public void reloadPlugin() {
        ticker.cancel();
        YamlConfig config = YamlConfig.load(dataPath("config.yml"), resource("config.yml"), loggerWrapper);
        YamlConfig messages = YamlConfig.load(dataPath("messages.yml"), resource("messages.yml"), loggerWrapper);
        YamlConfig gui = YamlConfig.load(dataPath("gui.yml"), resource("gui.yml"), loggerWrapper);
        PaperRuntimeConfig loadedConfig = PaperConfigLoader.load(config);
        DiscordWebhookService discord = new DiscordWebhookService(loggerWrapper);
        MaintenanceService maintenance = new MaintenanceService(
            new JsonStorageService(dataPath(loadedConfig.settings().getStorageFile()), loggerWrapper),
            loadedConfig.settings(),
            loggerWrapper,
            StateSyncService.noop(),
            discord
        );
        ScheduleService schedule = new ScheduleService(maintenance);
        CountdownService countdown = new CountdownService(maintenance, loadedConfig.settings().getCountdownTimes());
        MessageService messageService = new MessageService(messages);
        MaintenanceHubService hubService = new MaintenanceHubService(permissionService);
        MaintenanceChatMenu chatMenu = new MaintenanceChatMenu(messageService);
        this.runtimeConfig = loadedConfig;
        this.services = new MaintenanceCommandServices(
            maintenance,
            schedule,
            countdown,
            messageService,
            permissionService,
            new ValidationService(),
            discord,
            hubService,
            chatMenu
        );
        this.commandPlatform = new PaperMaintenancePlatform(this);
        this.rootCommand = new RootMaintenanceCommand(services, true);
        this.guiMenu = new MaintenanceGuiMenu(gui);
        this.visualCountdownService = new VisualCountdownService(this);
        this.ticker = scheduler.runRepeating(this::tick, 20L, 20L);
    }

    public void applySync(MaintenanceSyncMessage message) {
        scheduler.runGlobal(() -> {
            switch (message.type()) {
                case "MAINTENANCE_ENABLED" -> {
                    if (!services.maintenanceService().isEnabled(message.target())) {
                        services.maintenanceService().enable(message.target(), message.reason(), message.actor());
                    }
                }
                case "MAINTENANCE_DISABLED" -> {
                    if (services.maintenanceService().isEnabled(message.target())) {
                        services.maintenanceService().disable(message.target(), message.actor());
                    }
                }
                case "SCHEDULE_CREATED" -> {
                    Duration delay = Duration.ofMillis(Math.max(1000L, message.startsAt() - System.currentTimeMillis()));
                    services.scheduleService().schedule(message.target(), delay, message.reason(), message.actor());
                }
                case "SCHEDULE_CANCELLED" -> services.scheduleService().cancel(message.target(), message.actor());
                case "COUNTDOWN" -> {
                    Duration remaining = Duration.ofMillis(Math.max(1000L, message.startsAt() - System.currentTimeMillis()));
                    visualCountdownService.show(new CountdownAnnouncement(message.target(), remaining, message.startsAt(), message.reason(), message.actor()));
                }
                default -> loggerWrapper.warning("Tipo sync desconocido: " + message.type());
            }
        });
    }

    private void tick() {
        if (runtimeConfig.visualCountdown()) {
            for (CountdownAnnouncement announcement : services.countdownService().poll(Instant.now())) {
                visualCountdownService.show(announcement);
            }
        }
        List<MaintenanceSchedule> activated = services.scheduleService().activateDue(Instant.now());
        for (MaintenanceSchedule schedule : activated) {
            MaintenanceTarget target = schedule.target();
            if (target.isGlobal() || target.name().equalsIgnoreCase(runtimeConfig.serverName())) {
                Bukkit.getConsoleSender().sendMessage(services.messageService().component(
                    "maintenance.activated_local",
                    java.util.Map.of("target", target.displayName(), "reason", schedule.getReason()),
                    "&eMantenimiento activado para &f%target%&e. Razon: &f%reason%"
                ));
            }
        }
    }

    private Path dataPath(String file) {
        return getDataFolder().toPath().resolve(file);
    }

    private InputStream resource(String name) {
        return getResource(name);
    }

    public LoggerWrapper loggerWrapper() {
        return loggerWrapper;
    }

    public SchedulerAdapter scheduler() {
        return scheduler;
    }

    public PaperRuntimeConfig runtimeConfig() {
        return runtimeConfig;
    }

    public MaintenanceCommandServices services() {
        return services;
    }

    public PaperMaintenancePlatform commandPlatform() {
        return commandPlatform;
    }

    public RootMaintenanceCommand rootCommand() {
        return rootCommand;
    }

    public MaintenanceGuiMenu guiMenu() {
        return guiMenu;
    }
}
