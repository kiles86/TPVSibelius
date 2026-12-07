package com.mycompany.tpvbar;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {
    private static final String CONFIG_FILE = "tpvbar.properties";

    private DatabaseConfig() {
    }

    public static Connection connect() throws SQLException {
        Properties properties = loadProperties();
        String host = value(properties, "db.host", "DB_HOST", "localhost");
        String port = value(properties, "db.port", "DB_PORT", "3306");
        String database = value(properties, "db.database", "DB_DATABASE", "tpvbar");
        String user = value(properties, "db.user", "DB_USER", "");
        String password = value(properties, "db.password", "DB_PASSWORD", "");

        if (user.isBlank()) {
            throw new SQLException("Configura db.user en tpvbar.properties o mediante DB_USER");
        }

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Madrid";
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        Path config = Path.of(System.getProperty("user.dir"), CONFIG_FILE);
        if (!Files.isRegularFile(config)) {
            config = Path.of(System.getProperty("user.home"), CONFIG_FILE);
        }

        if (Files.isRegularFile(config)) {
            try (InputStream input = Files.newInputStream(config)) {
                properties.load(input);
            } catch (IOException exception) {
                throw new IllegalStateException("No se pudo leer " + config, exception);
            }
        }
        return properties;
    }

    private static String value(Properties properties, String propertyName,
                                String environmentName, String defaultValue) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        String propertyValue = properties.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.trim();
        }
        return defaultValue;
    }
}
