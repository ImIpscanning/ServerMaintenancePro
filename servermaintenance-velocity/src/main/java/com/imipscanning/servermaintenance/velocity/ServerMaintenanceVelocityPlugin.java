package com.imipscanning.servermaintenance.velocity;

import com.google.inject.Inject;
import com.imipscanning.servermaintenance.common.command.MaintenanceCommandServices;
import com.imipscanning.servermaintenance.common.command.RootMaintenanceCommand;
import com.imipscanning.servermaintenance.common.config.YamlConfig;
import com.imipscanning.servermaintenance.common.hub.MaintenanceChatMenu;
import com.imipscanning.servermaintenance.common.hub.MaintenanceHubService;
import com.imipscanning.servermaintenance.common.model.CountdownAnnouncement;
import com.imipscanning.servermaintenance.common.model.DiscordAlert;
import com.imipscanning.servermaintenance.common.model.MaintenanceSchedule;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.CountdownService;
import com.imipscanning.servermaintenance.common.service.DiscordWebhookService;
import com.imipscanning.servermaintenance.common.service.MaintenanceService;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.service.ScheduleService;
import com.imipscanning.servermaintenance.common.service.ValidationService;
import com.imipscanning.servermaintenance.common.service.MessageService;
import com.imipscanning.servermaintenance.common.service.MaintenanceSyncMessage;
import com.imipscanning.servermaintenance.common.storage.JsonStorageService;
import com.imipscanning.servermaintenance.common.sync.SyncCodec;
import com.imipscanning.servermaintenance.common.util.LoggerWrapper;
import com.imipscanning.servermaintenance.common.util.TimeFormatter;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.scheduler.ScheduledTask;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.slf4j.Logger;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Plugin(
    id = "servermaintenancepro",
    name = "ServerMaintenancePro",
    version = "1.0.0",
    authors = {"ImIpscanning"}
)
public final class ServerMaintenanceVelocityPlugin {
    private final ProxyServer proxy;
    private final Logger logger;
    private final Path dataDirectory;
    private final LoggerWrapper loggerWrapper;
    private final ChannelIdentifier syncChannel = MinecraftChannelIdentifier.from(SyncCodec.CHANNEL);

    private volatile VelocityRuntimeConfig runtimeConfig;
    private volatile MaintenanceCommandServices services;
    private volatile VelocityMaintenancePlatform commandPlatform;
    private volatile RootMaintenanceCommand rootCommand;
    private volatile VelocityStateSyncService syncService;
    private volatile ScheduledTask ticker;
    private final PermissionService permissionService = new PermissionService();

    @Inject
    public ServerMaintenanceVelocityPlugin(ProxyServer proxy, Logger logger, @DataDirectory Path dataDirectory) {
        this.proxy = proxy;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
        this.loggerWrapper = new VelocityPluginLogger(logger);
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        proxy.getChannelRegistrar().register(syncChannel);
        reloadPlugin();
        proxy.getEventManager().register(this, new VelocityMaintenanceListener(this));
        CommandManager commandManager = proxy.getCommandManager();
        CommandMeta meta = commandManager.metaBuilder("maintenance")
            .aliases("maint")
            .plugin(this)
            .build();
        commandManager.register(meta, new VelocityMaintenanceCommand(this));
        ticker = proxy.getScheduler()
            .buildTask(this, this::tick)
            .repeat(1L, TimeUnit.SECONDS)
            .schedule();
        logger.info("ServerMaintenancePro Velocity enabled.");
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        if (ticker != null) {
            ticker.cancel();
        }
        if (services != null) {
            services.maintenanceService().save();
        }
    }

