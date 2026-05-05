package com.ordermanagement.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

// PATTERN: Singleton (Pattern 1)
public class ApplicationConfig {

    private static final Logger logger = Logger.getLogger(ApplicationConfig.class.getName());
    private static volatile ApplicationConfig instance;
    private final Properties properties;

    private ApplicationConfig() {
        properties = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                properties.load(is);
                logger.info("Application properties loaded successfully.");
            } else {
                logger.warning("application.properties not found on classpath; using defaults.");
            }
        } catch (IOException e) {
            logger.severe("Failed to load application.properties: " + e.getMessage());
        }
    }

    // Thread-safe double-checked locking singleton
    public static ApplicationConfig getInstance() {
        if (instance == null) {
            synchronized (ApplicationConfig.class) {
                if (instance == null) {
                    instance = new ApplicationConfig();
                }
            }
        }
        return instance;
    }

    public String getProperty(String key) {
        String envVal = System.getenv(toEnvKey(key));
        if (envVal != null && !envVal.isBlank()) return envVal;
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        String envVal = System.getenv(toEnvKey(key));
        if (envVal != null && !envVal.isBlank()) return envVal;
        return properties.getProperty(key, defaultValue);
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // db.pool.size → DB_POOL_SIZE
    private static String toEnvKey(String key) {
        return key.toUpperCase().replace('.', '_').replace('-', '_');
    }
}
