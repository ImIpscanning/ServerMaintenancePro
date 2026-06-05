package com.imipscanning.servermaintenance.paper;

import com.imipscanning.servermaintenance.common.util.LoggerWrapper;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class PaperPluginLogger implements LoggerWrapper {
    private final Logger logger;

    public PaperPluginLogger(Logger logger) {
        this.logger = logger;
    }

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
}