    public void reloadPlugin() {
        YamlConfig config = YamlConfig.load(dataDirectory.resolve("config.yml"), resource("config.yml"), loggerWrapper);
        YamlConfig messages = YamlConfig.load(dataDirectory.resolve("messages.yml"), resource("messages.yml"), loggerWrapper);
        VelocityRuntimeConfig loadedConfig = VelocityConfigLoader.load(config);
        DiscordWebhookService discord = new DiscordWebhookService(loggerWrapper);
        VelocityStateSyncService loadedSyncService = new VelocityStateSyncService(proxy, syncChannel, loggerWrapper);
        MaintenanceService maintenance = new MaintenanceService(
            new JsonStorageService(dataDirectory.resolve(loadedConfig.settings().getStorageFile()), loggerWrapper),
            loadedConfig.settings(),
            loggerWrapper,
            loadedSyncService,
            discord
        );
        ScheduleService schedule = new ScheduleService(maintenance);
        CountdownService countdown = new CountdownService(maintenance, loadedConfig.settings().getCountdownTimes());
        MessageService messageService = new MessageService(messages);
        MaintenanceHubService hubService = new MaintenanceHubService(permissionService);
        MaintenanceChatMenu chatMenu = new MaintenanceChatMenu(messageService);
        MaintenanceCommandServices loadedServices = new MaintenanceCommandServices(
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
        this.runtimeConfig = loadedConfig;
        this.syncService = loadedSyncService;
        this.services = loadedServices;
        this.commandPlatform = new VelocityMaintenancePlatform(this);
        this.rootCommand = new RootMaintenanceCommand(loadedServices, false);
    }

    public int movePlayersFromServer(String serverName, boolean useConfiguredFallback) {
        List<Player> players = proxy.getAllPlayers().stream()
            .filter(player -> player.getCurrentServer()
                .map(connection -> connection.getServerInfo().getName().equalsIgnoreCase(serverName))
                .orElse(false))
            .toList();
        int affected = 0;
        for (Player player : players) {
            if (runtimeConfig.settings().isKeepBypassPlayersInside() && permissionService.canBypassServer(player::hasPermission)) {
                continue;
            }
            Optional<RegisteredServer> fallback = useConfiguredFallback ? findFallback(serverName) : Optional.empty();
            if (fallback.isPresent()) {
                player.createConnectionRequest(fallback.get()).fireAndForget();
            } else if (runtimeConfig.settings().isKickIfNoFallback()) {
                player.disconnect(services.messageService().component("maintenance.fallback_failed", Map.of(), "&cNo hay lobby disponible. Intentalo mas tarde."));
            }
            affected++;
        }
        return affected;
    }

    public int sendPlayers(String serverName, String fallbackName) {
        Optional<RegisteredServer> fallback = proxy.getServer(fallbackName);
        if (fallback.isEmpty()) {
            return 0;
        }
        int affected = 0;
        for (Player player : proxy.getAllPlayers()) {
            boolean inServer = player.getCurrentServer()
                .map(connection -> connection.getServerInfo().getName().equalsIgnoreCase(serverName))
                .orElse(false);
            if (inServer) {
                player.createConnectionRequest(fallback.get()).fireAndForget();
                affected++;
            }
        }
        return affected;
    }

    public Optional<RegisteredServer> findFallback(String excludedServer) {
        for (String fallback : runtimeConfig.settings().getFallbackServers()) {
            Optional<RegisteredServer> server = proxy.getServer(fallback);
            if (server.isPresent()
                && !fallback.equalsIgnoreCase(excludedServer)
                && !services.maintenanceService().isEnabled(MaintenanceTarget.server(fallback))) {
                return server;
            }
        }
        return proxy.getAllServers().stream()
            .filter(server -> !server.getServerInfo().getName().equalsIgnoreCase(excludedServer))
            .filter(server -> !services.maintenanceService().isEnabled(MaintenanceTarget.server(server.getServerInfo().getName())))
            .findFirst();
    }

    public Component globalDeniedMessage() {
        String reason = services.maintenanceService().entry(MaintenanceTarget.global())
            .map(entry -> entry.getReason().isBlank() ? runtimeConfig.settings().getDefaultReason() : entry.getReason())
            .orElse(runtimeConfig.settings().getDefaultReason());
        return services.messageService().component(
            "maintenance.join_denied_global",
            Map.of("reason", reason, "target", "global"),
            "&cEl network esta en mantenimiento. Razon: &f%reason%"
        );
    }

    public Component serverDeniedMessage(String server) {
        String reason = services.maintenanceService().entry(MaintenanceTarget.server(server))
            .map(entry -> entry.getReason().isBlank() ? runtimeConfig.settings().getDefaultReason() : entry.getReason())
            .orElse(runtimeConfig.settings().getDefaultReason());
        return services.messageService().component(
            "maintenance.join_denied_server",
            Map.of("server", server, "target", server, "reason", reason),
            "&cEl servidor &f%server% &cesta en mantenimiento. Razon: &f%reason%"
        );
    }

    private void tick() {
        MaintenanceCommandServices activeServices = services;
        VelocityRuntimeConfig activeConfig = runtimeConfig;
        if (activeServices == null || activeConfig == null) {
            return;
        }
        if (activeConfig.countdownEnabled()) {
            for (CountdownAnnouncement announcement : activeServices.countdownService().poll(Instant.now())) {
                broadcastCountdown(announcement);
            }
        }
        List<MaintenanceSchedule> activated = activeServices.scheduleService().activateDue(Instant.now());
        for (MaintenanceSchedule schedule : activated) {
            if (!schedule.target().isGlobal() && activeConfig.settings().isSendPlayersOnServerMaintenance()) {
                movePlayersFromServer(schedule.target().name(), true);
            }
        }
    }

    private void broadcastCountdown(CountdownAnnouncement announcement) {
        String time = TimeFormatter.formatShort(announcement.remaining());
        Component message = services.messageService().component(
            "maintenance.countdown",
            Map.of(
                "target", announcement.target().displayName(),
                "server", announcement.target().displayName(),
                "time", time,
                "countdown", time,
                "reason", announcement.reason()
            ),
            "&eMantenimiento de &f%target% &een &c%time%&e. Razon: &f%reason%"
        );
        proxy.sendMessage(message);
        if (syncService != null) {
            syncService.publish(new MaintenanceSyncMessage(
                "COUNTDOWN",
                announcement.target(),
                announcement.reason(),
                announcement.createdBy(),
                announcement.startsAt(),
                time
            ));
        }
        Title title = Title.title(Component.text("ServerMaintenance Pro"), message, Title.Times.times(Duration.ofMillis(250), Duration.ofSeconds(3), Duration.ofMillis(500)));
        BossBar bossBar = BossBar.bossBar(message, 1.0f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
        for (Player player : proxy.getAllPlayers()) {
            player.sendActionBar(message);
            player.showTitle(title);
            player.showBossBar(bossBar);
        }
        proxy.getScheduler().buildTask(this, () -> proxy.getAllPlayers().forEach(player -> player.hideBossBar(bossBar)))
            .delay(5L, TimeUnit.SECONDS)
            .schedule();
        if (runtimeConfig.settings().getDiscord().isNotifyOnCountdown()) {
            services.discordWebhookService().sendAlert(DiscordAlert.of(
                "countdown",
                "Countdown de mantenimiento",
                announcement.target(),
                announcement.reason(),
                announcement.createdBy(),
                time,
                0xF1C40F
            ));
        }
    }

    private InputStream resource(String name) {
        return getClass().getClassLoader().getResourceAsStream(name);
    }

    public ProxyServer proxy() {
        return proxy;
    }

    public VelocityRuntimeConfig runtimeConfig() {
        return runtimeConfig;
    }

    public MaintenanceCommandServices services() {
        return services;
    }

    public VelocityMaintenancePlatform commandPlatform() {
        return commandPlatform;
    }

    public RootMaintenanceCommand rootCommand() {
        return rootCommand;
    }

    public PermissionService permissionService() {
        return permissionService;
    }
}
