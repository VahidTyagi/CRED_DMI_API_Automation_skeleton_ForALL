package com.cred.dmi.api.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Singleton ConfigManager — loads config.properties once and provides
 * typed getters used throughout the framework.
 */
public class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static ConfigManager instance;
    private final Properties props = new Properties();

    private ConfigManager() {
        String path = "src/test/resources/config.properties";
        try (FileInputStream fis = new FileInputStream(path)) {
            props.load(fis);
            log.info("config.properties loaded from: {}", path);
        } catch (IOException e) {
            log.error("Failed to load config.properties: {}", e.getMessage());
            throw new RuntimeException("Cannot load configuration file", e);
        }
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) instance = new ConfigManager();
            }
        }
        return instance;
    }

    public String get(String key) {
        String value = props.getProperty(key);
        if (value == null) log.warn("Property not found: {}", key);
        return value;
    }

    public String getBaseUrl() {
        String env = get("env");
        return get("base.url." + env);
    }

    public String getAuthToken() {
        return get("auth.token");
    }

    public int getConnectionTimeout() {
        return Integer.parseInt(get("connection.timeout"));
    }

    public int getReadTimeout() {
        return Integer.parseInt(get("read.timeout"));
    }

    public int getRetryCount() {
        return Integer.parseInt(get("retry.count"));
    }

    public long getRetryDelay() {
        return Long.parseLong(get("retry.delay.ms"));
    }
}
