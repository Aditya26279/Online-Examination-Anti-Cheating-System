package com.exam.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.InputStream;
import java.util.Scanner;

/**
 * Singleton class to manage SQLite Database Connection via JDBC.
 */
public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:exam_system.db";
    private static Connection connection = null;

    private DatabaseConnection() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {
                // Ensure driver is loaded
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                System.out.println("Connection to SQLite has been established.");
                initializeDatabase();
            } catch (SQLException | ClassNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }
        return connection;
    }

    private static void initializeDatabase() {
        try {
            InputStream is = DatabaseConnection.class.getResourceAsStream("/DatabaseSchema.sql");
            if (is != null) {
                Scanner scanner = new Scanner(is).useDelimiter(";");
                Statement stmt = connection.createStatement();
                while (scanner.hasNext()) {
                    String sql = scanner.next().trim();
                    if (!sql.isEmpty()) {
                        stmt.execute(sql);
                    }
                }
                scanner.close();
                stmt.close();
                System.out.println("Database tables initialized successfully.");
            } else {
                System.out.println("DatabaseSchema.sql not found in resources.");
            }
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
}
