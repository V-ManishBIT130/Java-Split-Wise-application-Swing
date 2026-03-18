package com.splitwise.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBUtil {
    private static final Logger logger = LoggerFactory.getLogger(DBUtil.class);
    private static final Properties properties = new Properties();
    
    static {
        // Prefer environment variables for public repos; fall back to config.properties for local dev.
        properties.setProperty("db.url", getEnvOrDefault("SPLITWISE_DB_URL", ""));
        properties.setProperty("db.user", getEnvOrDefault("SPLITWISE_DB_USER", ""));
        properties.setProperty("db.password", getEnvOrDefault("SPLITWISE_DB_PASSWORD", ""));

        try (InputStream input = DBUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                // Allow running without a config file if env vars are set.
                if (isConfiguredViaEnv()) {
                    // no-op
                } else {
                    logger.error("Unable to find config.properties and env vars are not set");
                    throw new RuntimeException("Unable to find config.properties and env vars are not set");
                }
            }
            properties.load(input);
        } catch (IOException e) {
            logger.error("Error loading configuration", e);
            throw new RuntimeException("Error loading configuration", e);
        }
    }

    private static boolean isConfiguredViaEnv() {
        return !properties.getProperty("db.url", "").trim().isEmpty()
                && !properties.getProperty("db.user", "").trim().isEmpty();
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null ? defaultValue : value;
    }
    
    public static Connection getConnection() throws SQLException {
        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            logger.error("MySQL JDBC Driver not found", e);
            throw new SQLException("MySQL JDBC Driver not found", e);
        } catch (SQLException e) {
            logger.error("Connection to database failed", e);
            throw e;
        }
    }
} 