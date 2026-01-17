package com.college.erp.config;

import com.college.erp.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides fresh JDBC connections on demand.
 * Intentionally NOT a Singleton: each operation acquires a connection
 * and closes it via try-with-resources.
 */
public class DBConnection {

    private final DatabaseConfig config;

    public DBConnection(DatabaseConfig config) {
        this.config = config;
    }

    /**
     * Opens and returns a new JDBC Connection to MySQL.
     *
     * @return an active {@link Connection}
     * @throws DatabaseException if the connection cannot be established
     */
    public Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    config.getUrl(),
                    config.getUsername(),
                    config.getPassword()
            );
        } catch (SQLException e) {
            throw new DatabaseException("Unable to connect to the database.", e);
        }
    }
}
