package com.dleschev.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnvironmentUtils {

    private static final Logger LOG = LogManager.getLogger(EnvironmentUtils.class);

    private EnvironmentUtils() {}

    public static String getEnvOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }

    public static int getServerPort() {
        int port = 8081;
        try {
            port = Integer.parseInt(getEnvOrDefault("CHAT_PORT", "8081"));
        } catch (NumberFormatException e) {
            LOG.warn("Invalid port format, default to {}", port);
        }
        return port;
    }

}
