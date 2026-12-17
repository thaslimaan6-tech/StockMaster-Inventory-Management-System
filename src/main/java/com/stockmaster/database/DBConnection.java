package com.stockmaster.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    
    private static final String URL =
    "jdbc:mysql://localhost:3306/stockmaster_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER =
        System.getenv("STOCKMASTER_DB_USER");

    private static final String PASSWORD =
        System.getenv("STOCKMASTER_DB_PASSWORD");

    // Establish database connection
    public static Connection getConnection() throws SQLException {

        if (USER == null || PASSWORD == null ||
            USER.isBlank() || PASSWORD.isBlank()) {

            throw new SQLException(
                "Database credentials are not configured."
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Test database connection
    public static boolean testConnection() {

        try (Connection connection = getConnection()) {

            return connection.isValid(5);

        } catch (SQLException e) {

            System.err.println(
                "Database connection failed: " + e.getMessage()
            );

            return false;
        }
    }
}