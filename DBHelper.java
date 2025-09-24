package com.stockmaster;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Paths;

public class DBHelper {

    static {
        try {
            // Load the SQLite JDBC driver (this is critical)
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found.");
            e.printStackTrace();
        }
    }

    public static String getDatabasePath() {
        return Paths.get("database", "stockmaster.db").toAbsolutePath().toString();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + getDatabasePath());
    }
}
