package com.imipscanning.servermaintenance.common.config;

import com.imipscanning.servermaintenance.common.util.LoggerWrapper;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class YamlConfig {
    private final Path path;
    private final LoggerWrapper logger;
    private Map<String, Object> root;

    private YamlConfig(Path path, LoggerWrapper logger, Map<String, Object> root) {
        this.path = path;
        this.logger = logger;
        this.root = root;
    }

    public static YamlConfig load(Path path, InputStream defaults, LoggerWrapper logger) {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(logger, "logger");
        try {
            if (Files.notExists(path) && defaults != null) {
                Files.createDirectories(path.getParent());
                Files.copy(defaults, path);
            }
            Map<String, Object> data = new LinkedHashMap<>();
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    Object loaded = new Yaml().load(reader);
                    if (loaded instanceof Map<?, ?> map) {
                        data = castMap(map);
                    }
                }
            }
            return new YamlConfig(path, logger, data);
        } catch (IOException ex) {
            logger.severe("No se pudo cargar YAML: " + path, ex);
            return new YamlConfig(path, logger, new LinkedHashMap<>());
        }
    }

    public String getString(String key, String fallback) {
        Object value = get(key);
        return value == null ? fallback : String.valueOf(value);
    }

    public boolean getBoolean(String key, boolean fallback) {
        Object value = get(key);
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof String text) {
            return Boolean.parseBoolean(text);
        }
        return fallback;
    }

    public int getInt(String key, int fallback) {
        Object value = get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    public List<String> getStringList(String key) {
        Object value = get(key);
        if (value instanceof List<?> list) {
            List<String> result = new ArrayList<>();
            for (Object item : list) {
                result.add(String.valueOf(item));
            }
            return result;
        }
        if (value instanceof String text && !text.isBlank()) {
            return List.of(text);
        }
        return List.of();
    }

    public Map<String, Object> getSection(String key) {
        Object value = get(key);
        if (value instanceof Map<?, ?> map) {
            return castMap(map);
        }
        return Map.of();
    }

    public Object get(String key) {
        String[] parts = key.split("\\.");
        Object current = root;
        for (String part : parts) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(part);
        }
        return current;
    }

    public Path path() {
        return path;
    }

    public LoggerWrapper logger() {
        return logger;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Map<?, ?> input) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : input.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Map<?, ?> nested) {
                value = castMap(nested);
            }
            result.put(String.valueOf(entry.getKey()), value);
        }
        return result;
    }
}
