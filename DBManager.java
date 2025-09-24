package com.stockmaster;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBManager {
    private static final String DB_URL = "jdbc:sqlite:database/stockmaster.db";

    public static Connection connect() {
        try {
            // Manually load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");

            Connection conn = DriverManager.getConnection(DB_URL);
            System.out.println("✅ Connected to SQLite!");
            return conn;
        } catch (ClassNotFoundException e) {
            System.out.println("❌ JDBC driver not found: " + e.getMessage());
            return null;
        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
            return null;
        }
    }
}
