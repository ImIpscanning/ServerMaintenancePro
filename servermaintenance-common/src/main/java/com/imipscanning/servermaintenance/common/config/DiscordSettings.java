package com.imipscanning.servermaintenance.common.config;

public final class DiscordSettings {
    private boolean enabled;
    private String webhookUrl = "";
    private String username = "ServerMaintenance";
    private String avatarUrl = "";
    private boolean notifyOnEnable = true;
    private boolean notifyOnDisable = true;
    private boolean notifyOnSchedule = true;
    private boolean notifyOnCancel = true;
    private boolean notifyOnCountdown;
    private int cooldownSeconds = 15;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getWebhookUrl() {
        return webhookUrl == null ? "" : webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public String getUsername() {
        return username == null || username.isBlank() ? "ServerMaintenance" : username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAvatarUrl() {
        return avatarUrl == null ? "" : avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public boolean isNotifyOnEnable() {
        return notifyOnEnable;
    }

    public void setNotifyOnEnable(boolean notifyOnEnable) {
        this.notifyOnEnable = notifyOnEnable;
    }

    public boolean isNotifyOnDisable() {
        return notifyOnDisable;
    }

    public void setNotifyOnDisable(boolean notifyOnDisable) {
        this.notifyOnDisable = notifyOnDisable;
    }

    public boolean isNotifyOnSchedule() {
        return notifyOnSchedule;
    }

    public void setNotifyOnSchedule(boolean notifyOnSchedule) {
        this.notifyOnSchedule = notifyOnSchedule;
    }

    public boolean isNotifyOnCancel() {
        return notifyOnCancel;
    }

    public void setNotifyOnCancel(boolean notifyOnCancel) {
        this.notifyOnCancel = notifyOnCancel;
    }

    public boolean isNotifyOnCountdown() {
        return notifyOnCountdown;
    }

    public void setNotifyOnCountdown(boolean notifyOnCountdown) {
        this.notifyOnCountdown = notifyOnCountdown;
    }

    public int getCooldownSeconds() {
        return Math.max(0, cooldownSeconds);
    }

    public void setCooldownSeconds(int cooldownSeconds) {
        this.cooldownSeconds = cooldownSeconds;
    }
}
