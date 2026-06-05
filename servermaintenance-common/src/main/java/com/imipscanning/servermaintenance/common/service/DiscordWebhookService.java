package com.imipscanning.servermaintenance.common.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.imipscanning.servermaintenance.common.config.DiscordSettings;
import com.imipscanning.servermaintenance.common.model.DiscordAlert;
import com.imipscanning.servermaintenance.common.util.LoggerWrapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;

public final class DiscordWebhookService {
    private final LoggerWrapper logger;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new GsonBuilder().disableHtmlEscaping().create();
    private final AtomicLong lastSent = new AtomicLong(0L);
    private volatile DiscordSettings settings = new DiscordSettings();

    public DiscordWebhookService(LoggerWrapper logger) {
        this.logger = logger;
    }

    public void configure(DiscordSettings settings) {
        this.settings = Objects.requireNonNullElseGet(settings, DiscordSettings::new);
    }

    public boolean configured() {
        return settings.isEnabled() && !settings.getWebhookUrl().isBlank();
    }

    public CompletableFuture<Boolean> sendAlert(DiscordAlert alert) {
        if (!configured()) {
            return CompletableFuture.completedFuture(false);
        }
        long now = System.currentTimeMillis();
        long cooldown = settings.getCooldownSeconds() * 1000L;
        long previous = lastSent.get();
        if (cooldown > 0 && now - previous < cooldown) {
            return CompletableFuture.completedFuture(false);
        }
        lastSent.set(now);
        return post(buildPayload(alert));
    }

    public CompletableFuture<Boolean> sendTest(String actor) {
        if (!configured()) {
            return CompletableFuture.completedFuture(false);
        }
        DiscordAlert alert = DiscordAlert.of(
            "test",
            "ServerMaintenance Pro - Test webhook",
            com.imipscanning.servermaintenance.common.model.MaintenanceTarget.global(),
            "Mensaje de prueba solicitado desde el comando.",
            actor,
            "",
            0x3498DB
        );
        return post(buildPayload(alert));
    }

    private CompletableFuture<Boolean> post(Map<String, Object> payload) {
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(URI.create(settings.getWebhookUrl()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)))
                .build();
        } catch (IllegalArgumentException ex) {
            logger.warning("Discord webhook invalido. Revisa la URL configurada.");
            return CompletableFuture.completedFuture(false);
        }
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding())
            .thenApply(response -> response.statusCode() >= 200 && response.statusCode() < 300)
            .exceptionally(ex -> {
                logger.warning("No se pudo enviar alerta Discord: " + ex.getMessage());
                return false;
            });
    }

    private Map<String, Object> buildPayload(DiscordAlert alert) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("username", settings.getUsername());
        if (!settings.getAvatarUrl().isBlank()) {
            payload.put("avatar_url", settings.getAvatarUrl());
        }

        Map<String, Object> embed = new LinkedHashMap<>();
        embed.put("title", alert.title());
        embed.put("color", alert.color());
        embed.put("timestamp", Instant.now().toString());
        embed.put("description", alert.reason() == null || alert.reason().isBlank() ? "Sin razon especificada." : alert.reason());

        List<Map<String, Object>> fields = new ArrayList<>();
        fields.add(field("Target", alert.target().displayName(), true));
        fields.add(field("Ejecutado por", alert.actor() == null || alert.actor().isBlank() ? "console" : alert.actor(), true));
        if (alert.time() != null && !alert.time().isBlank()) {
            fields.add(field("Tiempo", alert.time(), true));
        }
        alert.fields().forEach((name, value) -> fields.add(field(name, value, false)));
        embed.put("fields", fields);
        payload.put("embeds", List.of(embed));
        return payload;
    }

    private Map<String, Object> field(String name, String value, boolean inline) {
        Map<String, Object> field = new LinkedHashMap<>();
        field.put("name", name);
        field.put("value", value == null || value.isBlank() ? "-" : value);
        field.put("inline", inline);
        return field;
    }
}
