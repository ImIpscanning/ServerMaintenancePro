package com.imipscanning.servermaintenance.common.config;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class MaintenanceSettings {
    private String language = "es";
    private boolean persistState = true;
    private String storageFile = "maintenance-state.json";
    private String defaultReason = "Servidor en mantenimiento.";
    private boolean allowBypassJoin = true;
    private boolean redirectToFallback = true;
    private boolean kickIfNoFallback = true;
    private boolean sendPlayersOnServerMaintenance = true;
    private boolean keepBypassPlayersInside = true;
    private List<String> fallbackServers = new ArrayList<>();
    private List<Duration> countdownTimes = new ArrayList<>();
    private DiscordSettings discord = new DiscordSettings();

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public boolean isPersistState() {
        return persistState;
    }

    public void setPersistState(boolean persistState) {
        this.persistState = persistState;
    }

    public String getStorageFile() {
        return storageFile == null || storageFile.isBlank() ? "maintenance-state.json" : storageFile;
    }

    public void setStorageFile(String storageFile) {
        this.storageFile = storageFile;
    }

    public String getDefaultReason() {
        return defaultReason == null || defaultReason.isBlank() ? "Servidor en mantenimiento." : defaultReason;
    }

    public void setDefaultReason(String defaultReason) {
        this.defaultReason = defaultReason;
    }

    public boolean isAllowBypassJoin() {
        return allowBypassJoin;
    }

    public void setAllowBypassJoin(boolean allowBypassJoin) {
        this.allowBypassJoin = allowBypassJoin;
    }

    public boolean isRedirectToFallback() {
        return redirectToFallback;
    }

    public void setRedirectToFallback(boolean redirectToFallback) {
        this.redirectToFallback = redirectToFallback;
    }

    public boolean isKickIfNoFallback() {
        return kickIfNoFallback;
    }

    public void setKickIfNoFallback(boolean kickIfNoFallback) {
        this.kickIfNoFallback = kickIfNoFallback;
    }

    public boolean isSendPlayersOnServerMaintenance() {
        return sendPlayersOnServerMaintenance;
    }

    public void setSendPlayersOnServerMaintenance(boolean sendPlayersOnServerMaintenance) {
        this.sendPlayersOnServerMaintenance = sendPlayersOnServerMaintenance;
    }

    public boolean isKeepBypassPlayersInside() {
        return keepBypassPlayersInside;
    }

    public void setKeepBypassPlayersInside(boolean keepBypassPlayersInside) {
        this.keepBypassPlayersInside = keepBypassPlayersInside;
    }

    public List<String> getFallbackServers() {
        return fallbackServers == null ? List.of() : List.copyOf(fallbackServers);
    }

    public void setFallbackServers(List<String> fallbackServers) {
        this.fallbackServers = new ArrayList<>(fallbackServers == null ? List.of() : fallbackServers);
    }

    public List<Duration> getCountdownTimes() {
        return countdownTimes == null ? List.of() : List.copyOf(countdownTimes);
    }

    public void setCountdownTimes(List<Duration> countdownTimes) {
        this.countdownTimes = new ArrayList<>(countdownTimes == null ? List.of() : countdownTimes);
    }

    public DiscordSettings getDiscord() {
        if (discord == null) {
            discord = new DiscordSettings();
        }
        return discord;
    }

    public void setDiscord(DiscordSettings discord) {
        this.discord = discord;
    }
}
