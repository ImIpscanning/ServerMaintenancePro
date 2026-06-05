package com.imipscanning.servermaintenance.velocity;

import com.imipscanning.servermaintenance.common.util.LoggerWrapper;
import org.slf4j.Logger;

public final class VelocityPluginLogger implements LoggerWrapper {
    private final Logger logger;

    public VelocityPluginLogger(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void info(String message) {
        logger.info(message);
    }

    @Override
    public void warning(String message) {
        logger.warn(message);
    }

    @Override
    public void severe(String message, Throwable throwable) {
        logger.error(message, throwable);
    }
}
