package com.quizplatform.util;

import org.apache.commons.dbcp2.BasicDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection — Singleton connection pool using Apache Commons DBCP2.
 * Call DBConnection.getConnection() anywhere in the app to get a pooled connection.
 * Always close the connection in a finally block or try-with-resources.
 */
public class DBConnection {

    private static BasicDataSource dataSource;

    // Private constructor — no instantiation
    private DBConnection() {}

    // Static initializer — runs once when class is loaded
    static {
        try {
            Properties props = new Properties();
            InputStream in = DBConnection.class
                    .getClassLoader()
                    .getResourceAsStream("db.properties");

            if (in == null) {
                throw new RuntimeException("db.properties not found in classpath");
            }

            props.load(in);

            dataSource = new BasicDataSource();
            dataSource.setDriverClassName(props.getProperty("db.driver"));
            dataSource.setUrl(props.getProperty("db.url"));
            dataSource.setUsername(props.getProperty("db.username"));
            dataSource.setPassword(props.getProperty("db.password"));

            // Pool settings
            dataSource.setInitialSize(
                    Integer.parseInt(props.getProperty("db.pool.initialSize", "5")));
            dataSource.setMaxTotal(
                    Integer.parseInt(props.getProperty("db.pool.maxTotal", "20")));
            dataSource.setMaxIdle(
                    Integer.parseInt(props.getProperty("db.pool.maxIdle", "10")));
            dataSource.setMinIdle(
                    Integer.parseInt(props.getProperty("db.pool.minIdle", "2")));
            dataSource.setMaxWaitMillis(
                    Long.parseLong(props.getProperty("db.pool.maxWaitMillis", "10000")));

            // Validate connections before use
            dataSource.setTestOnBorrow(true);
            dataSource.setValidationQuery("SELECT 1");

        } catch (IOException e) {
            throw new RuntimeException("Failed to load db.properties: " + e.getMessage(), e);
        }
    }

    /**
     * Returns a connection from the pool.
     * Use in try-with-resources so it auto-returns to pool on close.
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Closes the entire pool — call on app shutdown if needed.
     */
    public static void shutdown() throws SQLException {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
