package com.vrs.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {
    private static Connection connection = null;
    private static Properties dbProperties = new Properties();
    
    // Default configuration
    private static String DB_HOST = "localhost";
    private static String DB_PORT = "3306";
    private static String DB_NAME = "vehicle_rental_system";
    private static String DB_USERNAME = "root";
    private static String DB_PASSWORD = "";
    
    static {
        loadDatabaseProperties();
    }

    private DatabaseConnection() {
    }
    
    private static void loadDatabaseProperties() {
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input != null) {
                dbProperties.load(input);
                DB_HOST = dbProperties.getProperty("db.host", "localhost");
                DB_PORT = dbProperties.getProperty("db.port", "3306");
                DB_NAME = dbProperties.getProperty("db.name", "vehicle_rental_system");
                DB_USERNAME = dbProperties.getProperty("db.username", "root");
                DB_PASSWORD = dbProperties.getProperty("db.password", "");
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load database.properties. Using default values.");
        }
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                String url = String.format("jdbc:mysql://%s:%s/%s?useSSL=%s&serverTimezone=%s&autoReconnect=%s&useUnicode=%s&characterEncoding=%s",
                        DB_HOST, DB_PORT, DB_NAME,
                        dbProperties.getProperty("db.useSSL", "false"),
                        dbProperties.getProperty("db.serverTimezone", "UTC"),
                        dbProperties.getProperty("db.autoReconnect", "true"),
                        dbProperties.getProperty("db.useUnicode", "true"),
                        dbProperties.getProperty("db.characterEncoding", "UTF-8"));
                connection = DriverManager.getConnection(url, DB_USERNAME, DB_PASSWORD);
                initializeTables();
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC driver not found", e);
            }
        }
        return connection;
    }

    private static void initializeTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Create Users table
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS users (
                            user_id INT AUTO_INCREMENT PRIMARY KEY,
                            username VARCHAR(50) UNIQUE NOT NULL,
                            password VARCHAR(255) NOT NULL,
                            first_name VARCHAR(50) NOT NULL,
                            last_name VARCHAR(50) NOT NULL,
                            email VARCHAR(100) UNIQUE NOT NULL,
                            phone_number VARCHAR(20),
                            license_number VARCHAR(50),
                            registration_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                            is_active BOOLEAN DEFAULT TRUE,
                            security_question_1 VARCHAR(255),
                            security_answer_1 VARCHAR(255)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            // Create Admins table
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS admins (
                            admin_id INT AUTO_INCREMENT PRIMARY KEY,
                            username VARCHAR(50) UNIQUE NOT NULL,
                            password VARCHAR(255) NOT NULL,
                            first_name VARCHAR(50) NOT NULL,
                            last_name VARCHAR(50) NOT NULL,
                            email VARCHAR(100) UNIQUE NOT NULL,
                            is_active BOOLEAN DEFAULT TRUE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            // Create Vehicles table
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS vehicles (
                            vehicle_id INT AUTO_INCREMENT PRIMARY KEY,
                            make VARCHAR(50) NOT NULL,
                            model VARCHAR(50) NOT NULL,
                            type VARCHAR(20) NOT NULL,
                            license_plate VARCHAR(20) UNIQUE NOT NULL,
                            daily_rate DECIMAL(10,2) NOT NULL,
                            is_available BOOLEAN DEFAULT TRUE,
                            color VARCHAR(30),
                            year INT,
                            capacity INT,
                            description TEXT,
                            image_path VARCHAR(255)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            // Create Bookings table
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS bookings (
                            booking_id INT AUTO_INCREMENT PRIMARY KEY,
                            user_id INT NOT NULL,
                            vehicle_id INT NOT NULL,
                            start_date DATE NOT NULL,
                            end_date DATE NOT NULL,
                            total_amount DECIMAL(10,2) NOT NULL,
                            status VARCHAR(20) DEFAULT 'PENDING',
                            booking_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                            notes TEXT,
                            FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
                            FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id) ON DELETE CASCADE,
                            INDEX idx_user_id (user_id),
                            INDEX idx_vehicle_id (vehicle_id),
                            INDEX idx_status (status)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            // Insert default admin if not exists
            stmt.execute("""
                        INSERT IGNORE INTO admins (username, password, first_name, last_name, email)
                        VALUES ('admin', 'admin123', 'System', 'Administrator', 'admin@vrs.com')
                    """);

            // Insert sample vehicles if table is empty with image paths
            stmt.execute(
                    """
                                INSERT IGNORE INTO vehicles (make, model, type, license_plate, daily_rate, color, year, capacity, description, image_path)
                                VALUES
                                ('Toyota', 'Camry', 'Car', 'ABC123', 50.00, 'Silver', 2022, 5, 'Comfortable sedan for daily use', 'camry1.png'),
                                ('Honda', 'Civic', 'Car', 'XYZ789', 45.00, 'Blue', 2021, 5, 'Compact and fuel-efficient', 'civic1.png'),
                                ('Yamaha', 'YZF-R3', 'Bike', 'BIKE001', 25.00, 'Red', 2023, 2, 'Sport bike for adventure', 'YZ-Fr3.png'),
                                ('Ford', 'Transit', 'Van', 'VAN001', 80.00, 'White', 2022, 8, 'Spacious van for group travel', 'transit1.png'),
                                ('BMW', 'X5', 'Car', 'BMW001', 120.00, 'Black', 2023, 7, 'Luxury SUV with premium features', 'bmw1.png')
                            """);
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}
