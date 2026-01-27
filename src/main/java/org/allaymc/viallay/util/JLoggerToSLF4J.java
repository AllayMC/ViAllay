package org.allaymc.viallay.util;

import org.slf4j.Logger;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

/**
 * A java.util.logging.Logger wrapper that redirects to SLF4J.
 */
public class JLoggerToSLF4J extends java.util.logging.Logger {

    private final Logger slf4jLogger;

    public JLoggerToSLF4J(Logger slf4jLogger) {
        super(slf4jLogger.getName(), null);
        this.slf4jLogger = slf4jLogger;
        setLevel(Level.ALL);
        setUseParentHandlers(false);
        addHandler(new SLF4JHandler());
    }

    private class SLF4JHandler extends Handler {
        @Override
        public void publish(LogRecord record) {
            if (record == null) return;

            String message = record.getMessage();
            if (message == null) return;

            Level level = record.getLevel();
            Throwable thrown = record.getThrown();

            if (level.intValue() >= Level.SEVERE.intValue()) {
                if (thrown != null) {
                    slf4jLogger.error(message, thrown);
                } else {
                    slf4jLogger.error(message);
                }
            } else if (level.intValue() >= Level.WARNING.intValue()) {
                if (thrown != null) {
                    slf4jLogger.warn(message, thrown);
                } else {
                    slf4jLogger.warn(message);
                }
            } else if (level.intValue() >= Level.INFO.intValue()) {
                if (thrown != null) {
                    slf4jLogger.info(message, thrown);
                } else {
                    slf4jLogger.info(message);
                }
            } else if (level.intValue() >= Level.FINE.intValue()) {
                if (thrown != null) {
                    slf4jLogger.debug(message, thrown);
                } else {
                    slf4jLogger.debug(message);
                }
            } else {
                if (thrown != null) {
                    slf4jLogger.trace(message, thrown);
                } else {
                    slf4jLogger.trace(message);
                }
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() throws SecurityException {
        }
    }
}
