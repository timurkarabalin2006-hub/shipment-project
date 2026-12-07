package kz.nku.shipment.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings from application.properties on the classpath.
 * Environment variables override file values, e.g. DB_TYPE overrides db.type.
 */
public class AppConfig {

    private final Properties props = new Properties();

    public AppConfig() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read application.properties", e);
        }
    }

    public String get(String key) {
        String envKey = key.toUpperCase().replace('.', '_');
        String fromEnv = System.getenv(envKey);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        String value = props.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Missing setting: " + key);
        }
        return value.trim();
    }
}
