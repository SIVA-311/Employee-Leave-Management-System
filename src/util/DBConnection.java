package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/employee_leave_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static String PASSWORD = "";
    private static Connection connection = null;

    private DBConnection() {
        // Private constructor to prevent instantiation
    }

    public static void setPassword(String password) {
        PASSWORD = password;
        // Close existing connection
        closeConnection();
        connection = null;
    }

    public static Connection getConnection() {
        // If connection is null or closed, create new one with current password
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("✅ Database connected successfully!");
            } catch (ClassNotFoundException | SQLException e) {
                System.err.println("❌ Database connection failed!");
                System.err.println("Error: " + e.getMessage());
                e.printStackTrace();
                throw new RuntimeException("Failed to connect to database");
            }
        } else {
            // Check if connection is still valid
            try {
                if (connection.isClosed()) {
                    connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                    System.out.println("✅ Database reconnected successfully!");
                }
            } catch (SQLException e) {
                try {
                    connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                    System.out.println("✅ Database reconnected successfully!");
                } catch (SQLException ex) {
                    throw new RuntimeException("Failed to reconnect to database");
                }
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}