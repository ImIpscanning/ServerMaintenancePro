package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.config.MaintenanceSettings;

public record PaperRuntimeConfig(
    MaintenanceSettings settings,
    String serverName,
    boolean syncWithVelocity,
    boolean visualCountdown,
    VisualOptions visuals,
    HubOptions hub,
    SoundOptions sounds
) {
    public record VisualOptions(
        boolean chat,
        boolean title,
        boolean actionbar,
        boolean bossbar,
        String bossbarColor,
        String bossbarStyle
    ) {
    }

    public record HubOptions(
        boolean guiEnabled,
        boolean chatHubEnabled,
        boolean openGuiWhenUsingMaintWithoutArgs
    ) {
    }

    public record SoundOptions(boolean enabled, String click, String error, String success) {
    }
}
