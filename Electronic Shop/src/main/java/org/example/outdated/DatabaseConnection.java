package org.example.outdated;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/electronic_shop";

    private static final String USER =
            System.getenv("DB_USER");

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (USER == null || PASSWORD == null) {
            throw new IllegalStateException(
                    "Database environment variables are not configured"
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}