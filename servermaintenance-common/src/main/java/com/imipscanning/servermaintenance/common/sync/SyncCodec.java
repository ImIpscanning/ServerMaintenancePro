package com.imipscanning.servermaintenance.common.sync;

import com.imipscanning.servermaintenance.common.model.MaintenanceScope;
import com.imipscanning.servermaintenance.common.model.MaintenanceTarget;
import com.imipscanning.servermaintenance.common.service.MaintenanceSyncMessage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public final class SyncCodec {
    public static final String CHANNEL = "servermaintenance:sync";

    private SyncCodec() {
    }

    public static byte[] encode(MaintenanceSyncMessage message) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream output = new DataOutputStream(bytes);
            output.writeUTF(message.type());
            output.writeUTF(message.target().scope().name());
            output.writeUTF(message.target().name());
            output.writeUTF(message.reason() == null ? "" : message.reason());
            output.writeUTF(message.actor() == null ? "" : message.actor());
            output.writeLong(message.startsAt());
            output.writeUTF(message.time() == null ? "" : message.time());
            output.flush();
            return bytes.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to encode sync message", ex);
        }
    }

    public static MaintenanceSyncMessage decode(byte[] payload) {
        try {
            DataInputStream input = new DataInputStream(new ByteArrayInputStream(payload));
            String type = input.readUTF();
            MaintenanceScope scope = MaintenanceScope.valueOf(input.readUTF());
            String targetName = input.readUTF();
            MaintenanceTarget target = scope == MaintenanceScope.GLOBAL ? MaintenanceTarget.global() : MaintenanceTarget.server(targetName);
            String reason = input.readUTF();
            String actor = input.readUTF();
            long startsAt = input.readLong();
            String time = input.readUTF();
            return new MaintenanceSyncMessage(type, target, reason, actor, startsAt, time);
        } catch (IOException | IllegalArgumentException ex) {
            throw new IllegalStateException("Unable to decode sync message", ex);
        }
    }
}
