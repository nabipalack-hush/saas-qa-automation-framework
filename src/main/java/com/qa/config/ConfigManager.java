package com.qa.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.util.Properties;

/**
 * Loads config.properties and exposes typed getters.
 * Environment overrides via system properties (e.g., -Denv=staging).
 */
public class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static final Properties props = new Properties();

    static {
        String env = System.getProperty("env", "qa");
        String filename = "config-" + env + ".properties";
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(filename)) {
            if (is != null) {
                props.load(is);
                log.info("Loaded config: {}", filename);
            } else {
                log.warn("Config file not found: {}, using defaults", filename);
            }
        } catch (Exception e) {
            log.error("Failed to load config", e);
        }
        // System properties override file values
        props.putAll(System.getProperties());
    }

    private ConfigManager() {}

    public static String get(String key) {
        return props.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public static String getBaseUrl() {
        return get("base.url", "https://reqres.in");
    }

    public static String getApiBaseUrl() {
        return get("api.base.url", "https://reqres.in/api");
    }

    public static String getBrowser() {
        return get("browser", "chrome");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "true"));
    }

    public static int getImplicitWait() {
        return Integer.parseInt(get("implicit.wait", "10"));
    }

    public static int getExplicitWait() {
        return Integer.parseInt(get("explicit.wait", "20"));
    }
}
