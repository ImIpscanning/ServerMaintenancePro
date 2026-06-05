package com.imipscanning.servermaintenance.velocity;

import com.imipscanning.servermaintenance.common.service.MaintenanceSyncMessage;
import com.imipscanning.servermaintenance.common.service.StateSyncService;
import com.imipscanning.servermaintenance.common.sync.SyncCodec;
import com.imipscanning.servermaintenance.common.util.LoggerWrapper;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;

public final class VelocityStateSyncService implements StateSyncService {
    private final ProxyServer proxy;
    private final ChannelIdentifier channel;
    private final LoggerWrapper logger;

    public VelocityStateSyncService(ProxyServer proxy, ChannelIdentifier channel, LoggerWrapper logger) {
        this.proxy = proxy;
        this.channel = channel;
        this.logger = logger;
    }

    @Override
    public void publish(MaintenanceSyncMessage message) {
        byte[] payload = SyncCodec.encode(message);
        proxy.getAllServers().forEach(server -> {
            try {
                server.sendPluginMessage(channel, payload);
            } catch (RuntimeException ex) {
                logger.warning("No se pudo sincronizar estado con " + server.getServerInfo().getName() + ": " + ex.getMessage());
            }
        });
    }
}
