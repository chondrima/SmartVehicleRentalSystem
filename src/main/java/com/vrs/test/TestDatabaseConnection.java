package com.vrs.test;

import com.vrs.database.DatabaseConnection;
import java.sql.Connection;

public class TestDatabaseConnection {
    public static void main(String[] args) {
        System.out.println("Testing database connection...");
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✓ Database connection successful!");
                System.out.println("  Database: " + conn.getCatalog());
                conn.close();
            } else {
                System.out.println("✗ Connection is null or closed");
            }
        } catch (Exception e) {
            System.out.println("✗ Database connection failed!");
            System.out.println("  Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
