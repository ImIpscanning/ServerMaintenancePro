package com.imipscanning.servermaintenance.common.util;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public interface LoggerWrapper {
    void info(String message);

    void warning(String message);

    void severe(String message, Throwable throwable);

    default void debug(String message) {
        info(message);
    }

    static LoggerWrapper javaLogger(Logger logger) {
        Objects.requireNonNull(logger, "logger");
        return new LoggerWrapper() {
            @Override
            public void info(String message) {
                logger.info(message);
            }

            @Override
            public void warning(String message) {
                logger.warning(message);
            }

            @Override
            public void severe(String message, Throwable throwable) {
                logger.log(Level.SEVERE, message, throwable);
            }
        };
    }
}
