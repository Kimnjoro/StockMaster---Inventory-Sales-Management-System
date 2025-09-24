package com.stockmaster;

import java.sql.*;

public class TestUserQuery {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:../database/stockmaster.db")) {
            String sql = "SELECT user_id, username, password, role FROM users";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("Current users in database:");
            while (rs.next()) {
                System.out.println("User ID: " + rs.getInt("user_id"));
                System.out.println("Username: " + rs.getString("username"));
                System.out.println("Password: " + rs.getString("password"));
                System.out.println("Role: " + rs.getString("role"));
                System.out.println("-----");
            }

        } catch (SQLException e) {
            System.err.println("Error reading users table: " + e.getMessage());
        }
    }
}
