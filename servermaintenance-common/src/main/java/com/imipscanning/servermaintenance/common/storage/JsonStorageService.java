package com.imipscanning.servermaintenance.common.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.imipscanning.servermaintenance.common.model.MaintenanceState;
import com.imipscanning.servermaintenance.common.util.LoggerWrapper;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;

public final class JsonStorageService implements StorageService {
    private final Path path;
    private final LoggerWrapper logger;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public JsonStorageService(Path path, LoggerWrapper logger) {
        this.path = path;
        this.logger = logger;
    }

    @Override
    public MaintenanceState load() {
        if (Files.notExists(path)) {
            return new MaintenanceState();
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            MaintenanceState state = gson.fromJson(reader, MaintenanceState.class);
            if (state == null) {
                return new MaintenanceState();
            }
            state.normalize();
            return state;
        } catch (Exception ex) {
            logger.severe("El archivo de estado esta corrupto o no se pudo leer: " + path, ex);
            quarantineCorruptFile();
            return new MaintenanceState();
        }
    }

    @Override
    public StorageResult save(MaintenanceState state) {
        try {
            Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp)) {
                gson.toJson(state.copy(), writer);
            }
            moveAtomically(temp, path);
            return StorageResult.ok("Estado guardado");
        } catch (Exception ex) {
            logger.severe("No se pudo guardar estado de mantenimiento: " + path, ex);
            return StorageResult.fail("No se pudo guardar estado", ex);
        }
    }

    private void moveAtomically(Path temp, Path target) throws IOException {
        try {
            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void quarantineCorruptFile() {
        try {
            Path target = path.resolveSibling(path.getFileName() + ".corrupt-" + Instant.now().toEpochMilli());
            Files.move(path, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            logger.warning("No se pudo mover el archivo corrupto: " + ex.getMessage());
        }
    }
}
